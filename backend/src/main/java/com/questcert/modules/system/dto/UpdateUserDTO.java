package com.questcert.modules.system.dto;

import lombok.Data;

@Data
public class UpdateUserDTO {
    private String nickname;
    private String email;
    private String phone;
}
