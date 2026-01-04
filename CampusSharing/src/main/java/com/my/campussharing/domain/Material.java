package com.my.campussharing.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author 26440
 * @description 针对表【material(资料表)】的数据库操作Mapper
 * @createDate 2025-11-06 16:39:33
 * @Entity com.my.campussharing.domain.Material
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@TableName("material")
public class Material implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 简介
     */
    @TableField(value = "description")
    private String description;

    /**
     * 封面URL
     */
    @TableField(value = "cover")
    private String cover;

    /**
     * 文件URL
     */
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 文件大小（字节）
     */
    @TableField(value = "file_size")
    private Integer fileSize;

    /**
     * 文件类型
     */
    @TableField(value = "file_type")
    private String fileType;

    /**
     * 上传者ID（关联User表）
     */
    @TableField(value = "uploader_id")
    private Integer uploaderId;

    /**
     * 上传者用户名（非数据库字段）
     */
    @TableField(exist = false)
    private String uploaderName;

    /**
     * 分类ID（关联Category表）
     */
    @TableField(value = "category_id")
    private Integer categoryId;

    /**
     * 分类名称（非数据库字段）
     */
    @TableField(exist = false)
    private String categoryName;

    /**
     * 上传时间
     */
    @TableField(value = "upload_time")
    private LocalDateTime uploadTime;



    /**
     * 审核状态：0-待审核，1-通过，2-驳回
     */
    @TableField(value = "review_status")
    private Integer reviewStatus;

    /**
     * 审核时间
     */
    @TableField(value = "review_time")
    private LocalDateTime reviewTime;

    /**
     * 审核人ID（关联User表）
     */
    @TableField(value = "reviewer_id")
    private Integer reviewerId;

    /**
     * 审核人姓名（非数据库字段）
     */
    @TableField(exist = false)
    private String reviewerName;

    /**
     * 是否公开：0-不公开，1-公开
     */
    @TableField(value = "is_public")
    private Integer isPublic;



    /**
     * 是否删除：0-未删除，1-已删除
     */
    @TableField(value = "is_deleted")
    private Integer isDeleted;

    /**
     * 状态：0-已发布，1-已下架
     */
    @TableField(value = "status")
    private Integer status;
    /**
     * 下载次数
     */
    @TableField(value = "download_count")
    private Integer downloadCount;

    /**
     * 浏览次数
     */
    @TableField(value = "view_count")
    private Integer viewCount;

    /**
     * 排序号
     */
    @TableField(value = "sort_order")
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}