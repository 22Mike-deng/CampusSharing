package com.my.campussharing.dto;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * @author 20225080902007
 * @description 分类响应DTO
 * @createDate 2025-11-12
 */
@Data
public class CategoryResponseDTO {
    /**
     * 分类ID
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
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
    
    /**
     * 状态：0-启用，1-禁用
     */
    private Integer status;
    
    /**
     * 状态名称
     */
    private String statusName;
    
    /**
     * 父分类名称
     */
    private String parentName;
    
    /**
     * 子分类列表
     */
    private List<CategoryResponseDTO> children;
    
    /**
     * 资料数量
     */
    private Long materialCount;
}