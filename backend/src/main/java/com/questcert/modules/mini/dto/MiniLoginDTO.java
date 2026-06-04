package com.questcert.modules.mini.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MiniLoginDTO {
    @NotBlank(message = "code不能为空")
    private String code; // 微信 wx.login() 返回的 code
}
