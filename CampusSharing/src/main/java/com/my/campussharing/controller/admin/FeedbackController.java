package com.my.campussharing.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.my.campussharing.annotation.RequireRole;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Feedback;
import com.my.campussharing.domain.Notification;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.FeedbackService;
import com.my.campussharing.service.NotificationService;
import com.my.campussharing.service.RedisService;
import com.my.campussharing.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员反馈管理控制器
 * @author 20225080902007
 * @description 用于处理管理员端的反馈管理相关请求
 * @createDate 2025-12-16
 */
@RestController
@RequestMapping("/admin/feedback")
@RequireRole(value = {1}, name = "管理员", desc = "反馈管理接口需要管理员权限")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisService redisService;

    // 缓存键前缀
    private static final String FEEDBACK_LIST_CACHE_PREFIX = "feedback:list:page:";
    private static final String FEEDBACK_DETAIL_CACHE_PREFIX = "feedback:detail:";
    private static final long CACHE_EXPIRE_TIME = 1800; // 30分钟，单位：秒

    /**
     * 分页查询反馈列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 反馈列表，包含反馈账号字段
     */
    @GetMapping("/page")
    public AjaxResult getFeedbackPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 构建缓存键
            String cacheKey = FEEDBACK_LIST_CACHE_PREFIX + pageNum + ":" + pageSize;
            
            // 先从缓存中获取
            Object cachedData = redisService.getCache(cacheKey);
            if (cachedData != null) {
                return AjaxResult.success(cachedData);
            }
            
            // 构建分页对象
            Page<Feedback> page = new Page<>(pageNum, pageSize);
            
            // 构建查询条件：按状态排序（未处理在前），按创建时间倒序（最新在前）
            LambdaQueryWrapper<Feedback> queryWrapper = new LambdaQueryWrapper<Feedback>()
                    .orderByAsc(Feedback::getStatus)
                    .orderByDesc(Feedback::getCreateTime);
            
            // 查询分页数据
            IPage<Feedback> feedbackPage = feedbackService.page(page, queryWrapper);
            
            // 将Feedback对象转换为包含反馈账号字段的Map
            List<Map<String, Object>> mappedRecords = feedbackPage.getRecords().stream().map(feedback -> {
                // 创建返回结果Map，包含反馈账号信息
                Map<String, Object> resultMap = new HashMap<>();
                
                // 添加反馈基本信息
                resultMap.put("id", feedback.getId());
                resultMap.put("reporterId", feedback.getReporterId());
                resultMap.put("content", feedback.getContent());
                resultMap.put("contactInfo", feedback.getContactInfo());
                resultMap.put("status", feedback.getStatus());
                resultMap.put("adminId", feedback.getAdminId());
                resultMap.put("handleResult", feedback.getHandleResult());
                resultMap.put("createTime", feedback.getCreateTime());
                resultMap.put("handleTime", feedback.getHandleTime());
                
                // 获取用户信息，添加反馈账号字段
                User user = userService.getById(feedback.getReporterId());
                if (user != null) {
                    resultMap.put("username", user.getUsername()); // 反馈账号字段
                } else {
                    resultMap.put("username", "未知用户");
                }
                
                return resultMap;
            }).collect(Collectors.toList());
            
            // 创建新的分页结果，包含转换后的记录
            Map<String, Object> pageResult = new HashMap<>();
            pageResult.put("records", mappedRecords);
            pageResult.put("total", feedbackPage.getTotal());
            pageResult.put("size", feedbackPage.getSize());
            pageResult.put("current", feedbackPage.getCurrent());
            pageResult.put("pages", feedbackPage.getPages());
            
            // 将结果存入缓存
            redisService.setCache(cacheKey, pageResult, CACHE_EXPIRE_TIME);
            
            return AjaxResult.success(pageResult);
        } catch (Exception e) {
            return AjaxResult.error("查询反馈列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询反馈详情
     * @param id 反馈ID
     * @return 反馈详情，包含反馈账号字段
     */
    @GetMapping("/{id}")
    public AjaxResult getFeedbackById(@PathVariable Integer id) {
        try {
            // 构建缓存键
            String cacheKey = FEEDBACK_DETAIL_CACHE_PREFIX + id;
            
            // 先从缓存中获取
            Object cachedData = redisService.getCache(cacheKey);
            if (cachedData != null) {
                return AjaxResult.success(cachedData);
            }
            
            // 查询反馈信息
            Feedback feedback = feedbackService.getById(id);
            if (feedback == null) {
                return AjaxResult.error("反馈不存在");
            }
            
            // 创建返回结果Map，包含反馈账号信息
            Map<String, Object> resultMap = new HashMap<>();
            
            // 添加反馈基本信息
            resultMap.put("id", feedback.getId());
            resultMap.put("reporterId", feedback.getReporterId());
            resultMap.put("content", feedback.getContent());
            resultMap.put("contactInfo", feedback.getContactInfo());
            resultMap.put("status", feedback.getStatus());
            resultMap.put("adminId", feedback.getAdminId());
            resultMap.put("handleResult", feedback.getHandleResult());
            resultMap.put("createTime", feedback.getCreateTime());
            resultMap.put("handleTime", feedback.getHandleTime());
            
            // 获取用户信息，添加反馈账号字段
            User user = userService.getById(feedback.getReporterId());
            if (user != null) {
                resultMap.put("username", user.getUsername()); // 反馈账号字段
            } else {
                resultMap.put("username", "未知用户");
            }
            
            // 将结果存入缓存
            redisService.setCache(cacheKey, resultMap, CACHE_EXPIRE_TIME);
            
            return AjaxResult.success(resultMap);
        } catch (Exception e) {
            return AjaxResult.error("查询反馈详情失败：" + e.getMessage());
        }
    }

    /**
     * 处理反馈
     * @param id 反馈ID
     * @param requestBody 请求体，包含处理结果描述
     * @param request HttpServletRequest，用于获取当前登录用户ID
     * @return 处理结果
     */
    @PutMapping("/{id}/handle")
    public AjaxResult handleFeedback(@PathVariable Integer id,
                                     @RequestBody Map<String, Object> requestBody,
                                     HttpServletRequest request) {
        try {
            // 获取处理结果描述
            String handleResult = (String) requestBody.get("handleResult");
            
            // 参数验证
            if (handleResult == null || handleResult.trim().isEmpty()) {
                return AjaxResult.error("处理结果描述不能为空");
            }
            
            // 获取当前登录用户ID
            Long userIdLong = (Long) request.getAttribute("userId");
            if (userIdLong == null) {
                return AjaxResult.error("无法获取当前登录用户信息");
            }
            Integer adminId = userIdLong.intValue();
            
            // 查询反馈信息
            Feedback feedback = feedbackService.getById(id);
            if (feedback == null) {
                return AjaxResult.error("反馈不存在");
            }
            
            // 更新反馈状态
            feedback.setStatus(1); // 已处理状态
            feedback.setHandleResult(handleResult.trim());
            feedback.setAdminId(adminId);
            feedback.setHandleTime(new Date());
            
            boolean result = feedbackService.updateById(feedback);
            if (result) {
                // 清除相关缓存
                clearFeedbackCache(id, feedback);
                
                // 发送反馈处理通知
                sendFeedbackNotification(feedback, handleResult.trim(), adminId);
                
                return AjaxResult.success("处理反馈成功");
            } else {
                return AjaxResult.error("处理反馈失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("处理反馈失败：" + e.getMessage());
        }
    }
    
    /**
     * 清除反馈相关缓存
     * @param id 反馈ID
     * @param feedback 反馈信息
     */
    private void clearFeedbackCache(Integer id, Feedback feedback) {
        // 清除反馈详情缓存
        String detailCacheKey = FEEDBACK_DETAIL_CACHE_PREFIX + id;
        redisService.deleteCache(detailCacheKey);
        
        // 清除反馈列表缓存（所有分页）
        // 注意：这里简化处理，实际项目中可以考虑使用Redis的keys命令匹配所有相关缓存键
        // 但在生产环境中应避免使用keys命令，可考虑使用缓存更新策略或消息队列
        for (int i = 1; i <= 100; i++) {
            for (int j = 10; j <= 100; j += 10) {
                String listCacheKey = FEEDBACK_LIST_CACHE_PREFIX + i + ":" + j;
                redisService.deleteCache(listCacheKey);
            }
        }
    }
    
    /**
     * 发送反馈处理通知
     * @param feedback 反馈信息
     * @param handleResult 处理结果描述
     * @param adminId 处理人ID
     */
    private void sendFeedbackNotification(Feedback feedback, String handleResult, Integer adminId) {
        // 创建通知对象
        Notification notification = new Notification();
        notification.setReceiverId(feedback.getReporterId());
        notification.setSenderId(adminId); // 发送者为当前登录的管理员
        notification.setType(0); // 通知类型：0-反馈结果
        notification.setTitle("反馈结果");
        notification.setContent(handleResult);
        notification.setCreateTime(new Date());
        notification.setIsRead(0); // 未读状态
        
        // 保存通知
        notificationService.save(notification);
    }
}