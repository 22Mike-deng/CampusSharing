package com.my.campussharing.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Favorite;
import com.my.campussharing.domain.Material;
import com.my.campussharing.service.FavoriteService;
import com.my.campussharing.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 小程序收藏管理控制器
 *
 * @author 26440
 * @since 2025-12-10
 */
@RestController("apiFavoriteController")
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private MaterialService materialService;

    /**
     * 更新收藏状态
     * 小程序端调用
     * @param request JSON格式的请求参数，包含userId、materialId和status
     * @return 操作结果
     * 返回码：200 成功，500 失败
     * 返回示例：{
     *     "code": 200,
     *     "msg": "成功",
     *     "data": true
     * }
     */
    @PostMapping("/status")
    public AjaxResult updateFavoriteStatus(@RequestBody Map<String, Object> request) {
        try {
            // 从Map中获取参数
            Integer userId = (Integer) request.get("userId");
            Integer materialId = (Integer) request.get("materialId");
            Integer status = (Integer) request.get("status");
            
            // 调用服务层方法
            boolean result = favoriteService.updateFavoriteStatus(userId, materialId, status);
            return AjaxResult.success("更新收藏状态成功", result);
        } catch (Exception e) {
            return AjaxResult.error("更新收藏状态失败：" + e.getMessage());
        }
    }

    /**
     * 根据用户ID和资料ID查询收藏状态
     * 小程序端调用
     * @param userId 用户ID
     * @param materialId 资料ID
     * @return 收藏状态
     * 返回码：200 成功，500 失败
     * 返回示例：{
     *     "code": 200,
     *     "msg": "成功",
     *     "data": 0
     * }
     */
    @GetMapping("/status/{userId}/{materialId}")
    public AjaxResult getFavoriteStatusByMaterialId(@PathVariable Integer userId, @PathVariable Integer materialId) {
        try {
            // 使用queryWrapper查询收藏状态
            QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId)
                        .eq("material_id", materialId);
            Favorite favorite = favoriteService.getOne(queryWrapper);
//            System.out.println("查询到的收藏记录：" + favorite);
            Integer status = favorite != null ? favorite.getFavoriteStatus() : 1;

            return AjaxResult.success("查询收藏状态成功", status);
        } catch (Exception e) {
            return AjaxResult.error("查询收藏状态失败：" + e.getMessage());
        }
    }

    /**
     * 根据用户ID查询收藏的资料列表
     * 小程序端调用
     * @param userId 用户ID
     * @return 收藏的资料列表
     * 返回码：200 成功，500 失败
     * 返回示例：{
     *     "code": 200,
     *     "msg": "成功",
     *     "data": [
     *         {
     *             "id": 1,
     *             "title": "收藏的资料1",
     *             "cover": "https://example.com/cover1.jpg",
     *             "description": "这是收藏的资料1的描述",
     *             "fileUrl": "https://example.com/file1.pdf",
     *             "fileType": "pdf",
     *             "categoryId": 1,
     *             "categoryName": "课程资料",
     *             "uploaderId": 1,
     *             "uploaderName": "用户A",
     *             "reviewStatus": 1,
     *             "status": 0,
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
     */
    @GetMapping("/user/{userId}")
    public AjaxResult getFavoriteMaterialsByUserId(@PathVariable Integer userId) {
        try {
            List<Material> materials = favoriteService.getFavoriteMaterialsByUserId(userId);
            return AjaxResult.success("查询收藏资料列表成功", materials);
        } catch (Exception e) {
            return AjaxResult.error("查询收藏资料列表失败：" + e.getMessage());
        }
    }
}