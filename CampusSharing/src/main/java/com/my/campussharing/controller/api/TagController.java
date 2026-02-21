package com.my.campussharing.controller.api;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Tag;
import com.my.campussharing.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序标签管理控制器
 * 
 * @author 20225080902007
 * @since 2025-11-21
 */
@RestController("apiTagController")
@RequestMapping("/api/tag")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 获取所有标签列表
     * @return 标签列表
     */
    @GetMapping("/list")
    public AjaxResult list() {
        try {
            // 获取所有未删除的标签
            List<Tag> tags = tagService.getTagList(null);
            return AjaxResult.success("查询成功", tags);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取标签详情
     * @param id 标签ID
     * @return 标签详情
     */
    @GetMapping("/{id}")
    public AjaxResult getById(@PathVariable Integer id) {
        try {
            Tag tag = tagService.getTagById(id);
            if (tag == null || tag.getStatus() == 1) {
                return AjaxResult.error("标签不存在");
            }
            
            return AjaxResult.success("查询成功", tag);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门标签列表（根据使用次数排序）
     * @param limit 限制数量，默认为10
     * @return 热门标签列表
     */
    @GetMapping("/hot")
    public AjaxResult getHotTags(@RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        try {
            // 获取热门标签（根据使用次数排序）
            List<Tag> tags = tagService.getHotTags(limit);
            return AjaxResult.success("查询成功", tags);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据分类ID获取标签列表
     * @param categoryId 分类ID
     * @return 标签列表
     */
    @GetMapping("/by-category/{categoryId}")
    public AjaxResult getTagsByCategoryId(@PathVariable Integer categoryId) {
        try {
            // 根据分类ID获取标签列表
            List<Tag> tags = tagService.getTagsByCategoryId(categoryId);
            return AjaxResult.success("查询成功", tags);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据用户ID获取标签列表
     * @param userId 用户ID
     * @return 标签列表
     */
    @GetMapping("/user/{userId}")
    public AjaxResult getTagsByUserId(@PathVariable Integer userId) {
        try {
            // 根据用户ID获取标签列表
            List<Tag> tags = tagService.getTagsByUserId(userId);
            return AjaxResult.success("查询成功", tags);
        } catch (Exception e) {
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 新增标签
     * @param tag 标签对象
     * @return 新增结果
     */
    @PostMapping("/add")
    public AjaxResult addTag(@RequestBody Tag tag) {
        try {
            // 校验标签名称是否为空
            if (tag.getName() == null || tag.getName().trim().isEmpty()) {
                return AjaxResult.error("标签名称不能为空");
            }

            // 校验创建人ID是否为空
            if (tag.getCreateUserId() == null) {
                return AjaxResult.error("创建人ID不能为空");
            }

            // 新增标签
            boolean success = tagService.addTag(tag);
            if (success) {
                return AjaxResult.success("新增成功");
            } else {
                return AjaxResult.error("新增失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("新增失败：" + e.getMessage());
        }
    }
}