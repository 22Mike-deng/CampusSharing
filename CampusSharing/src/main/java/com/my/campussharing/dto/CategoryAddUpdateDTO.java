package com.my.campussharing.dto;

import lombok.Data;

/**
 * @author 20225080902007
 * @description 分类添加/更新DTO
 * @createDate 2025-11-12
 */
@Data
public class CategoryAddUpdateDTO {
    /**
     * 分类ID，更新时需要
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 父分类ID，0表示顶级分类
     */
    private Integer parentId;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 状态：0-启用，1-禁用
     */
    private Integer status;
}