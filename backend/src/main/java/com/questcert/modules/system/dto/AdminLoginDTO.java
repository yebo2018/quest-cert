package com.questcert.modules.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员登录请求（需要额外密钥）
 */
@Data
public class AdminLoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "管理员密钥不能为空")
    private String secretKey;

    /** 验证码 ID（仅当 IP 触发验证码要求时需要） */
    private String captchaId;

    /** 验证码答案 */
    private String captchaCode;
}
