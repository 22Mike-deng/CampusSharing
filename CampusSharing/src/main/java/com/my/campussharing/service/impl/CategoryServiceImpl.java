package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.domain.Category;
import com.my.campussharing.domain.Material;
import com.my.campussharing.mapper.CategoryMapper;
import com.my.campussharing.mapper.MaterialMapper;
import com.my.campussharing.service.CategoryService;
import com.my.campussharing.service.RedisService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 20225080902007
* @description 针对表【category(分类表)】的数据库操作Service实现
* @createDate 2025-11-11 20:23:34
* @updateDate 2025-11-12 实现分类管理相关方法
*/
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category>
    implements CategoryService{
    
    @Autowired
    private MaterialMapper materialMapper;
    
    @Autowired
    private RedisService redisService;
    
    // 分类缓存前缀
    private static final String CATEGORY_CACHE_PREFIX = "category:";
    // 分类树缓存前缀
    private static final String CATEGORY_TREE_CACHE_PREFIX = "category:tree:";

    /**
     * 分页查询分类列表
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 分类名称（模糊查询）
     * @param parentId 父分类ID
     * @param status 状态
     * @return 分页结果
     */
    @Override
    public IPage<Category> getCategoryPage(Integer pageNum, Integer pageSize, String name, Integer parentId, Integer status) {
        // 创建分页对象
        Page<Category> page = new Page<>(pageNum, pageSize);
        
        // 构建查询条件
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        
        // 根据分类名称模糊查询
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like("name", name.trim());
        }
        
        // 根据父分类ID查询
        if (parentId != null) {
            queryWrapper.eq("parent_id", parentId);
        }
        
        // 根据状态查询
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按排序序号升序，创建时间降序排序
        queryWrapper.orderByAsc("sort_order");
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        return baseMapper.selectPage(page, queryWrapper);
    }
    
    /**
     * 获取所有启用的分类列表（树形结构）
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 分类列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Category> getCategoryTree(Integer status) {
        // 构建缓存键
        String cacheKey = CATEGORY_TREE_CACHE_PREFIX + (status != null ? status : "enabled");
        
        // 先从缓存中获取
        List<Category> cachedCategories = (List<Category>) redisService.getCache(cacheKey);
        if (cachedCategories != null) {
            return cachedCategories;
        }
        
        // 缓存中没有，从数据库查询
        // 构建查询条件
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        
        // 根据状态查询
        if (status != null) {
            queryWrapper.eq("status", status);
        } else {
            queryWrapper.eq("status", 0); // 默认只查询启用状态
        }
        
        queryWrapper.orderByAsc("sort_order");
        List<Category> allCategories = baseMapper.selectList(queryWrapper);
        
        // 构建树形结构
        List<Category> categoryTree = buildCategoryTree(allCategories, 0);
        
        // 将结果存入缓存，设置过期时间为30分钟
        redisService.setCache(cacheKey, categoryTree, 1800);
        
        return categoryTree;
    }
    
    /**
     * 递归构建分类树
     * @param allCategories 所有分类列表
     * @param parentId 父分类ID
     * @return 树形结构的分类列表
     */
    private List<Category> buildCategoryTree(List<Category> allCategories, Integer parentId) {
        List<Category> result = new ArrayList<>();
        
        // 筛选出当前父分类下的子分类
        List<Category> children = allCategories.stream()
                .filter(category -> parentId.equals(category.getParentId()))
                .collect(Collectors.toList());
        
        for (Category category : children) {
            // 递归构建子分类树
            List<Category> grandChildren = buildCategoryTree(allCategories, category.getId());
            // 设置子分类列表
            category.setChildren(grandChildren);
            result.add(category);
        }
        
        return result;
    }
    
    /**
     * 根据ID查询分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    @Override
    public Category getCategoryById(Integer id) {
        // 构建缓存键
        String cacheKey = CATEGORY_CACHE_PREFIX + id;
        
        // 先从缓存中获取
        Category cachedCategory = (Category) redisService.getCache(cacheKey);
        if (cachedCategory != null) {
            return cachedCategory;
        }
        
        // 缓存中没有，从数据库查询
        Category category = baseMapper.selectById(id);
        
        // 将结果存入缓存，设置过期时间为30分钟
        if (category != null) {
            redisService.setCache(cacheKey, category, 1800);
        }
        
        return category;
    }
    
    /**
     * 重写save方法，确保添加分类时清除缓存
     */
    @Override
    public boolean save(Category category) {
        boolean result = super.save(category);
        if (result) {
            // 清除分类相关的所有缓存
            clearCategoryCache();
        }
        return result;
    }
    
    /**
     * 重写removeById方法，确保删除分类时清除缓存
     */
    @Override
    public boolean removeById(Serializable id) {
        boolean result = super.removeById(id);
        if (result) {
            // 清除分类相关的所有缓存
            clearCategoryCache();
            // 清除特定分类的缓存
            redisService.deleteCache(CATEGORY_CACHE_PREFIX + id);
        }
        return result;
    }
    
    /**
     * 重写updateById方法，确保更新分类时清除缓存
     */
    @Override
    public boolean updateById(Category category) {
        boolean result = super.updateById(category);
        if (result) {
            // 清除分类相关的所有缓存
            clearCategoryCache();
            // 清除特定分类的缓存
            redisService.deleteCache(CATEGORY_CACHE_PREFIX + category.getId());
        }
        return result;
    }
    
    /**
     * 添加分类
     * @param category 分类信息
     * @return 是否成功
     */
    @Override
    public boolean addCategory(Category category) {
        // 检查分类名称是否已存在
        if (checkCategoryNameExists(category.getName(), null)) {
            throw new RuntimeException("分类名称已存在");
        }
        
        // 设置默认值
        if (category.getParentId() == null) {
            category.setParentId(0); // 默认为顶级分类
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0); // 默认排序序号
        }
        if (category.getStatus() == null) {
            category.setStatus(0); // 默认启用状态
        }
        
        // 设置时间
        Date now = new Date();
        category.setCreateTime(now);
        category.setUpdateTime(now);
        
        boolean result = baseMapper.insert(category) > 0;
        
        // 添加成功后，清除相关缓存
        if (result) {
            clearCategoryCache();
        }
        
        return result;
    }
    
    /**
     * 更新分类信息
     * @param category 分类信息
     * @return 是否成功
     */
    @Override
    public boolean updateCategory(Category category) {
        // 检查分类是否存在
        Category existingCategory = baseMapper.selectById(category.getId());
        if (existingCategory == null) {
            return false;
        }
        
        // 如果修改了分类名称，检查新名称是否已存在
        if (!existingCategory.getName().equals(category.getName())) {
            if (checkCategoryNameExists(category.getName(), category.getId())) {
                throw new RuntimeException("分类名称已存在");
            }
        }
        
        // 检查是否将分类设置为自己的子分类（防止循环引用）
        if (category.getParentId() != null && category.getParentId().equals(category.getId())) {
            throw new RuntimeException("不能将分类设置为自己的子分类");
        }
        
        // 更新时间
        category.setUpdateTime(new Date());
        
        boolean result = baseMapper.updateById(category) > 0;
        
        // 更新成功后，清除相关缓存
        if (result) {
            clearCategoryCache();
            // 清除特定分类的缓存
            redisService.deleteCache(CATEGORY_CACHE_PREFIX + category.getId());
        }
        
        return result;
    }
    
    /**
     * 删除分类
     * @param id 分类ID
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean deleteCategory(Integer id) {
        // 检查分类下是否有子分类
        if (hasChildCategories(id)) {
            throw new RuntimeException("该分类下存在子分类，不能删除");
        }
        
        // 检查分类下是否有资料
        if (hasMaterials(id)) {
            throw new RuntimeException("该分类下存在资料，不能删除");
        }
        
        boolean result = baseMapper.deleteById(id) > 0;
        
        // 删除成功后，清除相关缓存
        if (result) {
            clearCategoryCache();
            // 清除特定分类的缓存
            redisService.deleteCache(CATEGORY_CACHE_PREFIX + id);
        }
        
        return result;
    }
    
    /**
     * 批量删除分类
     * @param ids 分类ID列表
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean batchDeleteCategories(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        
        // 检查每个分类是否可以删除
        for (Integer id : ids) {
            // 检查分类下是否有子分类
            if (hasChildCategories(id)) {
                throw new RuntimeException("ID为" + id + "的分类下存在子分类，不能删除");
            }
            
            // 检查分类下是否有资料
            if (hasMaterials(id)) {
                throw new RuntimeException("ID为" + id + "的分类下存在资料，不能删除");
            }
        }
        
        boolean result = baseMapper.deleteBatchIds(ids) > 0;
        
        // 删除成功后，清除相关缓存
        if (result) {
            clearCategoryCache();
            // 清除特定分类的缓存
            for (Integer id : ids) {
                redisService.deleteCache(CATEGORY_CACHE_PREFIX + id);
            }
        }
        
        return result;
    }
    
    /**
     * 更新分类状态
     * @param id 分类ID
     * @param status 状态
     * @return 是否成功
     */
    @Override
    public boolean updateCategoryStatus(Integer id, Integer status) {
        UpdateWrapper<Category> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("status", status);
        updateWrapper.set("update_time", new Date());
        
        boolean result = baseMapper.update(null, updateWrapper) > 0;
        
        // 更新成功后，清除相关缓存
        if (result) {
            clearCategoryCache();
            // 清除特定分类的缓存
            redisService.deleteCache(CATEGORY_CACHE_PREFIX + id);
        }
        
        return result;
    }
    
    /**
     * 检查分类名称是否已存在
     * @param name 分类名称
     * @param excludeId 排除的分类ID（用于更新时检查）
     * @return 是否存在
     */
    @Override
    public boolean checkCategoryNameExists(String name, Integer excludeId) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name.trim());
        
        // 如果是更新操作，排除当前分类
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        
        return baseMapper.selectCount(queryWrapper) > 0;
    }
    
    /**
     * 检查分类下是否有子分类
     * @param id 分类ID
     * @return 是否有子分类
     */
    @Override
    public boolean hasChildCategories(Integer id) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", id);
        
        return baseMapper.selectCount(queryWrapper) > 0;
    }
    
    /**
     * 检查分类下是否有资料
     * @param id 分类ID
     * @return 是否有资料
     */
    @Override
    public boolean hasMaterials(Integer id) {
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id", id);
        
        return materialMapper.selectCount(queryWrapper) > 0;
    }
    
    /**
     * 清除分类相关的所有缓存
     */
    private void clearCategoryCache() {
        // 清除分类树缓存
        redisService.deleteCache(CATEGORY_TREE_CACHE_PREFIX + "enabled");
        redisService.deleteCache(CATEGORY_TREE_CACHE_PREFIX + "0");
        redisService.deleteCache(CATEGORY_TREE_CACHE_PREFIX + "1");
    }
    
    /**
     * 获取热门分类列表（根据资料数量排序）
     * @param limit 限制数量
     * @return 热门分类列表
     */
    @Override
    public List<Category> getHotCategories(Integer limit) {
        // 构建查询条件
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0); // 只查询启用状态
        queryWrapper.orderByDesc("material_count"); // 按资料数量降序
        
        // 限制数量
        Page<Category> page = new Page<>(1, limit != null ? limit : 10);
        
        return baseMapper.selectPage(page, queryWrapper).getRecords();
    }
    
    /**
     * 获取分类及其资料数量
     * @return 包含资料数量的分类列表
     */
    @Override
    public List<Category> getCategoriesWithCount() {
        // 构建查询条件
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0); // 只查询启用状态
        queryWrapper.orderByAsc("sort_order");
        queryWrapper.orderByDesc("create_time");
        
        List<Category> categories = baseMapper.selectList(queryWrapper);
        
        // 为每个分类设置资料数量
        for (Category category : categories) {
            QueryWrapper<Material> materialQueryWrapper = new QueryWrapper<>();
            materialQueryWrapper.eq("category_id", category.getId());
            materialQueryWrapper.eq("is_deleted", 0);
            materialQueryWrapper.eq("review_status", 1); // 只计算已审核通过的资料
            int count = materialMapper.selectCount(materialQueryWrapper);
            category.setMaterialCount(count);
        }
        
        return categories;
    }
    
    /**
     * 获取分类列表
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 分类列表
     */
    @Override
    public List<Category> getCategoryList(Integer status) {
        // 构建查询条件
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        
        // 根据状态查询
        if (status != null) {
            queryWrapper.eq("status", status);
        } else {
            queryWrapper.eq("status", 0); // 默认只查询启用状态
        }
        
        // 按排序序号升序，创建时间降序排序
        queryWrapper.orderByAsc("sort_order");
        queryWrapper.orderByDesc("create_time");
        
        return baseMapper.selectList(queryWrapper);
    }
}




