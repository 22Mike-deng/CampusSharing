package com.my.campussharing.controller.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Download;
import com.my.campussharing.service.DownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 小程序下载管理控制器
 * 
 * @author 20225080902007
 * @since 2025-12-15
 */
@RestController("apiDownloadController")
@RequestMapping("/api/download")
public class DownloadController {

    @Autowired
    private DownloadService downloadService;

    /**
     * 用户下载资料
     * @param request 请求对象
     * @param params 请求参数，包含userId和materialId
     * @return 下载结果
     */
    @PostMapping
    public AjaxResult downloadMaterial(HttpServletRequest request, @RequestBody Map<String, Integer> params) {
        // 获取请求参数
        Integer userId = params.get("userId");
        Integer materialId = params.get("materialId");

        // 参数校验
        if (userId == null || materialId == null) {
            return AjaxResult.error("参数不能为空");
        }

        // 获取用户IP地址
        String ipAddress = request.getRemoteAddr();
        // 获取设备信息
        String deviceInfo = request.getHeader("User-Agent");

        // 调用service层进行下载处理
        boolean result = downloadService.downloadMaterial(userId, materialId, ipAddress, deviceInfo);

        if (result) {
            return AjaxResult.success("下载成功");
        } else {
            // 检查是否超过下载限制
            return AjaxResult.error("下载失败，每小时最多下载同一资料3次");
        }
    }

    /**
     * 查询用户下载记录
     * @param userId 用户ID
     * @param page 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 下载记录分页列表
     */
    @GetMapping("/records")
    public AjaxResult getDownloadRecordsByUserId(@RequestParam Integer userId,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        // 参数校验
        if (userId == null) {
            return AjaxResult.error("用户ID不能为空");
        }

        // 调用service层查询下载记录
        IPage<Download> downloadRecords = downloadService.getDownloadRecordsByUserId(userId, page, pageSize);

        return AjaxResult.success(downloadRecords);
    }
}