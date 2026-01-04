package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 资料标签关联表
 * @TableName material_tag
 */
@TableName(value ="material_tag")
@Data
public class MaterialTag {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 资料ID（关联Material表）
     */
    @TableField(value = "material_id")
    private Integer material_id;

    /**
     * 标签ID（关联Tag表）
     */
    @TableField(value = "tag_id")
    private Integer tag_id;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date create_time;

}