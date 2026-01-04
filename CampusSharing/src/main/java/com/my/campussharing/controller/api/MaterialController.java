package com.my.campussharing.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.config.FileUploadConfig;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.MaterialTag;
import com.my.campussharing.domain.Tag;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.service.impl.MaterialTagServiceImpl;
import com.my.campussharing.service.impl.TagServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 小程序资料管理控制器
 * 
 * @author 26440
 * @since 2025-11-21
 */
@RestController("apiMaterialController")
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private MaterialTagServiceImpl materialTagService;

    @Autowired
    private TagServiceImpl tagService;

    @Autowired
    private FileUploadConfig fileUploadConfig;
    
    // 文件访问URL前缀
    @Value("${file.upload.domain:http://localhost:8080}")
    private String domain;

    /**
     * 获取热门资料（根据浏览次数和下载次数）
     * 小程序端调用
     * @return 热门资料列表
     * 查询构造器QueryWrapper：
     * 1. 筛选条件：reviewStatus = 1（已审核）, status = 0（正常）, isPublic = 1（公开）, isDeleted = 0（未删除）
     * 2. 排序：viewCount（浏览次数）降序, downloadCount（下载次数）降序
     */
    @GetMapping("hot")
    public AjaxResult getHotMaterials(@RequestParam(defaultValue = "10") Integer limit){
        // 调用service层获取热门资料
        try {
            List<Material> hotMaterials = materialService.getHotMaterials(limit);
            return AjaxResult.success(hotMaterials);
        } catch (Exception e) {
            return AjaxResult.error("获取热门资料失败");
        }
    }

    /**
     * 根据分类ID获取资料列表
     * 小程序端调用
     * @param categoryId 分类ID
     * @return 资料列表
     * 返回码：200 成功
     * 返回示例：{
     *     "code": 200,
     *     "msg": "成功",
     *     "data": [
     *         {
     *             "id": 1,
     *             "title": "资料1",
     *             "cover": "https://example.com/cover1.jpg",
     *             "description": "这是资料1的描述",
     *             "fileUrl": "https://example.com/file1.pdf",
     *             "fileType": "pdf",
     *             "categoryId": 1,
     *             "categoryName": "课程资料",
     *             "uploaderId": 1,
     *             "uploaderName": "用户A",
     *             "reviewStatus": 1,
     *             "status": 1,
     *             "isPublic": 1,
     *             "isDeleted": 0,
     *             "viewCount": 100,
     *             "downloadCount": 50,
     *             "uploadTime": "2025-11-21T10:00:00",
     *             "updateTime": "2025-11-21T10:00:00"
     *         },
     *         ...
     *     ]
     * }
     * 查询构造器QueryWrapper：
     * 1. 筛选条件：categoryId = #{categoryId}, reviewStatus = 1（已审核）, status = 0（正常）, isPublic = 1（公开）, isDeleted = 0（未删除）
     * 2. 排序：create_time（创建时间）降序
     */
    @GetMapping("category/{categoryId}")
    public AjaxResult getMaterialsByCategoryId(@PathVariable Integer categoryId){
        // 调用service层获取分类下的资料
        try {
            List<Material> materials = materialService.getMaterialsByCategoryId(categoryId);
            return AjaxResult.success(materials);
        } catch (Exception e) {
            return AjaxResult.error("获取分类下的资料失败");
        }
    }

    /**
     * 获取最新资料（根据上传时间排序）
     * 小程序端调用
     * @param limit 数量限制，默认10条
     * @return 最新资料列表
     * 返回码：200 成功
     * 返回示例：{
     *     "code": 200,
     *     "msg": "成功",
     *     "data": [
     *         {
     *             "id": 1,
     *             "title": "最新资料1",
     *             "cover": "https://example.com/cover1.jpg",
     *             "description": "这是最新资料1的描述",
     *             "fileUrl": "https://example.com/file1.pdf",
     *             "fileType": "pdf",
     *             "categoryId": 1,
     *             "categoryName": "课程资料",
     *             "uploaderId": 1,
     *             "uploaderName": "用户A",
     *             "reviewStatus": 1,
     *             "status": 1,
     *             "isPublic": 1,
     *             "isDeleted": 0,
     *             "viewCount": 100,
     *             "downloadCount": 50,
     *             "uploadTime": "2025-11-21T10:00:00",
     *             "updateTime": "2025-11-21T10:00:00"
     *         },
     *         ...
     *     ]
     * }
     * 查询构造器QueryWrapper：
     * 1. 筛选条件：reviewStatus = 1（已审核）, status = 0（正常）, isPublic = 1（公开）, isDeleted = 0（未删除）
     * 2. 排序：upload_time（上传时间）降序
     */
    @GetMapping("latest")
    public AjaxResult getLatestMaterials(@RequestParam(defaultValue = "20") Integer limit){
        // 调用service层获取最新资料
        try {
            List<Material> latestMaterials = materialService.getLatestMaterials(limit);
            return AjaxResult.success(latestMaterials);
        } catch (Exception e) {
            return AjaxResult.error("获取最新资料失败");
        }
    }

    /**
     * 获取用户上传的资料列表
     * 小程序端调用
     * @param userId 用户ID
     * @return 用户上传的资料列表
     * 返回码：200 成功
     * 返回示例：{
     *     "code": 200,
     *     "msg": "成功",
     *     "data": [
     *         {
     *             "id": 1,
     *             "title": "用户上传的资料1",
     *             "cover": "https://example.com/cover1.jpg",
     *             "description": "这是用户上传的资料1的描述",
     *             "fileUrl": "https://example.com/file1.pdf",
     *             "fileType": "pdf",
     *             "categoryId": 1,
     *             "categoryName": "课程资料",
     *             "uploaderId": 1,
     *             "uploaderName": "用户A",
     *             "reviewStatus": 1,
     *             "status": 1,
     *             "isPublic": 1,
     *             "isDeleted": 0,
     *             "viewCount": 100,
     *             "downloadCount": 50,
     *             "uploadTime": "2025-11-21T10:00:00",
     *             "updateTime": "2025-11-21T10:00:00"
     *         },
     *         ...
     *     ]
     * }
     * 查询构造器QueryWrapper：
     * 1. 筛选条件：uploader_id = #{userId}, reviewStatus = 1（已审核）, status = 0（正常）, isPublic = 1（公开）, isDeleted = 0（未删除）
     * 2. 排序：upload_time（上传时间）降序
     */
    @GetMapping("user/{userId}")
    public AjaxResult getUserUploadedMaterials(@PathVariable Integer userId){
        // 调用service层获取用户上传的资料
        try {
            List<Material> materials = materialService.getUserUploadedMaterials(userId);
            return AjaxResult.success(materials);
        } catch (Exception e) {
            return AjaxResult.error("获取用户上传的资料失败");
        }
    }

     /**
     * 根据资料ID获取资料详情
     * @param id 资料ID
     * @return 资料详情
     */
    @GetMapping("detail/{id}")
    public AjaxResult getMaterialById(@PathVariable Integer id){
        // 调用service层根据ID获取资料详情
        try {
            Material material = materialService.getMaterialById(id);
            return AjaxResult.success(material);
        } catch (Exception e) {
            return AjaxResult.error("根据资料ID获取资料详情失败");
        }
    }
    
    /**
     * 增加资料浏览次数
     * @param id 资料ID
     * @return 操作结果
     */
    @PostMapping("view/{id}")
    public AjaxResult incrementViewCount(@PathVariable Integer id){
        // 调用service层增加资料浏览次数
        try {
            boolean result = materialService.incrementViewCount(id);
            if (result) {
                return AjaxResult.success("增加浏览次数成功");
            } else {
                return AjaxResult.error("增加浏览次数失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("增加浏览次数异常：" + e.getMessage());
        }
    }


    /**
     * 根据标题、内容、标签搜索资料
     * @param keyword 关键词
     * @return 资料列表
     */
    @GetMapping("/search")
    public AjaxResult searchMaterials(@RequestParam String keyword) {
        // 调用service层根据关键词搜索资料
        try {
            List<Material> materials = materialService.searchMaterials(keyword);
            return AjaxResult.success(materials);
        } catch (Exception e) {
            return AjaxResult.error("根据关键词搜索资料失败");
        }
    }

    /**
     * 根据资料ID获取所关联标签
     * @param id 资料ID
     * @return 标签列表
     */
     @GetMapping("/Mtags/{id}")
    public AjaxResult getTagsByMaterialId(@PathVariable Integer id) {
        // 调用service层根据资料ID获取标签
        // 调用service层根据资料ID获取标签
        try {
            List<Tag> tags = materialTagService.getTagByMaterialId(id);
//         System.out.println("根据资料ID获取所关联标签：" + tags);
            return AjaxResult.success(tags);
        } catch (Exception e) {
            return AjaxResult.error("根据资料ID获取所关联标签失败");
        }
    }

    /**
     * 获取标签ID和资料ID新增关联记录
     * materialTagService.insertMaterialTags(materialId, tagId);
     * @return 新增结果
     */
     @PostMapping("/Mtags")
    public AjaxResult insertMaterialTag(@RequestBody Map<String, Object> request) {
        Integer materialId = null;
        List<Integer> tagId = null;
        
        // 1.校验参数是否为空
        try {
            materialId = (Integer) request.get("materialId");
            tagId = (List<Integer>) request.get("tagId");
            
            if (materialId == null || tagId == null || tagId.isEmpty()) {
                return AjaxResult.error("参数不能为空");
            }
            // 2.校验标签是否存在且启用
            // 调用service层根据标签ID查询标签是否存在且启用
            List<Tag> tags = tagService.listByIds(tagId);
            if (tags.size() != tagId.size()) {
                return AjaxResult.error("标签不存在或已禁用");
            }
        } catch (Exception e) {
            return AjaxResult.error("参数校验失败：" + e.getMessage());
        }

        // 3. 通过for循环调用service层新增关联记录
        try {
            for (Integer tagid : tagId) {
                // 调用service层新增关联记录
                MaterialTag materialTag = new MaterialTag();
                materialTag.setMaterial_id(materialId);
                materialTag.setTag_id(tagid);
                boolean isSuccess = materialTagService.insertMaterialTag(materialTag);
                if (!isSuccess) {
                    return AjaxResult.error("新增关联记录失败");
                }
            }
        } catch (Exception e) {
            return AjaxResult.error("新增关联记录失败：" + e.getMessage());
        }
        return AjaxResult.success("新增关联记录成功");
    }


    /**
     * 获取标签ID和资料ID更新关联记录
     * 遍历根据资料ID，如果资料ID不存在，则执行新增关联记录；如果资料ID存在且遍历查询标签ID，标签ID与获取的标签ID不一致则删除关联记录，如果标签ID不存在则新增关联记录；
     */
    @PutMapping("/UpdateMtags")
    public AjaxResult updateMaterialTag(@RequestBody Map<String, Object> request) {
        Integer materialId = null;
        List<Integer> newTagIds = null;

        // 1.校验参数是否为空
        try {
            materialId = (Integer) request.get("materialId");
            newTagIds = (List<Integer>) request.get("tagId");

            if (materialId == null) {
                return AjaxResult.error("资料ID不能为空");
            }
            // 允许标签ID为空，表示移除所有标签关联
            if (newTagIds == null) {
                newTagIds = new ArrayList<>();
            }
            // 2.如果有标签ID，校验标签是否存在且启用
            if (!newTagIds.isEmpty()) {
                // 调用service层根据标签ID查询标签是否存在且启用
                List<Tag> tags = tagService.listByIds(newTagIds);
                if (tags.size() != newTagIds.size()) {
                    return AjaxResult.error("标签不存在或已禁用");
                }
            }
        } catch (Exception e) {
            return AjaxResult.error("参数校验失败：" + e.getMessage());
        }
        // 3.调用service层更新关联记录
        try {
            // 获取当前资料ID的所有关联标签ID列表
            List<Tag> currentTags = materialTagService.getTagByMaterialId(materialId);
            List<Integer> currentTagIds = currentTags.stream()
                    .map(Tag::getId)
                    .collect(Collectors.toList());
            
            // 4.遍历当前关联标签ID列表，如果不在新的标签ID列表中，则删除关联记录
            for (Integer currentTagId : currentTagIds) {
                if (!newTagIds.contains(currentTagId)) {
                    boolean deleteSuccess = materialTagService.deleteByMaterialIdAndTagId(materialId, currentTagId);
                    if (!deleteSuccess) {
                        return AjaxResult.error("删除关联记录失败");
                    }
                }
            }
            
            // 5.遍历新的标签ID列表，如果不在当前关联标签ID列表中，则新增关联记录
            for (Integer newTagId : newTagIds) {
                if (!currentTagIds.contains(newTagId)) {
                    MaterialTag materialTag = new MaterialTag();
                    materialTag.setMaterial_id(materialId);
                    materialTag.setTag_id(newTagId);
                    boolean insertSuccess = materialTagService.insertMaterialTag(materialTag);
                    if (!insertSuccess) {
                        return AjaxResult.error("新增关联记录失败");
                    }
                }
            }
        } catch (Exception e) {
            return AjaxResult.error("更新关联记录失败：" + e.getMessage());
        }
        return AjaxResult.success("更新关联记录成功");
    }


    /**
     * 根据资料ID和标签ID删除关联关系
     * @param materialId 资料ID
     * @param tagIds 标签ID
     * @return 删除影响行数
     */
    @DeleteMapping("/Mtags/{materialId}/{tagIds}")
    public AjaxResult deleteMaterialTag(@PathVariable Integer materialId, @PathVariable List<Integer> tagIds) {
        // 1.校验参数是否为空
        try {
            if (materialId == null || tagIds == null || tagIds.isEmpty()) {
                return AjaxResult.error("参数不能为空");
            }
        } catch (Exception e) {
            return AjaxResult.error("参数校验失败");
        }
        // 2.调用service层根据资料ID和标签ID删除关联关系
        try {
            for (Integer tagId : tagIds) {
                boolean isSuccess = materialTagService.deleteByMaterialIdAndTagId(materialId, tagId);
                if (!isSuccess) {
                    return AjaxResult.error("删除关联记录失败");
                }
            }
        } catch (Exception e) {
            return AjaxResult.error("删除关联记录失败");
        }
        return AjaxResult.success("删除关联记录成功");
    }

    /**
     * 文件上传（小程序端）
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/upload")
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
     * 添加资料（小程序端）
     * @param material 资料信息
     * @return 添加结果
     */
    @PostMapping
    public AjaxResult add(@RequestBody Material material, HttpServletRequest request) {
        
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

    /**根据资料ID删除资料，可以单个删除，也可以批量删除
     * @return 删除结果
     * 前端请求示例：
     * DELETE /api/material/delete/123
     * DELETE /api/material/delete/123,456,789
     * 注意：删除操作会将关联的标签记录也删除
     */
    @DeleteMapping("/delete/{materialId}")
    public AjaxResult deleteMaterialById(@PathVariable("materialId") Integer[] materialIds) {
        // 1.校验参数
        if (materialIds == null || materialIds.length == 0) {
            return AjaxResult.error("参数不能为空");
        }

        // 2.调用service层根据资料ID逻辑删除资料，更新isDeleted为1
        try {
            // 遍历资料ID数组
            for (Integer materialId : materialIds) {
                // 2.1 删除关联的标签记录
                materialTagService.deleteByMaterialId(materialId);
                // 2.2 逻辑删除资料
                materialService.deleteMaterial(materialId);
            }
        } catch (Exception e) {
            return AjaxResult.error("删除失败" + e.getMessage());
        }

        return AjaxResult.success("删除成功");
    }

    /**根据资料ID更新资料
     * @param material 资料信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public AjaxResult updateMaterial(@RequestBody Material material) {
        // 根据资料ID查询资料审核状态是已审核或者驳回的，更新资料时更新审核状态为待审核
        // 1.校验参数
        if (material.getId() == null) {
            return AjaxResult.error("资料ID不能为空");
        }
        try {
            Material existingMaterial = materialService.getById(material.getId());
            if (existingMaterial == null) {
                return AjaxResult.error("资料不存在");
            }
            if (existingMaterial.getReviewStatus() == 1 || existingMaterial.getReviewStatus() == 2) {
                material.setReviewStatus(0); // 0-待审核
            }
            // 保留原上传者ID，确保缓存清除逻辑能正常执行
            material.setUploaderId(existingMaterial.getUploaderId());
            // 2.调用service层更新资料
            boolean isSuccess = materialService.updateMaterial(material);
            if (!isSuccess) {
                return AjaxResult.error("更新失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新失败");
        }
        return AjaxResult.success("更新成功", material);
    }
    
    /**
     * 删除文件
     * @param fileUrl 文件URL
     * @return 删除结果
     */
    @DeleteMapping("/delete-file")
    public AjaxResult deleteFile(@RequestParam("fileUrl") String fileUrl) {
        try {
            // 获取文件系统中的真实路径
            String uploadPath = fileUploadConfig.getDocumentPath();
            String avatarPath = fileUploadConfig.getAvatarPath();
            
            String realFilePath;
            if (fileUrl.startsWith("/avatar")) {
                // 头像文件
                realFilePath = avatarPath + fileUrl.replace("/avatar", "");
            } else if (fileUrl.startsWith("/document")) {
                // 资料文件或封面
                realFilePath = uploadPath + fileUrl.replace("/document", "");
            } else {
                return AjaxResult.error("无效的文件路径");
            }
            
            Path filePath = Paths.get(realFilePath);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return AjaxResult.success("文件删除成功");
            } else {
                return AjaxResult.error("文件不存在");
            }
        } catch (Exception e) {
            return AjaxResult.error("文件删除失败：" + e.getMessage());
        }
    }
}
