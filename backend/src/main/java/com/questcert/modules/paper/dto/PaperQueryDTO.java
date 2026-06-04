package com.questcert.modules.paper.dto;

import lombok.Data;

@Data
public class PaperQueryDTO {
    private Integer page = 1;
    private Integer size = 10;
    private Integer status;
    private String keyword;
}
