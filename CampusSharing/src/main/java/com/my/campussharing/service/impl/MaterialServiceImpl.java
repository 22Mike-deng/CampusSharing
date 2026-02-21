package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.Material;
import com.my.campussharing.mapper.MaterialMapper;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * @author 20225080902007
 * @description 针对表【material(资料表)】的数据库操作Service实现
 * @createDate 2025-11-06 16:39:33
 * @Entity com.my.campussharing.domain.Material
 */
@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material>
    implements MaterialService{

    @Autowired
    private MaterialMapper materialMapper;
    
    @Autowired
    private RedisService redisService;
    
    // 资料缓存前缀
    private static final String MATERIAL_CACHE_PREFIX = "material:";

//    分页查询资料列表
    @Override
    public IPage<Material> getMaterialPage(Page<Material> page, String title, Integer categoryId, Integer uploaderId, Integer reviewStatus, Integer status, Integer isPublic) {
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("review_status");
        queryWrapper.orderByAsc("sort_order");
        queryWrapper.orderByDesc("create_time");
            
        // 添加未删除条件
        queryWrapper.eq("is_deleted", 0);
        
        if (StringUtils.hasText(title)) {
            queryWrapper.like("title", title);
        }
        
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        
        if (uploaderId != null) {
            queryWrapper.eq("uploader_id", uploaderId);
        }
        
        if (reviewStatus != null) {
            queryWrapper.eq("review_status", reviewStatus);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        if (isPublic != null) {
            queryWrapper.eq("is_public", isPublic);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        return this.page(page, queryWrapper);
    }

        /**
         * 根据ID查询资料详情
         * @param id 资料ID
         * @return 资料详情
         */
    @Override
    public Material getMaterialById(Integer id) {
        // 构建缓存键
        String cacheKey = MATERIAL_CACHE_PREFIX + "detail:" + id;
        
        // 先从缓存中获取
        Material cachedMaterial = (Material) redisService.getCache(cacheKey);
        if (cachedMaterial != null) {
            return cachedMaterial;
        }
        
        // 缓存中没有，从数据库查询
        Material material = materialMapper.getMaterialById(id);
        
        // 将结果存入缓存，设置过期时间为30分钟
        if (material != null) {
            redisService.setCache(cacheKey, material, 1800);
        }
        
        return material;
    }

        /**
         * 添加资料
         * @param material 资料实体
         * @return 是否添加成功
         */
    @Override
    public boolean addMaterial(Material material) {
        // 设置创建时间和更新时间为当前时间
        LocalDateTime now = LocalDateTime.now();
        material.setCreateTime(now);
        material.setUpdateTime(now);
        
        boolean result = this.save(material);
        
        if (result) {
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            // 清除分类下的资料缓存
            if (material.getCategoryId() != null) {
                clearCategoryMaterialsCache(material.getCategoryId());
            }
            // 清除用户上传的资料缓存
            if (material.getUploaderId() != null) {
                clearUserMaterialsCache(material.getUploaderId());
            }
        }
        
        return result;
    }

        /**
         * 更新资料信息
         * @param material 资料实体
         * @return 是否更新成功
         */
    @Override
    public boolean updateMaterial(Material material) {
        // 设置更新时间为当前时间
        material.setUpdateTime(LocalDateTime.now());
        
        // 获取原始资料，用于清除旧分类的缓存
        Material originalMaterial = this.getById(material.getId());
        
        boolean result = this.updateById(material);
        
        if (result) {
            // 清除资料详情缓存
            clearMaterialDetailCache(material.getId());
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存（旧分类）
            if (originalMaterial != null && originalMaterial.getCategoryId() != null) {
                clearCategoryMaterialsCache(originalMaterial.getCategoryId());
            }
            
            // 清除分类下的资料缓存（新分类）
            if (material.getCategoryId() != null) {
                clearCategoryMaterialsCache(material.getCategoryId());
            }
            
            // 清除用户上传的资料缓存
            if (material.getUploaderId() != null) {
                clearUserMaterialsCache(material.getUploaderId());
            }
        }
        
        return result;
    }

        /**
         * 删除资料
         * @param id 资料ID
         * @return 是否删除成功
         */
    @Override
    public boolean deleteMaterial(Integer id) {
        // 获取原始资料，用于清除相关缓存
        Material originalMaterial = this.getById(id);
        
        UpdateWrapper<Material> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("is_deleted", 1)
                .set("update_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        
        if (result) {
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存
            if (originalMaterial != null && originalMaterial.getCategoryId() != null) {
                clearCategoryMaterialsCache(originalMaterial.getCategoryId());
            }
            
            // 清除用户上传的资料缓存
            if (originalMaterial != null && originalMaterial.getUploaderId() != null) {
                clearUserMaterialsCache(originalMaterial.getUploaderId());
            }
        }
        
        return result;
    }
        /**
         * 批量删除资料
         * @param ids 资料ID列表
         * @return 是否删除成功
         */
    @Override
    public boolean batchDeleteMaterials(List<Integer> ids) {
        // 获取原始资料列表，用于清除相关缓存
        List<Material> originalMaterials = this.listByIds(ids);
        
        UpdateWrapper<Material> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id", ids)
                .set("is_deleted", 1)
                .set("update_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        
        if (result) {
            // 清除资料详情缓存
            for (Integer id : ids) {
                clearMaterialDetailCache(id);
            }
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存和用户上传的资料缓存
            for (Material material : originalMaterials) {
                if (material != null) {
                    // 清除分类下的资料缓存
                    if (material.getCategoryId() != null) {
                        clearCategoryMaterialsCache(material.getCategoryId());
                    }
                    // 清除用户上传的资料缓存
                    if (material.getUploaderId() != null) {
                        clearUserMaterialsCache(material.getUploaderId());
                    }
                }
            }
        }
        
        return result;
    }
        /**
         * 更新资料状态
         * @param id 资料ID
         * @param status 状态
         * @return 是否更新成功
         */
    @Override
    public boolean updateMaterialStatus(Integer id, Integer status) {
        // 获取原始资料，用于清除相关缓存
        Material originalMaterial = this.getById(id);
        
        UpdateWrapper<Material> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("status", status)
                .set("update_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        
        if (result) {
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存
            if (originalMaterial != null && originalMaterial.getCategoryId() != null) {
                clearCategoryMaterialsCache(originalMaterial.getCategoryId());
            }
            
            // 清除用户上传的资料缓存
            if (originalMaterial != null && originalMaterial.getUploaderId() != null) {
                clearUserMaterialsCache(originalMaterial.getUploaderId());
            }
        }
        
        return result;
    }
        /**
         * 批量更新资料状态
         * @param ids 资料ID列表
         * @param status 状态
         * @return 是否更新成功
         */
    @Override
    public boolean batchUpdateMaterialStatus(List<Integer> ids, Integer status) {
        // 获取原始资料列表，用于清除相关缓存
        List<Material> originalMaterials = this.listByIds(ids);
        
        UpdateWrapper<Material> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id", ids)
                .set("status", status)
                .set("update_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        
        if (result) {
            // 清除资料详情缓存
            for (Integer id : ids) {
                clearMaterialDetailCache(id);
            }
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存和用户上传的资料缓存
            for (Material material : originalMaterials) {
                if (material != null) {
                    // 清除分类下的资料缓存
                    if (material.getCategoryId() != null) {
                        clearCategoryMaterialsCache(material.getCategoryId());
                    }
                    // 清除用户上传的资料缓存
                    if (material.getUploaderId() != null) {
                        clearUserMaterialsCache(material.getUploaderId());
                    }
                }
            }
        }
        
        return result;
    }
        /**
         * 更新资料审核状态
         * @param id 资料ID
         * @param reviewStatus 审核状态
         * @param reviewerId 审核人ID
         * @return 是否更新成功
         */
    @Override
    public boolean updateMaterialReviewStatus(Integer id, Integer reviewStatus, Integer reviewerId) {
        // 获取原始资料，用于清除相关缓存
        Material originalMaterial = this.getById(id);
        
        UpdateWrapper<Material> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("review_status", reviewStatus)
                .set("reviewer_id", reviewerId)
                .set("review_time", LocalDateTime.now())
                .set("update_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        
        if (result) {
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存
            if (originalMaterial != null && originalMaterial.getCategoryId() != null) {
                clearCategoryMaterialsCache(originalMaterial.getCategoryId());
            }
            
            // 清除用户上传的资料缓存
            if (originalMaterial != null && originalMaterial.getUploaderId() != null) {
                clearUserMaterialsCache(originalMaterial.getUploaderId());
            }
        }
        
        return result;
    }
        /**
         * 批量更新资料审核状态
         * @param ids 资料ID列表
         * @param reviewStatus 审核状态
         * @param reviewerId 审核人ID
         * @return 是否更新成功
         */
    @Override
    public boolean batchUpdateMaterialReviewStatus(List<Integer> ids, Integer reviewStatus, Integer reviewerId) {
        // 获取原始资料列表，用于清除相关缓存
        List<Material> originalMaterials = this.listByIds(ids);
        
        UpdateWrapper<Material> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id", ids)
                .set("review_status", reviewStatus)
                .set("reviewer_id", reviewerId)
                .set("review_time", LocalDateTime.now())
                .set("update_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        
        if (result) {
            // 清除资料详情缓存
            for (Integer id : ids) {
                clearMaterialDetailCache(id);
            }
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存和用户上传的资料缓存
            for (Material material : originalMaterials) {
                if (material != null) {
                    // 清除分类下的资料缓存
                    if (material.getCategoryId() != null) {
                        clearCategoryMaterialsCache(material.getCategoryId());
                    }
                    // 清除用户上传的资料缓存
                    if (material.getUploaderId() != null) {
                        clearUserMaterialsCache(material.getUploaderId());
                    }
                }
            }
        }
        
        return result;
    }
        /**
         * 更新资料公开状态
         * @param id 资料ID
         * @param publicStatus 是否公开
         * @return 是否更新成功
         */
    @Override
    public boolean updateMaterialPublicStatus(Integer id, Boolean publicStatus) {
        // 获取原始资料，用于清除相关缓存
        Material originalMaterial = this.getById(id);
        
        boolean result = this.update(new UpdateWrapper<Material>()
                .eq("id", id)
                .set("is_public", publicStatus ? 1 : 0)
                .set("update_time", LocalDateTime.now()));
        
        if (result) {
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
            
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            
            // 清除热门资料缓存
            clearHotMaterialsCache();
            
            // 清除分类下的资料缓存
            if (originalMaterial != null && originalMaterial.getCategoryId() != null) {
                clearCategoryMaterialsCache(originalMaterial.getCategoryId());
            }
            
            // 清除用户上传的资料缓存
            if (originalMaterial != null && originalMaterial.getUploaderId() != null) {
                clearUserMaterialsCache(originalMaterial.getUploaderId());
            }
        }
        
        return result;
    }
        /**
     * 增加资料下载次数
     * @param id 资料ID
     * @return 下载次数
     */
    @Override
    public int increaseDownloadCount(Integer id) {
        int result = materialMapper.increaseDownloadCount(id);
        
        if (result > 0) {
            // 清除热门资料缓存
            clearHotMaterialsCache();
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
        }
        
        return result;
    }
    
    /**
     * 增加资料浏览次数
     * @param id 资料ID
     * @return 浏览次数
     */
    @Override
    public int increaseViewCount(Integer id) {
        // 获取资料信息，用于获取分类ID
        Material material = this.getById(id);
        
        int result = materialMapper.increaseViewCount(id);
        
        if (result > 0) {
            // 清除热门资料缓存
            clearHotMaterialsCache();
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
            // 清除分类资料缓存
            if (material != null && material.getCategoryId() != null) {
                clearCategoryMaterialsCache(material.getCategoryId());
            }
        }
        
        return result;
    }
    
    /**
     * 增加资料下载次数
     * @param id 资料ID
     * @return 是否成功
     */
    @Override
    public boolean incrementDownloadCount(Integer id) {
        boolean result = materialMapper.increaseDownloadCount(id) > 0;
        
        if (result) {
            // 清除热门资料缓存
            clearHotMaterialsCache();
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
        }
        
        return result;
    }
    
    /**
     * 增加资料浏览次数
     * @param id 资料ID
     * @return 是否成功
     */
    @Override
    public boolean incrementViewCount(Integer id) {
        // 获取资料信息，用于获取分类ID
        Material material = this.getById(id);
        
        boolean result = materialMapper.increaseViewCount(id) > 0;
        
        if (result) {
            // 清除热门资料缓存
            clearHotMaterialsCache();
            // 清除最新资料缓存
            clearLatestMaterialsCache();
            // 清除资料详情缓存
            clearMaterialDetailCache(id);
            // 清除分类资料缓存
            if (material != null && material.getCategoryId() != null) {
                clearCategoryMaterialsCache(material.getCategoryId());
            }
        }
        
        return result;
    }
        /**
     * 获取热门资料
     * @param limit 数量限制
     * @return 热门资料列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Material> getHotMaterials(Integer limit) {
        // 构建缓存键
        String cacheKey = MATERIAL_CACHE_PREFIX + "hot:" + limit;
        
        // 先从缓存中获取
        List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
        if (cachedMaterials != null) {
            return cachedMaterials;
        }
        
        // 缓存中没有，从数据库查询
        List<Material> hotMaterials = materialMapper.getHotMaterials(limit);
        
        // 将结果存入缓存，设置过期时间为30分钟
        redisService.setCache(cacheKey, hotMaterials, 1800);
        
        return hotMaterials;
    }
    /**
     * 获取最新资料
     * @param limit 数量限制
     * @return 最新资料列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Material> getLatestMaterials(Integer limit) {
        // 构建缓存键
        String cacheKey = MATERIAL_CACHE_PREFIX + "latest:" + limit;
        
        // 先从缓存中获取
        List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
        if (cachedMaterials != null) {
            return cachedMaterials;
        }
        
        // 缓存中没有，从数据库查询
        List<Material> latestMaterials = materialMapper.getLatestMaterials(limit);
        
        // 将结果存入缓存，设置过期时间为30分钟
        redisService.setCache(cacheKey, latestMaterials, 1800);
        
        return latestMaterials;
    }
        /**
     * 获取分类下的资料
     * @param categoryId 分类ID
     * @return 资料列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Material> getMaterialsByCategoryId(Integer categoryId) {
        // 构建缓存键
        String cacheKey = MATERIAL_CACHE_PREFIX + "category:" + categoryId;
        
        // 先从缓存中获取
        List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
        if (cachedMaterials != null) {
            return cachedMaterials;
        }
        
        // 缓存中没有，从数据库查询
        List<Material> materials = materialMapper.getMaterialsByCategoryId(categoryId);
        
        // 将结果存入缓存，设置过期时间为30分钟
        redisService.setCache(cacheKey, materials, 1800);
        
        return materials;
    }

    /**
         * 获取用户上传的资料
         * @param userId 用户ID
         * @return 资料列表
         */
    @Override
    @SuppressWarnings("unchecked")
    public List<Material> getUserUploadedMaterials(Integer userId) {
        // 构建缓存键
        String cacheKey = MATERIAL_CACHE_PREFIX + "user:" + userId;
        
        // 先从缓存中获取
        List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
        if (cachedMaterials != null) {
            return cachedMaterials;
        }
        
        // 缓存中没有，从数据库查询
        List<Material> materials = materialMapper.getUserUploadedMaterials(userId);
        
        // 将结果存入缓存，设置过期时间为30分钟
        redisService.setCache(cacheKey, materials, 1800);
        
        return materials;
    }

    /**
     * 根据标题、内容、标签搜索资料
     * @param keyword 关键词
     * @return 资料列表
     */
    @Override
    public List<Material> searchMaterials(String keyword) {
        return materialMapper.searchMaterials(keyword);
    }
    
    /**
     * 清除资料相关的所有缓存
     */
    private void clearMaterialCache() {
        // 清除热门资料缓存前缀
        redisService.deleteCacheByPrefix(MATERIAL_CACHE_PREFIX + "hot:");
        // 清除最新资料缓存前缀
        redisService.deleteCacheByPrefix(MATERIAL_CACHE_PREFIX + "latest:");
        // 清除分类资料缓存前缀
        redisService.deleteCacheByPrefix(MATERIAL_CACHE_PREFIX + "category:");
    }
    
    /**
     * 清除指定资料的缓存
     * @param materialId 资料ID
     */
    private void clearMaterialDetailCache(Integer materialId) {
        // 清除资料详情缓存
        redisService.deleteCache(MATERIAL_CACHE_PREFIX + "detail:" + materialId);
    }
    
    /**
     * 清除用户上传的资料缓存
     * @param userId 用户ID
     */
    private void clearUserMaterialsCache(Integer userId) {
        redisService.deleteCache(MATERIAL_CACHE_PREFIX + "user:" + userId);
    }
    
    /**
     * 清除指定分类下的资料缓存
     * @param categoryId 分类ID
     */
    private void clearCategoryMaterialsCache(Integer categoryId) {
        redisService.deleteCache(MATERIAL_CACHE_PREFIX + "category:" + categoryId);
    }
    
    /**
     * 清除热门资料缓存
     */
    private void clearHotMaterialsCache() {
        redisService.deleteCacheByPrefix(MATERIAL_CACHE_PREFIX + "hot:");
    }
    
    /**
     * 清除最新资料缓存
     */
    private void clearLatestMaterialsCache() {
        redisService.deleteCacheByPrefix(MATERIAL_CACHE_PREFIX + "latest:");
    }
    
    @Override
    public java.util.Set<String> getAllFileUrls() {
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0)
                   .select("file_url");
        
        return this.list(queryWrapper)
                .stream()
                .map(Material::getFileUrl)
                .filter(java.util.Objects::nonNull)
                .filter(url -> !url.isEmpty())
                .collect(java.util.stream.Collectors.toSet());
    }
    
    @Override
    public java.util.Set<String> getAllCoverUrls() {
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0)
                   .select("cover");
        
        return this.list(queryWrapper)
                .stream()
                .map(Material::getCover)
                .filter(java.util.Objects::nonNull)
                .filter(url -> !url.isEmpty())
                .collect(java.util.stream.Collectors.toSet());
    }

}