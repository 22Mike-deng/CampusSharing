package com.my.campussharing.dto;

import java.util.Date;
import lombok.Data;

/**
 * @author 20225080902007
 * @description 标签DTO类，用于控制层返回数据
 * 包含标签基本信息及创建者昵称
 */
@Data
public class TagDTO {
    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 标签名称
     */
    private String name;

    /**
     * 创建时间
     */
    private Date create_time;

    /**
     * 创建人ID（关联User表）
     */
    private Integer create_user_id;

    /**
     * 创建者昵称
     */
    private String creator_nickname;

    /**
     * 状态：0-启用，1-禁用
     */
    private Integer status;
}