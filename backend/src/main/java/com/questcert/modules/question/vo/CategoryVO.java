package com.questcert.modules.question.vo;

import lombok.Data;

import java.util.List;

@Data
public class CategoryVO {
    private Long id;
    private String name;
    private Long parentId;
    private Integer sort;
    private Integer status;
    private List<CategoryVO> children;
}
