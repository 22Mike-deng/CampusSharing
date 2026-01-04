package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 举报表
 * @TableName report
 */
@TableName(value ="report")
@Data
public class Report {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 举报人ID（关联User表）
     */
    @TableField(value = "reporter_id")
    private Integer reporterId;

    /**
     * 被举报用户ID（关联User表）
     */
    @TableField(value = "reported_user_id")
    private Integer reportedUserId;

    /**
     * 被举报资料ID（关联Material表）
     */
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 被举报评论ID（关联Comment表）
     */
    @TableField(value = "comment_id")
    private Integer commentId;

    /**
     * 举报原因：举报违规用户的编号起始于100，举报资料的编号起始于200，举报评论的编号起始于300
     */
    @TableField(value = "reason")
    private Integer reason;

    /**
     * 举报描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * 处理状态：0-待处理，1-已处理，2-已驳回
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
     * 举报时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 处理时间
     */
    @TableField(value = "handle_time")
    private Date handleTime;
}