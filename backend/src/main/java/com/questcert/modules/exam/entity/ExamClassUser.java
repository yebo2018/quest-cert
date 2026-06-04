package com.questcert.modules.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("exam_class_user")
public class ExamClassUser implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long classId;
    private Long userId;
    private LocalDateTime createTime;
}
