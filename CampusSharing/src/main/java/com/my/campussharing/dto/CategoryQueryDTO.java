package com.my.campussharing.dto;

import lombok.Data;

/**
 * @author 20225080902007
 * @description 分类查询DTO
 * @createDate 2025-11-12
 */
@Data
public class CategoryQueryDTO {
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 父分类ID，0表示顶级分类
     */
    private Integer parentId;
    
    /**
     * 状态：0-启用，1-禁用
     */
    private Integer status;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量
     */
    private Integer pageSize = 10;
}