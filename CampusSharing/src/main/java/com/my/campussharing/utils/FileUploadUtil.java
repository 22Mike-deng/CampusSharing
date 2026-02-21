package com.my.campussharing.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传工具类
 * @author 20225080902007
 * @description 文件上传工具类，提供文件上传、文件大小计算等功能
 * @createDate 2025-11-06 16:39:33
 */
@Component
public class FileUploadUtil {
    
    // 允许上传的图片格式
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    );
    
    // 允许上传的文档格式
    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp",
            "text/plain", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/pdf", "application/zip", "application/x-zip-compressed",
            "audio/mpeg", "audio/mp3", "video/mp4", "video/mpeg"
    );
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.avatar-path}")
    private String avatarPath;
    
    @Value("${file.upload.document-path}")
    private String documentPath;
    
    @Value("${file.upload.max-size}")
    private long maxSize;
    
    /**
     * 上传头像文件
     * @param file 上传的文件
     * @return 文件访问路径
     * @throws IOException 上传异常
     */
    public String uploadAvatar(MultipartFile file) throws IOException {
        // 验证文件类型
        if (!ALLOWED_IMAGE_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("只支持上传JPG、PNG、GIF、BMP、WEBP格式的图片");
        }
        
        // 验证文件大小（头像限制为5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("头像文件大小不能超过5MB");
        }
        
        // 确保上传目录存在
        File dir = new File(avatarPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String newFilename = generateUniqueFilename(extension);
        
        // 保存文件
        Path filePath = Paths.get(avatarPath, newFilename);
        Files.copy(file.getInputStream(), filePath);
        
        // 返回访问路径
        return "/avatar/" + newFilename;
    }
    
    /**
     * 上传文档文件
     * @param file 上传的文件
     * @return 文件访问路径
     * @throws IOException 上传异常
     */
    public String uploadDocument(MultipartFile file) throws IOException {
        // 验证文件类型
        if (!ALLOWED_DOCUMENT_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("不支持的文件格式");
        }
        
        // 验证文件大小
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小不能超过" + formatFileSize(maxSize));
        }
        
        // 确保上传目录存在
        File dir = new File(documentPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String newFilename = generateUniqueFilename(extension);
        
        // 保存文件
        Path filePath = Paths.get(documentPath, newFilename);
        Files.copy(file.getInputStream(), filePath);
        
        // 返回访问路径
        return "/document/" + newFilename;
    }
    
    /**
     * 获取文件扩展名
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
    
    /**
     * 生成唯一文件名
     * @param extension 文件扩展名
     * @return 唯一文件名
     */
    private String generateUniqueFilename(String extension) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String timestamp = sdf.format(new Date());
        String randomStr = UUID.randomUUID().toString().replace("-", "");
        return timestamp + "_" + randomStr + "." + extension;
    }
    
    /**
     * 格式化文件大小
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小
     */
    public static String formatFileSize(long size) {
        if (size <= 0) return "0 B";
        
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        
        return String.format("%.1f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }
    
    /**
     * 计算文件MD5值
     * @param file 文件
     * @return MD5值
     * @throws IOException
     * @throws NoSuchAlgorithmException
     */
    public static String calculateMD5(MultipartFile file) throws IOException, NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(file.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    
    /**
     * 上传文件（通用方法）
     * @param file 文件
     * @param uploadPath 上传路径
     * @param uploadDomain 访问域名
     * @return 文件URL
     * @throws IOException IO异常
     */
    public static String uploadFile(MultipartFile file, String uploadPath, String uploadDomain) throws IOException {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 获取文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 获取文件扩展名
        String fileExtension = getFileExtensionStatic(originalFilename);
        if (fileExtension.isEmpty()) {
            fileExtension = ".bin"; // 默认扩展名
        } else {
            fileExtension = "." + fileExtension;
        }

        // 生成新的文件名（UUID + 扩展名）
        String newFileName = UUID.randomUUID().toString() + fileExtension;

        // 按日期创建目录
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String relativePath = datePath + "/" + newFileName;
        String absolutePath = uploadPath + "/" + relativePath;

        // 创建目录
        File dir = new File(uploadPath + "/" + datePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File destFile = new File(absolutePath);
        file.transferTo(destFile);

        // 返回文件URL
        return uploadDomain + "/" + relativePath;
    }
    
    /**
     * 获取文件扩展名（静态方法）
     * @param filename 文件名
     * @return 扩展名
     */
    private static String getFileExtensionStatic(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
    
    /**
     * 检查文件类型是否允许
     * @param filename 文件名
     * @param allowedExtensions 允许的扩展名数组
     * @return 是否允许
     */
    public static boolean isAllowedFileType(String filename, String[] allowedExtensions) {
        if (filename == null) {
            return false;
        }

        String fileExtension = getFileExtensionStatic(filename);
        for (String allowedExtension : allowedExtensions) {
            if (fileExtension.equals(allowedExtension.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 删除文件
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }

        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            return file.delete();
        }
        return false;
    }
}