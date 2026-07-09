package com.questcert.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 数据库备份记录（对应表 sys_backup_record）
 */
@Data
@TableName("sys_backup_record")
public class SysBackupRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 备份文件名 */
    private String fileName;
    /** 备份文件绝对路径 */
    private String filePath;
    /** 文件大小（字节） */
    private Long fileSize;
    /** 触发类型 AUTO自动 / MANUAL手动 */
    private String triggerType;
    /** 1成功 0失败 */
    private Integer status;
    /** 失败信息 */
    private String errorMsg;
    /** 操作人 */
    private String operator;
    private LocalDateTime createTime;
}
