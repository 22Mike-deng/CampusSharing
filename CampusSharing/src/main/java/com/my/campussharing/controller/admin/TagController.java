package com.my.campussharing.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.my.campussharing.domain.Tag;
import com.my.campussharing.dto.TagDTO;
import com.my.campussharing.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 26440
 * @description 管理员标签管理控制器
 * @createDate 2025-11-14 15:19:35
 * @updateDate 2025-11-14 实现标签管理相关接口
 */
@RestController
@RequestMapping("/admin/tag")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 分页查询标签列表
     * @param pageNum 当前页码
     * @param pageSize 每页记录数
     * @param name 标签名称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping("/page")
    public Map<String, Object> getTagPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        
        // 执行分页查询，使用返回TagDTO的方法
        IPage<TagDTO> pageResult = tagService.getTagDTOPage(pageNum, pageSize, name, status);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "查询成功");
        result.put("data", pageResult);
        
        return result;
    }

    /**
     * 获取所有启用的标签列表
     * @param status 状态（可选，0-启用，1-禁用）
     * @return 标签列表
     */
    @GetMapping("/list")
    public Map<String, Object> getTagList(@RequestParam(required = false) Integer status) {
        // 查询标签列表，使用返回TagDTO的方法
        List<TagDTO> tagList = tagService.getTagDTOList(status);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "查询成功");
        result.put("data", tagList);
        
        return result;
    }

    /**
     * 根据ID查询标签详情
     * @param id 标签ID
     * @return 标签详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getTagById(@PathVariable Integer id) {
        // 查询标签详情，使用返回TagDTO的方法
        TagDTO tag = tagService.getTagDTOById(id);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        if (tag != null) {
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("data", tag);
        } else {
            result.put("code", 404);
            result.put("message", "标签不存在");
        }
        
        return result;
    }

    /**
     * 添加标签
     * @param tag 标签信息
     * @return 添加结果
     */
    @PostMapping
    public Map<String, Object> addTag(@RequestBody Tag tag) {
        // 检查标签名称是否已存在
        if (tagService.checkTagNameExists(tag.getName(), null)) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "标签名称已存在");
            return result;
        }
        
        // 添加标签
        boolean success = tagService.addTag(tag);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "添加成功");
        } else {
            result.put("code", 500);
            result.put("message", "添加失败");
        }
        
        return result;
    }

    /**
     * 更新标签信息
     * @param tag 标签信息
     * @return 更新结果
     */
    @PutMapping
    public Map<String, Object> updateTag(@RequestBody Tag tag) {
        // 检查标签是否存在
        Tag existingTag = tagService.getTagById(tag.getId());
        if (existingTag == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "标签不存在");
            return result;
        }
        
        // 检查标签名称是否已存在（排除当前标签）
        if (tagService.checkTagNameExists(tag.getName(), tag.getId())) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "标签名称已存在");
            return result;
        }
        
        // 更新标签
        boolean success = tagService.updateTag(tag);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "更新成功");
        } else {
            result.put("code", 500);
            result.put("message", "更新失败");
        }
        
        return result;
    }

    /**
     * 删除标签
     * @param id 标签ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteTag(@PathVariable Integer id) {
        // 检查标签是否存在
        Tag existingTag = tagService.getTagById(id);
        if (existingTag == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "标签不存在");
            return result;
        }
        
        // 删除标签
        boolean success = tagService.deleteTag(id);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "删除成功");
        } else {
            result.put("code", 500);
            result.put("message", "删除失败");
        }
        
        return result;
    }

    /**
     * 批量删除标签
     * @param ids 标签ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public Map<String, Object> batchDeleteTags(@RequestBody List<Integer> ids) {
        // 检查标签列表是否为空
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "请选择要删除的标签");
            return result;
        }
        
        // 批量删除标签
        boolean success = tagService.batchDeleteTags(ids);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "批量删除成功");
        } else {
            result.put("code", 500);
            result.put("message", "批量删除失败");
        }
        
        return result;
    }

    /**
     * 更新标签状态
     * @param id 标签ID
     * @param status 状态
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updateTagStatus(@PathVariable Integer id, @RequestParam Integer status) {
        // 检查标签是否存在
        Tag existingTag = tagService.getTagById(id);
        if (existingTag == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "标签不存在");
            return result;
        }
        
        // 更新标签状态
        boolean success = tagService.updateTagStatus(id, status);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "状态更新成功");
        } else {
            result.put("code", 500);
            result.put("message", "状态更新失败");
        }
        
        return result;
    }
}
