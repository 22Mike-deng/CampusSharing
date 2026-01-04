package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 收藏表
 * @TableName favorite
 */
@TableName(value ="favorite")
@Data
public class Favorite {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID（关联User表）
     */
    @TableField(value = "user_id")
    private Integer userId;

    /**
     * 资料ID（关联Material表）
     */
    @TableField(value = "material_id")
    private Integer materialId;

     /**
     * 收藏状态：0-收藏，1-取消收藏
     */
    @TableField(value = "favorite_status")
    private Integer favoriteStatus;

    /**
     * 收藏时间
     */
    @TableField(value = "create_time")
    private Date createTime;

     /**
     * 更新时间（自动更新）
     */
    @TableField(value = "update_time")
    private Date updateTime;
}