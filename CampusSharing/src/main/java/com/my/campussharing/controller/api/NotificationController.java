package com.my.campussharing.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.Notification;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.MaterialService;
import com.my.campussharing.service.NotificationService;
import com.my.campussharing.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 小程序通知管理控制器
 *
 * @author 20225080902007
 * @since 2025-11-21
 */
@RestController("apiNotificationController")
@RequestMapping("/api/notice")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 缓存键前缀
    private static final String NOTIFICATION_CACHE_KEY_PREFIX = "notification:user:";

    /**
     * 评论通知创建
     * @param notification 通知信息
     * @return AjaxResult 是否成功
     * 前端请求示例：
     * POST /api/notice/comment
     * {
     *     "title": "您有一条新的评论",
     *     "content": "用户张三评论了您的帖子",
     *     "receiver_id": 123,
     *     “sender_id”: 0
     *     “material_id”: 456
     *     "type": 2
     * }
     */
    @RequestMapping("/comment")
    public AjaxResult createCommentNotification(@RequestBody Notification notification) {
        //创建评论通知
        // 如果type是2，表示评论通知，设置相关字段：
        if (notification.getType() == 2) {
            // 设置标题“用户”+“用户名”+“评论了您的”+“资料标题”
            Material material = materialService.getById(notification.getMaterialId());
            User user = userService.getById(notification.getSenderId());
            if (user == null) {
                return AjaxResult.error("发送者不存在，无法创建评论通知");
            }
            if (material == null) {
                return AjaxResult.error("被评论的资料不存在，无法创建评论通知");
            }
            notification.setTitle("用户：" + user.getUsername() + "评论了您的" + material.getTitle());
        } else if (notification.getType() == 3) {
            // 如果type是3，表示回复评论通知，设置相关字段：
            Material material = materialService.getById(notification.getMaterialId());
            User user = userService.getById(notification.getSenderId());
            if (user == null) {
                return AjaxResult.error("发送者不存在，无法创建回复评论通知");
            }
            if (material == null) {
                return AjaxResult.error("被评论的资料不存在，无法创建回复评论通知");
            }
            notification.setTitle("用户：" + user.getUsername() + "回复了您在" + material.getTitle() + "的评论");
        } else {
            return AjaxResult.error("不支持的通知类型，无法创建评论通知");
        }

        // 设置创建时间为当前时间
        notification.setCreateTime(new Date());
        // 设置是否已读为0（未读）
        notification.setIsRead(0);
        try {
            // 保存通知
            boolean success = notificationService.saveOrUpdate(notification);
            if (success) {
                return AjaxResult.success("评论通知创建成功");
            } else {
                return AjaxResult.error("评论通知创建失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("创建评论通知时发生错误: " + e.getMessage());
        }
    }


    /**
     * 用户获取通知列表
     * @param receiverId 接受者ID也就是用户ID
     * @return AjaxResult 包含通知列表
     * 前端请求示例：
     * GET /api/notice/unread?receiver_id=123
     */
    @RequestMapping("/unread")
    public AjaxResult getUnreadNotifications(@RequestParam("receiver_id") Integer receiverId) {
        // 缓存键
        String cacheKey = NOTIFICATION_CACHE_KEY_PREFIX + receiverId;
        
        // 先从缓存中获取通知列表
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        
        if (resultList == null) {
            // 缓存不存在，从数据库中获取
            List<Notification> notificationList = notificationService.list(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Notification>()
                            .eq("receiver_id", receiverId)
                            //排除已清除的通知
                            .ne("is_read", 2)
                            .orderByAsc("is_read")
                            .orderByDesc("create_time")
            );
            
            // 创建返回结果列表，包含用户名信息
            resultList = new ArrayList<>();

            // 遍历通知列表，添加发送者和接收者用户名
            for (Notification notification : notificationList) {
                Map<String, Object> notificationMap = new HashMap<>();
                notificationMap.put("id", notification.getId());
                notificationMap.put("title", notification.getTitle());
                notificationMap.put("content", notification.getContent());
                notificationMap.put("type", notification.getType());
                notificationMap.put("receiver_id", notification.getReceiverId());
                notificationMap.put("create_time", notification.getCreateTime());
                notificationMap.put("is_read", notification.getIsRead());
                notificationMap.put("sender_id", notification.getSenderId());
                notificationMap.put("material_id", notification.getMaterialId());

                // 根据sender_id获取发送者用户名
                User sender = userService.getById(notification.getSenderId());
                if (sender != null) {
                    notificationMap.put("senderusername", sender.getNickname());
                } else {
                    notificationMap.put("senderusername", "未知用户");
                }

                // 根据receiver_id获取接收者用户名
                User receiver = userService.getById(notification.getReceiverId());
                if (receiver != null) {
                    notificationMap.put("receiverusername", receiver.getNickname());
                } else {
                    notificationMap.put("receiverusername", "未知用户");
                }

                // 将包含用户名信息的通知添加到结果列表
                resultList.add(notificationMap);
            }
            
            // 将结果存入缓存，有效期1小时
            redisTemplate.opsForValue().set(cacheKey, resultList, 1, TimeUnit.HOURS);
        }

        // 返回未读通知列表
        return AjaxResult.success(resultList);
    }


    /**
     * 标记通知为已读
     * @param notification 通知信息
     * @return AjaxResult 是否成功
     * 前端请求示例：
     * POST /api/notice/markRead
     * {
     *     "id": 1
     * }
     */
     @RequestMapping("/markRead")
     public AjaxResult markNotificationAsRead(@RequestBody Notification notification) {
        //根据id查询通知
        Notification existingNotification = notificationService.getById(notification.getId());
        if (existingNotification == null) {
            return AjaxResult.error("通知不存在，无法标记为已读");
        }
        //设置是否已读为1（已读）
        existingNotification.setIsRead(1);
        //更新通知
        boolean success = notificationService.updateById(existingNotification);
        if (success) {
            // 清除接收者的通知列表缓存
            String cacheKey = NOTIFICATION_CACHE_KEY_PREFIX + existingNotification.getReceiverId();
            redisTemplate.delete(cacheKey);
            return AjaxResult.success("通知标记为已读成功");
        } else {
            return AjaxResult.error("通知标记为已读失败");
        }
    }

    /**根据receiver_id删除所有已读通知
     * 清除通知设置is_read为2（已清除）
     * @param notification 通知信息
     * @return AjaxResult 是否成功
     * 前端请求示例：
     * POST /api/notice/clearRead
     * {
     *     "receiver_id": 123
     * }
     */
    @RequestMapping("/clearRead")
    public AjaxResult clearReadNotifications(@RequestBody Notification notification) {
        //根据receiver_id查询已读通知列表
        List<Notification> notificationList = notificationService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Notification>()
                        .eq("receiver_id", notification.getReceiverId())
                        .eq("is_read", 1)
        );
        //设置是否已读为2（已清除）
        notificationList.forEach(
                n -> n.setIsRead(2)
        );
        try {
            //更新通知
            boolean success = notificationService.updateBatchById(notificationList);
            if (success) {
                // 清除接收者的通知列表缓存
                String cacheKey = NOTIFICATION_CACHE_KEY_PREFIX + notification.getReceiverId();
                redisTemplate.delete(cacheKey);
                return AjaxResult.success("已清除所有已读通知");
            } else {
                return AjaxResult.success("当前用户没有已读通知可清除");
            }
        } catch (Exception e) {
            return AjaxResult.error("清除已读通知时发生错误: " + e.getMessage());
        }
    }

    /**
     * 全部已读
     * 根据receiver_id更新所有未读通知为已读
     * @param notification 通知信息
     * @return AjaxResult 是否成功
     * 前端请求示例：
     * POST /api/notice/markAllRead
     * {
     *     "receiver_id": 123
     * }
     */
    @RequestMapping("/markAllRead")
    public AjaxResult markAllAsRead(@RequestBody Notification notification) {
        //根据receiver_id查询未读通知列表
        List<Notification> notificationList = notificationService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Notification>()
                        .eq("receiver_id", notification.getReceiverId())
                        .eq("is_read", 0)
        );
        //设置是否已读为1（已读）
        notificationList.forEach(
                n -> n.setIsRead(1)
        );
        try {
            //更新通知
            boolean success = notificationService.updateBatchById(notificationList);
            if (success) {
                // 清除接收者的通知列表缓存
                String cacheKey = NOTIFICATION_CACHE_KEY_PREFIX + notification.getReceiverId();
                redisTemplate.delete(cacheKey);
                return AjaxResult.success("全部已读成功");
            } else {
                return AjaxResult.success("当前用户没有未读通知可标记为已读");
            }
        } catch (Exception e) {
            return AjaxResult.error("全部已读时发生错误: " + e.getMessage());
        }
    }

}
