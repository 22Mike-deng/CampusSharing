package com.my.campussharing.controller.admin;

import com.my.campussharing.annotation.OperationLog;
import com.my.campussharing.annotation.RequireRole;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.config.FileUploadConfig;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.Notification;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.service.NotificationService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 资料管理控制器
 * 
 * @author 20225080902007
 * @since 2025-11-11
 */
@RestController
@RequestMapping("/admin/material")
@RequireRole(value = {1}, name = "管理员", desc = "资料管理接口需要管理员权限")
public class MaterialController {

    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private FileUploadConfig fileUploadConfig;
    
    @Autowired
    private NotificationService notificationService;
    
    // 文件访问URL前缀
    @Value("${file.upload.domain:http://localhost:8080}")
    private String domain;

    /**
     * 文件上传
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    @OperationLog(operation = "文件上传", description = "管理员上传文件", recordParams = true)
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return AjaxResult.error("上传文件不能为空");
            }
            
            // 获取文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return AjaxResult.error("文件名不能为空");
            }
            
            // 获取文件扩展名
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            
            // 生成新的文件名（使用UUID避免文件名冲突）
            String newFileName = UUID.randomUUID().toString() + fileExtension;
            
            // 按日期创建子目录
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String relativePath = dateDir + "/" + newFileName;
            
            // 获取文档上传路径
            String uploadPath = fileUploadConfig.getDocumentPath();
            
            // 处理相对路径，确保路径是绝对路径
            if (uploadPath.startsWith("./")) {
                // 如果是相对路径，转换为绝对路径
                String projectRoot = System.getProperty("user.dir");
                uploadPath = projectRoot + uploadPath.substring(1);
            }
            
            // 确保上传目录存在
            Path uploadDir = Paths.get(uploadPath, dateDir);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 保存文件
            Path filePath = uploadDir.resolve(newFileName);
            Files.copy(file.getInputStream(), filePath);
            
            // 构建访问URL - 只返回相对路径，不包含域名
            String fileUrl = "/document/" + relativePath;
            
            // 返回上传结果
            return AjaxResult.success("上传成功", fileUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return AjaxResult.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 获取资料列表（分页）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param title 标题（可选）
     * @param categoryId 分类ID（可选）
     * @param reviewStatus 审核状态（可选）
     * @param isPublic 是否公开（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    @OperationLog(operation = "获取资料列表", description = "管理员获取资料列表", recordParams = false)
    public AjaxResult list(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "reviewStatus", required = false) Integer reviewStatus,
            @RequestParam(value = "isPublic", required = false) Integer isPublic) {
        
        // 使用服务层方法分页查询
        Page<Material> page = new Page<>(pageNum, pageSize);
        IPage<Material> result = materialService.getMaterialPage(page, title, categoryId, null, reviewStatus, null, isPublic);
        
        return AjaxResult.success("查询成功", result);
    }

    /**
     * 根据ID获取资料详情
     * @param id 资料ID
     * @return 资料详情
     */
    @GetMapping("/{id}")
    @OperationLog(operation = "获取资料详情", description = "管理员根据ID获取资料详情", recordParams = true)
    public AjaxResult getById(@PathVariable Integer id) {
        Material material = materialService.getMaterialById(id);
        if (material == null || material.getIsDeleted() == 1) {
            return AjaxResult.error("资料不存在");
        }
        return AjaxResult.success("查询成功", material);
    }

    /**
     * 添加资料
     * @param material 资料信息
     * @return 添加结果
     */
    @PostMapping
    @OperationLog(operation = "添加资料", description = "管理员添加资料", recordParams = true)
    public AjaxResult add(@RequestBody Material material, HttpServletRequest request) {
        // 获取当前登录用户ID
        Long userIdLong = (Long) request.getAttribute("userId");
        if (userIdLong == null) {
            return AjaxResult.error("无法获取当前用户信息");
        }
        
        // 设置上传者ID为当前登录用户（转换为Integer类型）
        material.setUploaderId(userIdLong.intValue());
        
        // 设置默认值
        material.setUploadTime(LocalDateTime.now());
        material.setReviewStatus(0); // 0-待审核
        material.setIsDeleted(0); // 0-未删除
        material.setStatus(0); // 0-正常
        material.setDownloadCount(0); // 下载次数初始为0
        material.setViewCount(0); // 浏览次数初始为0
        
        // 使用服务层方法添加资料
        boolean success = materialService.addMaterial(material);
        if (success) {
            return AjaxResult.success("添加成功", material);
        } else {
            return AjaxResult.error("添加失败");
        }
    }

    /**
     * 更新资料
     * @param material 资料信息
     * @return 更新结果
     */
    @PutMapping
    @OperationLog(operation = "更新资料", description = "管理员更新资料", recordParams = true)
    public AjaxResult update(@RequestBody Material material) {
        if (material.getId() == null) {
            return AjaxResult.error("资料ID不能为空");
        }
        
        // 检查资料是否存在
        Material existMaterial = materialService.getMaterialById(material.getId());
        if (existMaterial == null || existMaterial.getIsDeleted() == 1) {
            return AjaxResult.error("资料不存在");
        }
        
        // 使用服务层方法更新资料
        boolean success = materialService.updateMaterial(material);
        if (success) {
            return AjaxResult.success("更新成功", material);
        } else {
            return AjaxResult.error("更新失败");
        }
    }

    /**
     * 删除资料
     * @param ids 资料ID数组
     * @return 删除结果
     */
    @DeleteMapping("/{ids}")
    @OperationLog(operation = "删除资料", description = "管理员删除资料", recordParams = true)
    public AjaxResult delete(@PathVariable Integer[] ids) {
        if (ids == null || ids.length == 0) {
            return AjaxResult.error("请选择要删除的资料");
        }
        
        // 使用服务层方法批量删除
        List<Integer> idList = Arrays.asList(ids);
        boolean success = materialService.batchDeleteMaterials(idList);
        
        if (success) {
            return AjaxResult.success("删除成功");
        } else {
            return AjaxResult.error("删除失败");
        }
    }

