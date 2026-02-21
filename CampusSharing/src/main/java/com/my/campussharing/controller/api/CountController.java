package com.my.campussharing.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Download;
import com.my.campussharing.domain.Favorite;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.MaterialTag;
import com.my.campussharing.service.impl.DownloadServiceImpl;
import com.my.campussharing.service.impl.FavoriteServiceImpl;
import com.my.campussharing.service.impl.MaterialServiceImpl;
import com.my.campussharing.service.impl.MaterialTagServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 统计相关控制器
 *
 * @author 20225080902007
 * @since 2025-12-15
 */
@RestController("apiCountController")
@RequestMapping("/api/count")
public class CountController {

    @Autowired
    private MaterialServiceImpl materialService;

    @Autowired
    private FavoriteServiceImpl favoriteService;

    @Autowired
    private DownloadServiceImpl downloadService;

    /**获取用户的资料总数
     * @param userId 用户ID
     * @return 用户的资料总数
     * 前端请求示例：
     * GET /api/count/material?userId=1
     * 测试方法：
     * 1. 发送GET请求到 /api/count/material?userId=1
     * 2. 检查响应状态码是否为200
     * 3. 检查响应体中的count字段是否为用户的资料总数
     */
    @RequestMapping("/material")
    public AjaxResult getMaterialCount(@RequestParam("userId") Integer userId) {
        int count = 0;
        try {
            //构建查询条件
            QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("uploader_id", userId);
            queryWrapper.eq("is_deleted", 0);
            //根据查询条件统计用户的资料总数
            count = materialService.count(queryWrapper);
            //返回用户的资料总数
        } catch (Exception e) {
            return AjaxResult.error("获取用户的资料总数失败");
        }
        return AjaxResult.success("获取用户的资料总数成功", count);
    }


    /**获取用户的收藏总数
     * @param userId 用户ID
     * @return 用户的收藏总数
     * 前端请求示例：
     * GET /api/count/favorite?userId=1
     * 测试方法：
     * 1. 发送GET请求到 /api/count/favorite?userId=1
     * 2. 检查响应状态码是否为200
     * 3. 检查响应体中的count字段是否为用户的收藏总数
     */
    @RequestMapping("/favorite")
    public AjaxResult getFavoriteCount(@RequestParam("userId") Integer userId) {
        int count = 0;
        try {
            //构建查询条件
            QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("favorite_status", 0);
            //检查用户收藏的资料的record_status为0，is_published为1,status为0，is_deleted为0
            for (Material material : materialService.list()) {
                if (material.getReviewStatus() != 1 || material.getIsPublic() != 1 ||
                        material.getStatus() != 0 || material.getIsDeleted() != 0) {
                    queryWrapper.ne("material_id", material.getId());
                }
            }

            //根据查询条件统计用户的收藏总数
            count = favoriteService.count(queryWrapper);
            //返回用户的收藏总数
        } catch (Exception e) {
            return AjaxResult.error("获取用户的收藏总数失败");
        }
        return AjaxResult.success("获取用户的收藏总数成功", count);
    }


    /**获取用户的下载总数
     * @param userId 用户ID
     * @return 用户的下载总数
     * 前端请求示例：
     * GET /api/count/download?userId=1
     * 测试方法：
     * 1. 发送GET请求到 /api/count/download?userId=1
     * 2. 检查响应状态码是否为200
     * 3. 检查响应体中的count字段是否为用户的下载总数
     */
    @RequestMapping("/download")
    public AjaxResult getDownloadCount(@RequestParam("userId") Integer userId) {
        int count = 0;
        try {
            //构建查询条件
            QueryWrapper<Download> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            //根据查询条件统计用户的下载总数
            count = downloadService.count(queryWrapper);
            //返回用户的下载总数
        } catch (Exception e) {
            return AjaxResult.error("获取用户的下载总数失败");
        }
        return AjaxResult.success("获取用户的下载总数成功", count);
    }

    

}
