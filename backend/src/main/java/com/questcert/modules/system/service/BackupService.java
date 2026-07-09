package com.questcert.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.modules.system.entity.SysBackupRecord;
import com.questcert.modules.system.mapper.SysBackupRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 数据库备份服务：基于 mysqldump 做全库逻辑备份，支持定时自动备份与手动触发，
 * 并按保留策略清理旧备份。密码通过 MYSQL_PWD 环境变量传入 mysqldump，
 * 不出现在进程命令行参数中，避免 ps 泄露。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BackupService {

    private final SysBackupRecordMapper backupRecordMapper;

    @Value("${spring.datasource.url}")
    private String jdbcUrl;
    @Value("${spring.datasource.username}")
    private String dbUser;
    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${backup.dir}")
    private String backupDir;
    @Value("${backup.keep:7}")
    private int keep;
    @Value("${backup.mysqldump-path:mysqldump}")
    private String mysqldumpPath;
    @Value("${backup.enabled:true}")
    private boolean enabled;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final Pattern URL_PATTERN =
            Pattern.compile("jdbc:mysql://([^:/]+):(\\d+)/([^?]+)");

    /**
     * 定时自动备份，cron 由 backup.cron 配置。
     */
    @Scheduled(cron = "${backup.cron:0 0 3 * * ?}")
    public void scheduledBackup() {
        if (!enabled) {
            return;
        }
        try {
            doBackup("AUTO", "system");
        } catch (Exception e) {
            log.error("自动备份失败", e);
        }
    }

    /**
     * 手动触发备份（管理端调用）。
     */
    public SysBackupRecord manualBackup(String operator) {
        return doBackup("MANUAL", operator);
    }

    private synchronized SysBackupRecord doBackup(String triggerType, String operator) {
        String[] conn = parseJdbcUrl();
        String host = conn[0], port = conn[1], db = conn[2];

        String fileName = "quest_cert_" + LocalDateTime.now().format(TS) + ".sql";
        Path dir = Paths.get(backupDir).toAbsolutePath().normalize();
        Path target = dir.resolve(fileName);

        SysBackupRecord record = new SysBackupRecord();
        record.setFileName(fileName);
        record.setFilePath(target.toString());
        record.setTriggerType(triggerType);
        record.setOperator(operator);
        record.setCreateTime(LocalDateTime.now());

        try {
            Files.createDirectories(dir);

            ProcessBuilder pb = new ProcessBuilder(
                    mysqldumpPath,
                    "-h", host,
                    "-P", port,
                    "-u", dbUser,
                    "--single-transaction",
                    "--routines",
                    "--triggers",
                    "--default-character-set=utf8mb4",
                    db
            );
            // 密码走环境变量，不进命令行参数
            pb.environment().put("MYSQL_PWD", dbPassword == null ? "" : dbPassword);
            pb.redirectOutput(target.toFile());
            pb.redirectErrorStream(false);
            File errFile = dir.resolve(fileName + ".err").toFile();
            pb.redirectError(errFile);

            Process process = pb.start();
            boolean finished = process.waitFor(10, TimeUnit.MINUTES);
            if (!finished) {
                process.destroyForcibly();
                throw new IOException("mysqldump 执行超时");
            }
            int exit = process.exitValue();
            if (exit != 0) {
                String err = errFile.exists() ? Files.readString(errFile.toPath()) : "";
                throw new IOException("mysqldump 退出码 " + exit + ": " + err.trim());
            }

            long size = Files.size(target);
            record.setFileSize(size);
            record.setStatus(1);
            // 成功后删除错误文件
            Files.deleteIfExists(errFile.toPath());
            backupRecordMapper.insert(record);
            log.info("数据库备份成功: {} ({} bytes)", fileName, size);

            cleanOldBackups(dir);
            return record;
        } catch (Exception e) {
            record.setStatus(0);
            String msg = e.getMessage();
            record.setErrorMsg(msg != null && msg.length() > 500 ? msg.substring(0, 500) : msg);
            record.setFileSize(0L);
            backupRecordMapper.insert(record);
            log.error("数据库备份失败: {}", msg);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "备份失败: " + msg);
        }
    }

    /**
     * 保留最近 keep 个成功备份，清理更旧的物理文件与记录。
     */
    private void cleanOldBackups(Path dir) {
        try {
            List<SysBackupRecord> success = backupRecordMapper.selectList(
                    new LambdaQueryWrapper<SysBackupRecord>()
                            .eq(SysBackupRecord::getStatus, 1)
                            .orderByDesc(SysBackupRecord::getCreateTime));
            if (success.size() <= keep) {
                return;
            }
            List<SysBackupRecord> toDelete = success.subList(keep, success.size());
            for (SysBackupRecord old : toDelete) {
                try {
                    if (old.getFilePath() != null) {
                        Files.deleteIfExists(Paths.get(old.getFilePath()));
                    }
                } catch (Exception ex) {
                    log.warn("删除旧备份文件失败: {}", old.getFilePath());
                }
                backupRecordMapper.deleteById(old.getId());
            }
            log.info("清理旧备份 {} 个，保留最近 {} 个", toDelete.size(), keep);
        } catch (Exception e) {
            log.warn("清理旧备份出错: {}", e.getMessage());
        }
    }

    public List<SysBackupRecord> listBackups() {
        return backupRecordMapper.selectList(
                new LambdaQueryWrapper<SysBackupRecord>()
                        .orderByDesc(SysBackupRecord::getCreateTime));
    }

    /**
     * 校验并返回备份文件（用于下载）。防路径穿越：只允许下载备份目录下的记录文件。
     */
    public File getBackupFile(Long id) {
        SysBackupRecord record = backupRecordMapper.selectById(id);
        if (record == null || record.getStatus() == null || record.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "备份记录不存在或无效");
        }
        Path dir = Paths.get(backupDir).toAbsolutePath().normalize();
        Path file = Paths.get(record.getFilePath()).toAbsolutePath().normalize();
        // 防路径穿越：文件必须位于备份目录内
        if (!file.startsWith(dir)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "非法的备份文件路径");
        }
        File f = file.toFile();
        if (!f.exists()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "备份文件已丢失");
        }
        return f;
    }

    public void deleteBackup(Long id) {
        SysBackupRecord record = backupRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "备份记录不存在");
        }
        try {
            if (record.getFilePath() != null) {
                Path dir = Paths.get(backupDir).toAbsolutePath().normalize();
                Path file = Paths.get(record.getFilePath()).toAbsolutePath().normalize();
                if (file.startsWith(dir)) {
                    Files.deleteIfExists(file);
                }
            }
        } catch (Exception e) {
            log.warn("删除备份文件失败: {}", e.getMessage());
        }
        backupRecordMapper.deleteById(id);
    }

    private String[] parseJdbcUrl() {
        Matcher m = URL_PATTERN.matcher(jdbcUrl);
        if (!m.find()) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "无法解析数据库连接");
        }
        return new String[]{m.group(1), m.group(2), m.group(3)};
    }
}
