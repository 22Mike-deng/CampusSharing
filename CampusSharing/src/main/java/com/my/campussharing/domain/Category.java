package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import java.util.List;
import lombok.Data;

/**
 * 分类表
 * @TableName category
 */
@TableName(value ="category")
@Data
public class Category {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 分类名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 父分类ID（0表示顶级分类）
     */
    @TableField(value = "parent_id")
    private Integer parentId;

    /**
     * 排序序号
     */
    @TableField(value = "sort_order")
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间（自动更新）
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 状态：0-启用，1-禁用
     */
    @TableField(value = "status")
    private Integer status;
    
    /**
     * 子分类列表（非数据库字段，用于构建树形结构）
     */
    @TableField(exist = false)
    private List<Category> children;
    
    /**
     * 该分类下的资料数量（非数据库字段）
     */
    @TableField(exist = false)
    private Integer materialCount;
}