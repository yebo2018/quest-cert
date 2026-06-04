package com.questcert.modules.system.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private Long expiresIn;
    private UserInfoVO userInfo;
}
