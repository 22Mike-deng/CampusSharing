package com.my.campussharing.controller.api;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Category;
import com.my.campussharing.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序分类管理控制器
 * 
 * @author 20225080902007
 * @since 2025-11-21
 */
@RestController("apiCategoryController")
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类列表
     * @return 分类列表
     */
    @GetMapping("/list")
    public AjaxResult list() {
        try {
            // 获取所有未删除的分类
            List<Category> categories = categoryService.getCategoryList(null);
            return AjaxResult.success("查询成功", categories);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    @GetMapping("/{id}")
    public AjaxResult getById(@PathVariable Integer id) {
        try {
            Category category = categoryService.getCategoryById(id);
            if (category == null || category.getStatus() == 1) {
                return AjaxResult.error("分类不存在");
            }
            
            return AjaxResult.success("查询成功", category);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门分类列表（根据资料数量排序）
     * @param limit 限制数量，默认为10
     * @return 热门分类列表
     */
    @GetMapping("/hot")
    public AjaxResult getHotCategories(@RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        try {
            // 获取热门分类（根据资料数量排序）
            List<Category> categories = categoryService.getHotCategories(limit);
            return AjaxResult.success("查询成功", categories);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取分类及其资料数量
     * @return 包含资料数量的分类列表
     */
    @GetMapping("/with-count")
    public AjaxResult getCategoriesWithCount() {
        try {
            // 获取分类及其资料数量
            List<Category> categories = categoryService.getCategoriesWithCount();
            return AjaxResult.success("查询成功", categories);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }
}