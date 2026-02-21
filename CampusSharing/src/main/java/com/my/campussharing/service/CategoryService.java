package com.my.campussharing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.my.campussharing.domain.Category;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
* @author 20225080902007
* @description 针对表【category(分类表)】的数据库操作Service
* @createDate 2025-11-11 20:23:34
* @updateDate 2025-11-12 添加分类管理相关方法
*/
public interface CategoryService extends IService<Category> {
    
    /**
     * 分页查询分类列表
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 分类名称（模糊查询）
     * @param parentId 父分类ID
     * @param status 状态
     * @return 分页结果
     */
    IPage<Category> getCategoryPage(Integer pageNum, Integer pageSize, String name, Integer parentId, Integer status);
    
    /**
     * 获取所有启用的分类列表（树形结构）
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 分类列表
     */
    List<Category> getCategoryTree(Integer status);
    
    /**
     * 根据ID查询分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    Category getCategoryById(Integer id);
    
    /**
     * 添加分类
     * @param category 分类信息
     * @return 是否成功
     */
    boolean addCategory(Category category);
    
    /**
     * 更新分类信息
     * @param category 分类信息
     * @return 是否成功
     */
    boolean updateCategory(Category category);
    
    /**
     * 删除分类
     * @param id 分类ID
     * @return 是否成功
     */
    boolean deleteCategory(Integer id);
    
    /**
     * 批量删除分类
     * @param ids 分类ID列表
     * @return 是否成功
     */
    boolean batchDeleteCategories(List<Integer> ids);
    
    /**
     * 更新分类状态
     * @param id 分类ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateCategoryStatus(Integer id, Integer status);
    
    /**
     * 检查分类名称是否已存在
     * @param name 分类名称
     * @param excludeId 排除的分类ID（用于更新时检查）
     * @return 是否存在
     */
    boolean checkCategoryNameExists(String name, Integer excludeId);
    
    /**
     * 检查分类下是否有子分类
     * @param id 分类ID
     * @return 是否有子分类
     */
    boolean hasChildCategories(Integer id);
    
    /**
     * 检查分类下是否有资料
     * @param id 分类ID
     * @return 是否有资料
     */
    boolean hasMaterials(Integer id);
    
    /**
     * 获取热门分类列表（根据资料数量排序）
     * @param limit 限制数量
     * @return 热门分类列表
     */
    List<Category> getHotCategories(Integer limit);
    
    /**
     * 获取分类及其资料数量
     * @return 包含资料数量的分类列表
     */
    List<Category> getCategoriesWithCount();
    
    /**
     * 获取分类列表
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 分类列表
     */
    List<Category> getCategoryList(Integer status);
}