    /**
     * 审核资料
     * @param id 资料ID
     * @param reviewStatus 审核状态
     * @param reviewComment 审核意见
     * @param request HttpServletRequest，用于获取当前登录用户ID
     * @return 审核结果
     */
    @PutMapping("/review/{id}")
    @OperationLog(operation = "审核资料", description = "管理员审核资料", recordParams = true)
    public AjaxResult review(@PathVariable Integer id, @RequestParam Integer reviewStatus, @RequestParam String reviewComment, HttpServletRequest request) {
        
        Material material = materialService.getById(id);
        if (material == null || material.getIsDeleted() == 1) {
            return AjaxResult.error("资料不存在");
        }

        //检查标题
        System.out.println("标题：" + material.getTitle());

        // 获取当前登录用户ID
        Long userIdLong = (Long) request.getAttribute("userId");
        if (userIdLong == null) {
            return AjaxResult.error("无法获取当前登录用户信息");
        }
        Integer currentUserId = userIdLong.intValue();
        
        boolean success = materialService.updateMaterialReviewStatus(id, reviewStatus, currentUserId);
        if (success) {
            String statusText = reviewStatus == 1 ? "通过" : "驳回";
            
            // 创建通知记录
            Notification notification = new Notification();
            notification.setTitle("资料审核结果：" + statusText);
            notification.setContent(material.getTitle()+"，"+reviewComment);
            notification.setType(1); // 审核结果类型
            notification.setReceiverId(material.getUploaderId()); // 接收者为上传者
            notification.setSenderId(currentUserId); // 发送者为当前登录管理员
            notification.setIsRead(0); // 未读状态
            notification.setMaterialId(id); // 关联的资料ID
            notificationService.save(notification);
            
            return AjaxResult.success("审核" + statusText + "成功");
        } else {
            return AjaxResult.error("审核失败");
        }
    }

    /**
     * 更新资料状态
     * @param id 资料ID
     * @param status 状态
     * @return 更新结果
     */
    @PutMapping("/status/{id}")
    @OperationLog(operation = "更新资料状态", description = "管理员更新资料状态", recordParams = true)
    public AjaxResult updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        Material material = materialService.getById(id);
        if (material == null || material.getIsDeleted() == 1) {
            return AjaxResult.error("资料不存在");
        }
        
        // 使用服务层方法更新状态
        boolean success = materialService.updateMaterialStatus(id, status);
        if (success) {
            String statusText = status == 0 ? "正常" : "违规下架";
            return AjaxResult.success("状态更新为" + statusText + "成功");
        } else {
            return AjaxResult.error("状态更新失败");
        }
    }

    /**
     * 更新资料公开状态
     * @param id 资料ID
     * @param isPublic 是否公开
     * @return 更新结果
     */
    @PutMapping("/public/{id}")
    @OperationLog(operation = "更新资料公开状态", description = "管理员更新资料公开状态", recordParams = true)
    public AjaxResult updatePublic(@PathVariable Integer id, @RequestParam Boolean isPublic) {
        Material material = materialService.getById(id);
        if (material == null || material.getIsDeleted() == 1) {
            return AjaxResult.error("资料不存在");
        }
        
        // 使用服务层方法更新资料公开状态
        boolean success = materialService.updateMaterialPublicStatus(id, isPublic);
        if (success) {
            String publicText = isPublic ? "公开" : "不公开";
            return AjaxResult.success("公开状态更新为" + publicText + "成功");
        } else {
            return AjaxResult.error("公开状态更新失败");
        }
    }

    /**
     * 批量审核资料
     * @param ids 资料ID数组
     * @param reviewStatus 审核状态
     * @param reviewComment 审核意见
     * @return 审核结果
     */
    @PutMapping("/batch/review")
    @OperationLog(operation = "批量审核资料", description = "管理员批量审核资料", recordParams = true)
    public AjaxResult batchReview(@RequestParam Integer[] ids, @RequestParam Integer reviewStatus, @RequestParam String reviewComment, HttpServletRequest request) {
        if (ids == null || ids.length == 0) {
            return AjaxResult.error("请选择要审核的资料");
        }
        
        // 获取当前登录用户ID
        Long userIdLong = (Long) request.getAttribute("userId");
        if (userIdLong == null) {
            return AjaxResult.error("无法获取当前登录用户信息");
        }
        Integer currentUserId = userIdLong.intValue();
        
        // 使用服务层方法批量审核
        List<Integer> idList = Arrays.asList(ids);
        boolean success = materialService.batchUpdateMaterialReviewStatus(idList, reviewStatus, currentUserId);
        
        if (success) {
            String statusText = reviewStatus == 1 ? "通过" : "驳回";
            
            // 为每个审核的资料创建通知记录
            for (Integer id : ids) {
                Material material = materialService.getById(id);
                if (material != null && material.getIsDeleted() != 1) {
                    Notification notification = new Notification();
                    notification.setTitle("资料审核结果：" + statusText);
                    notification.setContent(reviewComment);
                    notification.setType(1); // 审核结果类型
                    notification.setReceiverId(material.getUploaderId()); // 接收者为上传者
                    notification.setSenderId(currentUserId); // 发送者为当前登录管理员
                    notification.setIsRead(0); // 未读状态
                    notificationService.save(notification);
                }
            }
            
            return AjaxResult.success("批量审核" + statusText + "成功");
        } else {
            return AjaxResult.error("批量审核失败");
        }
    }
}