package com.my.campussharing.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.my.campussharing.domain.Category;
import com.my.campussharing.dto.CategoryAddUpdateDTO;
import com.my.campussharing.dto.CategoryQueryDTO;
import com.my.campussharing.dto.CategoryResponseDTO;
import com.my.campussharing.service.CategoryService;
import com.my.campussharing.common.AjaxResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 20225080902007
 * @description 分类管理控制器
 * @createDate 2025-11-12
 */
@RestController
@RequestMapping("/admin/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 分页查询分类列表
     */
    @GetMapping("/page")
    public AjaxResult getCategoryPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String name,
                                      @RequestParam(required = false) Integer parentId,
                                      @RequestParam(required = false) Integer status) {
        try {
            IPage<Category> page = categoryService.getCategoryPage(pageNum, pageSize, name, parentId, status);
            
            // 转换为响应DTO
            List<CategoryResponseDTO> dtoList = new ArrayList<>();
            for (Category category : page.getRecords()) {
                CategoryResponseDTO dto = new CategoryResponseDTO();
                
                // 手动设置属性，避免BeanUtils.copyProperties的字段名不匹配问题
                dto.setId(category.getId().longValue());
                dto.setName(category.getName());
                dto.setParentId(category.getParentId());
                dto.setSortOrder(category.getSortOrder());
                dto.setCreateTime(category.getCreateTime());
                dto.setUpdateTime(category.getUpdateTime());
                dto.setStatus(category.getStatus());
                
                // 设置状态名称
                dto.setStatusName(category.getStatus() == 0 ? "启用" : "禁用");
                
                // 设置父分类名称
                if (category.getParentId() != null && category.getParentId() > 0) {
                    Category parentCategory = categoryService.getById(category.getParentId());
                    if (parentCategory != null) {
                        dto.setParentName(parentCategory.getName());
                    } else {
                        dto.setParentName("未知分类");
                    }
                } else {
                    dto.setParentName("顶级分类");
                }
                
                // TODO: 设置资料数量，需要查询Material表
                dto.setMaterialCount(0L);
                
                dtoList.add(dto);
            }
            
            // 构建分页结果数据
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("records", dtoList);
            pageData.put("total", page.getTotal());
            pageData.put("size", page.getSize());
            pageData.put("current", page.getCurrent());
            pageData.put("pages", page.getPages());
            
            return AjaxResult.success(pageData);
        } catch (Exception e) {
            return AjaxResult.error("查询分类列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取分类树形结构
     */
    @GetMapping("/tree")
    public AjaxResult getCategoryTree(@RequestParam(required = false) Integer status) {
        try {
            List<Category> categoryList = categoryService.getCategoryTree(status);
            
            // 转换为响应DTO
            List<CategoryResponseDTO> dtoList = new ArrayList<>();
            for (Category category : categoryList) {
                CategoryResponseDTO dto = new CategoryResponseDTO();
                
                // 手动设置属性，避免BeanUtils.copyProperties的字段名不匹配问题
                dto.setId(category.getId().longValue());
                dto.setName(category.getName());
                dto.setParentId(category.getParentId());
                dto.setSortOrder(category.getSortOrder());
                dto.setCreateTime(category.getCreateTime());
                dto.setUpdateTime(category.getUpdateTime());
                dto.setStatus(category.getStatus());
                
                // 设置状态名称
                dto.setStatusName(category.getStatus() == 0 ? "启用" : "禁用");
                
                // 递归转换子分类
                if (category.getChildren() != null && !category.getChildren().isEmpty()) {
                    List<CategoryResponseDTO> childrenDtoList = new ArrayList<>();
                    for (Category child : category.getChildren()) {
                        CategoryResponseDTO childDto = new CategoryResponseDTO();
                        
                        // 手动设置子分类属性，避免BeanUtils.copyProperties的字段名不匹配问题
                        childDto.setId(child.getId().longValue());
                        childDto.setName(child.getName());
                        childDto.setParentId(child.getParentId());
                        childDto.setSortOrder(child.getSortOrder());
                        childDto.setCreateTime(child.getCreateTime());
                        childDto.setUpdateTime(child.getUpdateTime());
                        childDto.setStatus(child.getStatus());
                        
                        childDto.setStatusName(child.getStatus() == 0 ? "启用" : "禁用");
                        
                        // 递归处理子分类的子分类
                        if (child.getChildren() != null && !child.getChildren().isEmpty()) {
                            // 这里可以递归处理更深层的子分类，为了简化暂时只处理两层
                            List<CategoryResponseDTO> grandChildrenDtoList = new ArrayList<>();
                            for (Category grandChild : child.getChildren()) {
                                CategoryResponseDTO grandChildDto = new CategoryResponseDTO();
                                
                                // 手动设置孙子分类属性，避免BeanUtils.copyProperties的字段名不匹配问题
                                grandChildDto.setId(grandChild.getId().longValue());
                                grandChildDto.setName(grandChild.getName());
                                grandChildDto.setParentId(grandChild.getParentId());
                                grandChildDto.setSortOrder(grandChild.getSortOrder());
                                grandChildDto.setCreateTime(grandChild.getCreateTime());
                                grandChildDto.setUpdateTime(grandChild.getUpdateTime());
                                grandChildDto.setStatus(grandChild.getStatus());
                                
                                grandChildDto.setStatusName(grandChild.getStatus() == 0 ? "启用" : "禁用");
                                grandChildrenDtoList.add(grandChildDto);
                            }
                            childDto.setChildren(grandChildrenDtoList);
                        }
                        
                        childrenDtoList.add(childDto);
                    }
                    dto.setChildren(childrenDtoList);
                }
                
                dtoList.add(dto);
            }
            
            return AjaxResult.success(dtoList);
        } catch (Exception e) {
            return AjaxResult.error("获取分类树形结构失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询分类详情
     */
    @GetMapping("/{id}")
    public AjaxResult getCategoryById(@PathVariable Integer id) {
        try {
            Category category = categoryService.getCategoryById(id);
            if (category == null) {
                return AjaxResult.error("分类不存在");
            }
            
            // 转换为响应DTO
            CategoryResponseDTO dto = new CategoryResponseDTO();
            
            // 手动设置属性，避免BeanUtils.copyProperties的字段名不匹配问题
            dto.setId(category.getId().longValue());
            dto.setName(category.getName());
            dto.setParentId(category.getParentId());
            dto.setSortOrder(category.getSortOrder());
            dto.setCreateTime(category.getCreateTime());
            dto.setUpdateTime(category.getUpdateTime());
            dto.setStatus(category.getStatus());
            
            // 设置状态名称
            dto.setStatusName(category.getStatus() == 0 ? "启用" : "禁用");
            
            // 设置父分类名称
            if (category.getParentId() != null && category.getParentId() > 0) {
                Category parentCategory = categoryService.getById(category.getParentId());
                if (parentCategory != null) {
                    dto.setParentName(parentCategory.getName());
                } else {
                    dto.setParentName("未知分类");
                }
            } else {
                dto.setParentName("顶级分类");
            }
            
            // TODO: 设置资料数量，需要查询Material表
            dto.setMaterialCount(0L);
            
            return AjaxResult.success(dto);
        } catch (Exception e) {
            return AjaxResult.error("查询分类详情失败：" + e.getMessage());
        }
    }

    /**
     * 添加分类
     */
    @PostMapping
    public AjaxResult addCategory(@RequestBody CategoryAddUpdateDTO categoryDTO) {
        try {
            // 检查分类名称是否已存在
            if (categoryService.checkCategoryNameExists(categoryDTO.getName(), null)) {
                return AjaxResult.error("分类名称已存在");
            }
            
            // 转换DTO为实体类
            Category category = new Category();
            
            // 处理ID类型转换（如果DTO中有ID）
            if (categoryDTO.getId() != null) {
                category.setId(categoryDTO.getId().intValue());
            }
            
            // 处理父分类ID
            if (categoryDTO.getParentId() != null && categoryDTO.getParentId() > 0) {
                category.setParentId(categoryDTO.getParentId());
            } else {
                category.setParentId(0); // 顶级分类
            }
            
            // 处理排序
            if (categoryDTO.getSortOrder() != null) {
                category.setSortOrder(categoryDTO.getSortOrder());
            } else {
                category.setSortOrder(0); // 默认排序
            }
            
            // 处理状态
            if (categoryDTO.getStatus() != null) {
                category.setStatus(categoryDTO.getStatus());
            } else {
                category.setStatus(0); // 默认启用
            }
            
            // 复制名称（只复制能匹配的属性）
            category.setName(categoryDTO.getName());
            
            boolean result = categoryService.save(category);
            if (result) {
                return AjaxResult.success("添加分类成功");
            } else {
                return AjaxResult.error("添加分类失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("添加分类失败：" + e.getMessage());
        }
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public AjaxResult updateCategory(@PathVariable Integer id, @RequestBody CategoryAddUpdateDTO categoryDTO) {
        try {
            // 检查分类是否存在
            Category existingCategory = categoryService.getById(id);
            if (existingCategory == null) {
                return AjaxResult.error("分类不存在");
            }
            
            // 检查分类名称是否已存在（排除当前分类）
            if (categoryService.checkCategoryNameExists(categoryDTO.getName(), id)) {
                return AjaxResult.error("分类名称已存在");
            }
            
            // 转换DTO为实体类
            Category category = new Category();
            category.setId(id);
            
            // 处理父分类ID
            if (categoryDTO.getParentId() != null && categoryDTO.getParentId() > 0) {
                category.setParentId(categoryDTO.getParentId());
            } else {
                category.setParentId(0); // 顶级分类
            }
            
            // 处理排序
            if (categoryDTO.getSortOrder() != null) {
                category.setSortOrder(categoryDTO.getSortOrder());
            } else {
                category.setSortOrder(0); // 默认排序
            }
            
            // 处理状态
            if (categoryDTO.getStatus() != null) {
                category.setStatus(categoryDTO.getStatus());
            } else {
                category.setStatus(0); // 默认启用
            }
            
            // 复制名称（只复制能匹配的属性）
            category.setName(categoryDTO.getName());
            
            boolean result = categoryService.updateById(category);
            if (result) {
                return AjaxResult.success("更新分类成功");
            } else {
                return AjaxResult.error("更新分类失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新分类失败：" + e.getMessage());
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public AjaxResult deleteCategory(@PathVariable Integer id) {
        try {
            // 检查分类是否存在
            Category category = categoryService.getById(id);
            if (category == null) {
                return AjaxResult.error("分类不存在");
            }
            
            // 检查是否有子分类
            if (categoryService.hasChildCategories(id)) {
                return AjaxResult.error("该分类下有子分类，无法删除");
            }
            
            // 检查是否关联了资料
            if (categoryService.hasMaterials(id)) {
                return AjaxResult.error("该分类下有关联的资料，无法删除");
            }
            
            boolean result = categoryService.removeById(id);
            if (result) {
                return AjaxResult.success("删除分类成功");
            } else {
                return AjaxResult.error("删除分类失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("删除分类失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除分类
     */
    @DeleteMapping("/batch")
    public AjaxResult batchDeleteCategories(@RequestBody List<Integer> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return AjaxResult.error("请选择要删除的分类");
            }
            
            // 检查每个分类是否可以删除
            for (Integer id : ids) {
                // 检查分类是否存在
                Category category = categoryService.getById(id);
                if (category == null) {
                    return AjaxResult.error("分类ID " + id + " 不存在");
                }
                
                // 检查是否有子分类
                if (categoryService.hasChildCategories(id)) {
                    return AjaxResult.error("分类 " + category.getName() + " 下有子分类，无法删除");
                }
                
                // 检查是否关联了资料
                if (categoryService.hasMaterials(id)) {
                    return AjaxResult.error("分类 " + category.getName() + " 下有关联的资料，无法删除");
                }
            }
            
            boolean result = categoryService.removeByIds(ids);
            if (result) {
                return AjaxResult.success("批量删除分类成功");
            } else {
                return AjaxResult.error("批量删除分类失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("批量删除分类失败：" + e.getMessage());
        }
    }

    /**
     * 更新分类状态
     */
    @PutMapping("/status/{id}/{status}")
    public AjaxResult updateCategoryStatus(@PathVariable Integer id, @PathVariable Integer status) {
        try {
            // 参数校验
            if (status == null || (status != 0 && status != 1)) {
                return AjaxResult.error("状态值不正确");
            }
            
            // 检查分类是否存在
            Category category = categoryService.getById(id);
            if (category == null) {
                return AjaxResult.error("分类不存在");
            }
            
            // 更新状态
            category.setStatus(status);
            boolean result = categoryService.updateById(category);
            if (result) {
                String statusText = status == 0 ? "启用" : "禁用";
                return AjaxResult.success("分类" + statusText + "成功");
            } else {
                return AjaxResult.error("更新分类状态失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新分类状态失败：" + e.getMessage());
        }
    }

    /**
     * 检查分类名称是否已存在
     */
    @GetMapping("/checkName")
    public AjaxResult checkCategoryNameExists(@RequestParam String name, @RequestParam(required = false) Integer excludeId) {
        try {
            boolean exists = categoryService.checkCategoryNameExists(name, excludeId);
            return AjaxResult.success(exists);
        } catch (Exception e) {
            return AjaxResult.error("检查分类名称失败：" + e.getMessage());
        }
    }
}