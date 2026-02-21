package com.my.campussharing.controller.admin;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Material;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.utils.FileUploadUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 * @author 20225080902007
 * @description 文件上传控制器，处理头像和文档上传请求
 * @createDate 2025-11-06 16:39:33
 */
@RestController
@RequestMapping("/admin/upload")
public class FileUploadController {
    
    @Autowired
    private FileUploadUtil fileUploadUtil;
    
    @Autowired
    private MaterialService materialService;
    
    /**
     * 上传头像
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/uploadAvatar")
    public AjaxResult uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return AjaxResult.error("上传文件不能为空");
            }
            
            // 上传文件
            String filePath = fileUploadUtil.uploadAvatar(file);
            
            // 计算文件大小
            String fileSize = FileUploadUtil.formatFileSize(file.getSize());
            
            // 计算文件MD5
            String md5 = FileUploadUtil.calculateMD5(file);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("filePath", filePath);
            result.put("fileName", file.getOriginalFilename());
            result.put("fileSize", fileSize);
            result.put("md5", md5);
            
            return AjaxResult.success("头像上传成功", result);
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        } catch (IOException e) {
            return AjaxResult.error("文件上传失败：" + e.getMessage());
        } catch (NoSuchAlgorithmException e) {
            return AjaxResult.error("文件MD5计算失败：" + e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传文档
     * @param file 上传的文件
     * @param description 文档描述（可选）
     * @param userId 用户ID（可选）
     * @param username 用户名（可选）
     * @param categoryId 分类ID（可选，默认为1）
     * @return 上传结果
     */
    @PostMapping("/uploadDocument")
    public AjaxResult uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "categoryId", required = false, defaultValue = "1") Integer categoryId) {
        try {
            if (file.isEmpty()) {
                return AjaxResult.error("上传文件不能为空");
            }
            
            // 上传文件
            String filePath = fileUploadUtil.uploadDocument(file);
            
            // 计算文件大小
            String fileSize = FileUploadUtil.formatFileSize(file.getSize());
            
            // 计算文件MD5
            String md5 = FileUploadUtil.calculateMD5(file);
            
            // 保存文档信息到数据库
              Material material = new Material();
              material.setTitle(file.getOriginalFilename());
              material.setDescription(description);
              material.setFileUrl(filePath);
              material.setFileSize((int) file.getSize());
              material.setFileType(file.getContentType());
              material.setUploaderId(userId);
              material.setCategoryId(categoryId);
              // 设置默认值
              material.setUploadTime(LocalDateTime.now());
              material.setReviewStatus(0); // 0-待审核
              material.setIsPublic(1); // 1-公开
              material.setIsDeleted(0); // 0-未删除
              material.setStatus(0); // 0-正常
              material.setDownloadCount(0); // 下载次数初始为0
              material.setViewCount(0); // 浏览次数初始为0
              
              materialService.save(material);
            
            // 构建返回结果
              Map<String, Object> result = new HashMap<>();
              result.put("filePath", filePath);
              result.put("fileName", file.getOriginalFilename());
              result.put("fileSize", fileSize);
              result.put("md5", md5);
              result.put("materialId", material.getId());
              
              return AjaxResult.success("文档上传成功", result);
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        } catch (IOException e) {
            return AjaxResult.error("文件上传失败：" + e.getMessage());
        } catch (NoSuchAlgorithmException e) {
            return AjaxResult.error("文件MD5计算失败：" + e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取文件扩展名
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase();
    }
}