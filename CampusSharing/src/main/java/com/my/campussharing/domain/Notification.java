package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 通知表
 * @TableName notification
 */
@TableName(value ="notification")
@Data
public class Notification {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 通知标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 通知内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 通知类型：0-系统公告，1-审核结果，2-评论通知，3-回复评论通知,4-举报处理结果
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 接收者ID（关联User表，为空表示全员通知）
     */
    @TableField(value = "receiver_id")
    private Integer receiverId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 是否已读：0-未读，1-已读
     */
    @TableField(value = "is_read")
    private Integer isRead;

    /**
     * 发送者ID（关联User表，系统通知为0）
     */
    @TableField(value = "sender_id")
    private Integer senderId;

    /**
     * 资料ID
     */
    @TableField(value = "material_id")
    private Integer materialId;
}