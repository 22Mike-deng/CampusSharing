package com.my.campussharing.controller.admin;

import com.my.campussharing.annotation.RequireRole;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.config.FileUploadConfig;
import com.my.campussharing.domain.Material;
import com.my.campussharing.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 管理员下载管理控制器
 * 
 * @author 20225080902007
 * @since 2025-12-18
 */
@RestController
@RequestMapping("/admin/material")
@RequireRole(value = {1}, name = "管理员", desc = "管理员下载接口需要管理员权限")
public class AdminDownloadController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private FileUploadConfig fileUploadConfig;

    /**
     * 查看或下载资料文件
     * @param id 资料ID
     * @param response 响应对象
     */
    @GetMapping("/view/{id}")
    public void viewMaterialFile(@PathVariable Integer id, HttpServletResponse response) {
        // 获取资料信息
        Material material = materialService.getMaterialById(id);
        if (material == null || material.getIsDeleted() == 1) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "资料不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        // 获取文件URL和文件名
        String fileUrl = material.getFileUrl();
        String fileName = material.getTitle();
        if (fileUrl == null || fileUrl.isEmpty()) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        // 获取文件扩展名
        String fileExtension = "";
        if (fileUrl.contains(".")) {
            fileExtension = fileUrl.substring(fileUrl.lastIndexOf(".")).toLowerCase();
        }

        // 构建完整的文件路径
        String documentPath = fileUploadConfig.getDocumentPath();
        // 处理相对路径
        if (documentPath.startsWith("./")) {
            String projectRoot = System.getProperty("user.dir");
            documentPath = projectRoot + documentPath.substring(1);
        }

        // 去掉fileUrl中的/document/前缀
        String relativePath = fileUrl.replaceFirst("/document/", "");
        Path filePath = Paths.get(documentPath, relativePath);

        // 检查文件是否存在
        if (!Files.exists(filePath)) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try {
            // 根据文件类型设置不同的处理方式
            if (isPreviewable(fileExtension)) {
                // 在线查看文件
                previewFile(filePath, response, fileExtension);
            } else {
                // 直接下载文件
                downloadFile(filePath, response, fileName + fileExtension);
            }
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "文件处理失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 直接下载资料文件
     * @param id 资料ID
     * @param response 响应对象
     */
    @GetMapping("/download/{id}")
    public void downloadMaterialFile(@PathVariable Integer id, HttpServletResponse response) {
        // 获取资料信息
        Material material = materialService.getMaterialById(id);
        if (material == null || material.getIsDeleted() == 1) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "资料不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        // 获取文件URL和文件名
        String fileUrl = material.getFileUrl();
        String fileName = material.getTitle();
        if (fileUrl == null || fileUrl.isEmpty()) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        // 获取文件扩展名
        String fileExtension = "";
        if (fileUrl.contains(".")) {
            fileExtension = fileUrl.substring(fileUrl.lastIndexOf(".")).toLowerCase();
        }

        // 构建完整的文件路径
        String documentPath = fileUploadConfig.getDocumentPath();
        // 处理相对路径
        if (documentPath.startsWith("./")) {
            String projectRoot = System.getProperty("user.dir");
            documentPath = projectRoot + documentPath.substring(1);
        }

        // 去掉fileUrl中的/document/前缀
        String relativePath = fileUrl.replaceFirst("/document/", "");
        Path filePath = Paths.get(documentPath, relativePath);

        // 检查文件是否存在
        if (!Files.exists(filePath)) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try {
            // 直接下载文件
            downloadFile(filePath, response, fileName + fileExtension);
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "文件下载失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 检查文件是否可以在线预览
     * @param fileExtension 文件扩展名
     * @return 是否可以在线预览
     */
    private boolean isPreviewable(String fileExtension) {
        // 可以在线预览的文件类型
        String[] previewableTypes = {".txt", ".doc", ".docx", ".xls", ".xlsx", ".pdf", 
                                     ".mp3", ".wav", ".mp4", ".avi", ".mov",
                                     ".png", ".jpeg", ".jpg", ".gif"};
        
        for (String type : previewableTypes) {
            if (type.equalsIgnoreCase(fileExtension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 在线预览文件
     * @param filePath 文件路径
     * @param response 响应对象
     * @param fileExtension 文件扩展名
     * @throws IOException IO异常
     */
    private void previewFile(Path filePath, HttpServletResponse response, String fileExtension) throws IOException {
        // 设置响应头
        response.setContentType(getContentType(fileExtension));
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "inline");
        
        // 读取文件并写入响应流
        try (InputStream inputStream = Files.newInputStream(filePath);
             OutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        }
    }

    /**
     * 下载文件
     * @param filePath 文件路径
     * @param response 响应对象
     * @param fileName 文件名
     * @throws IOException IO异常
     */
    private void downloadFile(Path filePath, HttpServletResponse response, String fileName) throws IOException {
        // 设置响应头
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));
        response.setContentLengthLong(Files.size(filePath));
        
        // 读取文件并写入响应流
        try (InputStream inputStream = Files.newInputStream(filePath);
             OutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        }
    }

    /**
     * 根据文件扩展名获取Content-Type
     * @param fileExtension 文件扩展名
     * @return Content-Type
     */
    private String getContentType(String fileExtension) {
        switch (fileExtension.toLowerCase()) {
            case ".txt":
                return "text/plain; charset=UTF-8";
            case ".doc":
                return "application/msword";
            case ".docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case ".xls":
                return "application/vnd.ms-excel";
            case ".xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case ".pdf":
                return "application/pdf";
            case ".mp3":
                return "audio/mpeg";
            case ".wav":
                return "audio/wav";
            case ".mp4":
                return "video/mp4";
            case ".avi":
                return "video/x-msvideo";
            case ".mov":
                return "video/quicktime";
            case ".png":
                return "image/png";
            case ".jpeg":
            case ".jpg":
                return "image/jpeg";
            case ".gif":
                return "image/gif";
            default:
                return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }
}
