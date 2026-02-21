package com.my.campussharing.task;

import com.my.campussharing.config.FileUploadConfig;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.io.IOException;

/**
 * @author 20225080902007
 * @description 文件清理定时任务
 * 每天凌晨2点执行，清理未被引用的文件、封面和头像
 */
@Component
public class FileCleanupTask {
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private FileUploadConfig fileUploadConfig;
    
    /**
     * 定时清理任务，每天凌晨2点执行
     * 清理未被引用的文件、封面和头像
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupUnusedFiles() {
        try {
            // 获取所有已引用的文件URL
            Set<String> allUsedUrls = new HashSet<>();
            allUsedUrls.addAll(materialService.getAllFileUrls());
            allUsedUrls.addAll(materialService.getAllCoverUrls());
            
            // 处理用户头像URL，排除默认头像
            Set<String> avatarUrls = userService.getAllAvatarUrls();
            Set<String> userUploadedAvatars = new HashSet<>();
            for (String avatarUrl : avatarUrls) {
                // 排除系统默认头像
                if (avatarUrl != null && !avatarUrl.isEmpty() && 
                    !avatarUrl.startsWith("/default-avatar") && 
                    !avatarUrl.equals("/images/default-avatar.svg")) {
                    userUploadedAvatars.add(avatarUrl);
                }
            }
            allUsedUrls.addAll(userUploadedAvatars);
            
            System.out.println("定时清理任务开始，已引用文件数量：" + allUsedUrls.size() + 
                             "，用户上传头像数量：" + userUploadedAvatars.size());
            
            // 获取各目录路径
            String documentPath = fileUploadConfig.getDocumentPath();
            String avatarPath = fileUploadConfig.getAvatarPath();
            
            // 处理资料文件和封面（document目录）
            cleanupDirectory(Paths.get(documentPath), "/document", allUsedUrls);
            
            // 处理用户头像（avatar目录）
            cleanupDirectory(Paths.get(avatarPath), "/avatar", allUsedUrls);
            
            System.out.println("定时清理任务完成");
            
        } catch (Exception e) {
            System.err.println("定时清理任务失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 清理指定目录下未被引用的文件
     * @param rootPath 根目录路径
     * @param urlPrefix URL前缀
     * @param usedUrls 已引用的URL集合
     * @throws IOException IO异常
     */
    private void cleanupDirectory(Path rootPath, String urlPrefix, Set<String> usedUrls) throws IOException {
        if (!Files.exists(rootPath)) {
            return;
        }
        
        Files.walk(rootPath)
            .filter(Files::isRegularFile)
            .forEach(file -> {
                try {
                    // 构建相对URL
                    String relativePath = rootPath.relativize(file).toString().replace("\\", "/");
                    String fullUrl = urlPrefix + "/" + relativePath;
                    
                    // 如果文件未被引用，删除
                    if (!usedUrls.contains(fullUrl)) {
                        Files.delete(file);
                        System.out.println("删除未引用文件：" + fullUrl);
                    }
                } catch (IOException e) {
                    System.err.println("删除文件失败：" + file + "，错误：" + e.getMessage());
                }
            });
    }
}