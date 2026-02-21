package com.my.campussharing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 文件上传配置类
 * @author 20225080902007
 * @description 文件上传配置类，用于配置文件上传相关参数和静态资源访问
 * @createDate 2025-11-06 16:39:33
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.avatar-path}")
    private String avatarPath;
    
    @Value("${file.upload.document-path}")
    private String documentPath;
    
    @Value("${file.upload.max-size}")
    private long maxSize;
    
    /**
     * 配置静态资源映射
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 处理相对路径，确保路径是绝对路径
        String processedUploadPath = processPath(uploadPath);
        String processedAvatarPath = processPath(avatarPath);
        String processedDocumentPath = processPath(documentPath);
        
        // 上传文件路径映射
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + processedUploadPath + "/");
        
        // 头像路径映射
        registry.addResourceHandler("/avatar/**")
                .addResourceLocations("file:" + processedAvatarPath + "/");
        
        // 文档路径映射
        registry.addResourceHandler("/document/**")
                .addResourceLocations("file:" + processedDocumentPath + "/");
        
        // 默认头像路径映射
        registry.addResourceHandler("/default-avatar/**")
                .addResourceLocations("classpath:/image/img/");
    }
    
    /**
     * 处理路径，将相对路径转换为绝对路径
     * @param path 原始路径
     * @return 处理后的路径
     */
    private String processPath(String path) {
        if (path.startsWith("./")) {
            // 如果是相对路径，转换为绝对路径
            String projectRoot = System.getProperty("user.dir");
            return projectRoot + path.substring(1);
        }
        return path;
    }
    
    /**
     * 获取头像上传路径
     * @return 头像上传路径
     */
    public String getAvatarPath() {
        return processPath(avatarPath);
    }
    
    /**
     * 获取文档上传路径
     * @return 文档上传路径
     */
    public String getDocumentPath() {
        return processPath(documentPath);
    }
    
    /**
     * 获取文件上传路径
     * @return 文件上传路径
     */
    public String getUploadPath() {
        return processPath(uploadPath);
    }
    
    /**
     * 获取最大文件大小限制
     * @return 最大文件大小限制（字节）
     */
    public long getMaxSize() {
        return maxSize;
    }
}