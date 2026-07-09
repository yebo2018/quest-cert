package com.questcert.modules.system.controller;

import com.questcert.common.result.Result;
import com.questcert.config.security.OperationLog;
import com.questcert.config.security.RequireRole;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.system.entity.SysBackupRecord;
import com.questcert.modules.system.service.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 数据库备份管理（仅超级管理员）。
 */
@RestController
@RequestMapping("/admin/backup")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;

    /** 手动触发一次备份 */
    @PostMapping
    @RequireRole("SUPER_ADMIN")
    @OperationLog("创建数据库备份")
    public Result<SysBackupRecord> create() {
        String operator = SecurityUtils.getCurrentUsername();
        return Result.success(backupService.manualBackup(operator == null ? "admin" : operator));
    }

    /** 备份记录列表 */
    @GetMapping
    @RequireRole("SUPER_ADMIN")
    public Result<List<SysBackupRecord>> list() {
        return Result.success(backupService.listBackups());
    }

    /** 下载指定备份文件 */
    @GetMapping("/download")
    @RequireRole("SUPER_ADMIN")
    public ResponseEntity<FileSystemResource> download(@RequestParam Long id) {
        File file = backupService.getBackupFile(id);
        String encoded = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.length())
                .body(new FileSystemResource(file));
    }

    /** 删除指定备份记录及文件 */
    @DeleteMapping("/{id}")
    @RequireRole("SUPER_ADMIN")
    @OperationLog("删除数据库备份")
    public Result<Void> delete(@PathVariable Long id) {
        backupService.deleteBackup(id);
        return Result.success();
    }
}
