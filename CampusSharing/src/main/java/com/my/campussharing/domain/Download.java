package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 下载记录表
 * @TableName download
 */
@TableName(value ="download")
@Data
public class Download {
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
     * 下载时间
     */
    @TableField(value = "download_time")
    private Date downloadTime;

    /**
     * 下载IP地址
     */
    @TableField(value = "ip_address")
    private String ipAddress;

    /**
     * 设备信息
     */
    @TableField(value = "device_info")
    private String deviceInfo;
}