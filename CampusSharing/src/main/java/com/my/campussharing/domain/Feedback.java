package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 反馈表
 * @TableName feedback
 */
@TableName(value ="feedback")
@Data
public class Feedback {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 反馈人ID（关联User表）
     */
    @TableField(value = "reporter_id")
    private Integer reporterId;

    /**
     * 被反馈资料ID（关联Material表）
     */
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 反馈内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 联系方式（邮箱/电话）
     */
    @TableField(value = "contact_info")
    private String contactInfo;

    /**
     * 处理状态：0-待处理，1-已处理
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 处理人ID（关联User表）
     */
    @TableField(value = "admin_id")
    private Integer adminId;

    /**
     * 处理结果描述
     */
    @TableField(value = "handle_result")
    private String handleResult;

    /**
     * 反馈时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 处理时间
     */
    @TableField(value = "handle_time")
    private Date handleTime;
}