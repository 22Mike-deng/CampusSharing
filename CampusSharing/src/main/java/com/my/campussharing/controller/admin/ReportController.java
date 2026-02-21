package com.my.campussharing.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.my.campussharing.annotation.RequireRole;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.*;
import com.my.campussharing.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * @author 20225080902007
 * @description 管理员举报管理控制器
 * @createDate 2025-12-16 10:00:00
 */
@RestController
@RequestMapping("/admin/report")
@RequireRole(value = {1}, name = "管理员", desc = "资料管理接口需要管理员权限")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CommentService commentService;
    
    @Autowired
    private RedisService redisService;

    /**
     * 分页查询举报列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 举报列表
     */
    @GetMapping("/page")
    public AjaxResult getReportPage(@RequestParam(defaultValue = "1") Integer pageNum, 
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 构建分页对象
            Page<Report> page = new Page<>(pageNum, pageSize);
            
            // 构建查询条件：按状态排序（未处理在前），按创建时间倒序（最新在前）
            LambdaQueryWrapper<Report> queryWrapper = new LambdaQueryWrapper<Report>()
                    .orderByAsc(Report::getStatus)
                    .orderByDesc(Report::getCreateTime);
            
            // 查询分页数据
            IPage<Report> reportPage = reportService.page(page, queryWrapper);
            
            return AjaxResult.success(reportPage);
        } catch (Exception e) {
            return AjaxResult.error("查询举报列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询举报详情
     * @param id 举报ID
     * @return 举报详情
     */
    @GetMapping("/{id}")
    public AjaxResult getReportById(@PathVariable Integer id) {
        try {
            Report report = reportService.getById(id);
            if (report == null) {
                return AjaxResult.error("举报不存在");
            }
            return AjaxResult.success(report);
        } catch (Exception e) {
            return AjaxResult.error("查询举报详情失败：" + e.getMessage());
        }
    }

    /**
     * 更新举报状态（处理举报）
     * @param id 举报ID
     * @param requestBody 请求体，包含处理状态、处理结果描述和处理人ID
     * @param request HttpServletRequest，用于获取当前登录用户ID
     * @return 处理结果
     */
    @PutMapping("/{id}/handle")
    public AjaxResult handleReport(@PathVariable Integer id, 
                                   @RequestBody java.util.Map<String, Object> requestBody,
                                   javax.servlet.http.HttpServletRequest request) {
        try {
            // 安全获取并转换status参数
            Integer status = null;
            Object statusObj = requestBody.get("status");
            if (statusObj != null) {
                if (statusObj instanceof String) {
                    status = Integer.parseInt((String) statusObj);
                } else if (statusObj instanceof Integer) {
                    status = (Integer) statusObj;
                } else if (statusObj instanceof Long) {
                    status = ((Long) statusObj).intValue();
                }
            }
            
            // 获取handleResult参数
            String handleResult = (String) requestBody.get("handleResult");
            
            // 安全获取并转换adminId参数
            Integer adminId = null;
            Object adminIdObj = requestBody.get("adminId");
            if (adminIdObj != null) {
                if (adminIdObj instanceof String) {
                    adminId = Integer.parseInt((String) adminIdObj);
                } else if (adminIdObj instanceof Integer) {
                    adminId = (Integer) adminIdObj;
                } else if (adminIdObj instanceof Long) {
                    adminId = ((Long) adminIdObj).intValue();
                }
            }
            
            // 获取当前登录用户ID
            Integer senderId = null;
            Long userIdLong = (Long) request.getAttribute("userId");
            if (userIdLong != null) {
                senderId = userIdLong.intValue();
            } else {
                // 如果无法获取当前登录用户ID，使用adminId作为发送者ID
                senderId = adminId;
            }
            
            // 参数验证
            if (status == null || (status != 1 && status != 2)) {
                return AjaxResult.error("状态值不正确，只能为1（已处理）或2（已驳回）");
            }
            if (handleResult == null || handleResult.trim().isEmpty()) {
                return AjaxResult.error("处理结果描述不能为空");
            }
            
            // 查询举报信息
            Report report = reportService.getById(id);
            if (report == null) {
                return AjaxResult.error("举报不存在");
            }
            
            // 更新举报状态
            report.setStatus(status);
            report.setHandleResult(handleResult);
            report.setAdminId(senderId);
            report.setHandleTime(new Date());
            
            boolean result = reportService.updateById(report);
            if (result) {
                // 发送举报处理通知，使用当前登录用户ID作为发送者ID
                sendReportNotification(report, handleResult, senderId);
                return AjaxResult.success("处理举报成功");
            } else {
                return AjaxResult.error("处理举报失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("处理举报失败：" + e.getMessage());
        }
    }

    /**
     * 发送举报处理通知
     * @param report 举报信息
     * @param handleResult 处理结果描述
     * @param senderId 发送者ID，当前登录的管理员ID
     */
    private void sendReportNotification(Report report, String handleResult, Integer senderId) {
        // 创建通知对象
        Notification notification = new Notification();
        notification.setReceiverId(report.getReporterId());
        notification.setSenderId(senderId); // 使用当前登录的管理员ID
        notification.setType(4); // 举报处理结果
        notification.setCreateTime(new Date());
        notification.setIsRead(0); // 未读
        
        // 定义变量用于存储相关对象，确保在整个方法中都可用
        Material material = null;
        User reportedUser = null;
        Comment comment = null;
        
        // 设置通知标题
        String statusDesc = report.getStatus() == 1 ? "已处理" : "已驳回";
        notification.setTitle("你举报处理结果是" + statusDesc);
        
        // 获取相关信息，构建通知内容
        String relatedInfo = "";
        
        if (report.getMaterialId() != null) {
            // 举报的是资料
            material = materialService.getById(report.getMaterialId());
            if (material != null) {
                relatedInfo = "您举报的资料：" + material.getTitle();
            }

            // 如果处理的状态是已处理，向资料的发布者发送通知
            if (report.getStatus() == 1 && material != null) {
                // 创建通知对象 给资料发布者
                Notification materialNotification = new Notification();
                materialNotification.setReceiverId(material.getUploaderId());
                materialNotification.setSenderId(senderId); // 使用当前登录的管理员ID
                materialNotification.setType(4); // 举报处理结果
                materialNotification.setCreateTime(new Date());
                materialNotification.setIsRead(0); // 未读
                materialNotification.setTitle("您的资料被举报处理了");
                materialNotification.setContent("您发布的资料《" + material.getTitle() + "》因违规已被管理员处理，请遵守平台规则。多次违规可能导致账号封禁。");
                notificationService.save(materialNotification);
                
                // 清除资料发布者的通知缓存
                String materialPublisherCacheKey = "notification:user:" + material.getUploaderId();
                redisService.deleteCache(materialPublisherCacheKey);
            }

        } else if (report.getReportedUserId() != null) {
            // 举报的是用户
            reportedUser = userService.getById(report.getReportedUserId());
            if (reportedUser != null) {
                relatedInfo = "您举报的用户：" + reportedUser.getUsername();
            }

            // 如果处理的状态是已处理，向被举报用户发送通知
            if (report.getStatus() == 1 && reportedUser != null) {
                // 创建通知对象 给被举报用户
                Notification userNotification = new Notification();
                userNotification.setReceiverId(reportedUser.getId());
                userNotification.setSenderId(senderId); // 使用当前登录的管理员ID
                userNotification.setType(4); // 举报处理结果
                userNotification.setCreateTime(new Date());
                userNotification.setIsRead(0); // 未读
                userNotification.setTitle("您被举报处理了");
                userNotification.setContent("您被管理员处理为违规用户，可能会导致账号封禁。请遵守平台规则。");
                notificationService.save(userNotification);
                
                // 清除被举报用户的通知缓存
                String reportedUserCacheKey = "notification:user:" + reportedUser.getId();
                redisService.deleteCache(reportedUserCacheKey);
            }

        } else if (report.getCommentId() != null) {
            // 举报的是评论
            comment = commentService.getById(report.getCommentId());
            if (comment != null) {
                relatedInfo = "您举报的评论内容：" + comment.getContent();
            }

            // 如果处理的状态是已处理，向评论的发布者发送通知
            if (report.getStatus() == 1 && comment != null) {
                // 创建通知对象 给评论发布者
                Notification commentNotification = new Notification();
                commentNotification.setReceiverId(comment.getUserId());
                commentNotification.setSenderId(senderId); // 使用当前登录的管理员ID
                commentNotification.setType(4); // 举报处理结果
                commentNotification.setCreateTime(new Date());
                commentNotification.setIsRead(0); // 未读
                commentNotification.setTitle("您的评论被举报处理了");
                commentNotification.setContent("您发布的评论《" + comment.getContent() + "》因违规已被管理员处理，请遵守平台规则。多次违规可能导致账号封禁。");
                notificationService.save(commentNotification);
                
                // 清除评论发布者的通知缓存
                String commentPublisherCacheKey = "notification:user:" + comment.getUserId();
                redisService.deleteCache(commentPublisherCacheKey);
            }
        }
        
        // 设置通知内容
        notification.setContent(relatedInfo + "，处理结果：" + handleResult);
        
        // 保存通知
        notificationService.save(notification);
        
        // 清除举报人的通知缓存
        String reporterCacheKey = "notification:user:" + report.getReporterId();
        redisService.deleteCache(reporterCacheKey);
    }
    
    /**
     * 更新资料状态（举报处理专用）
     * @param requestBody 请求体，包含资料ID和状态
     * @return 处理结果
     */
    @PutMapping("/material/status")
    public AjaxResult updateMaterialStatusForReport(@RequestBody java.util.Map<String, Object> requestBody) {
        try {
            // 从请求体中获取参数
            Integer materialId = null;
            Object materialIdObj = requestBody.get("materialId");
            if (materialIdObj != null) {
                if (materialIdObj instanceof String) {
                    materialId = Integer.parseInt((String) materialIdObj);
                } else if (materialIdObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    materialId = ((Number) materialIdObj).intValue();
                }
            }
            
            Integer status = null;
            Object statusObj = requestBody.get("status");
            if (statusObj != null) {
                if (statusObj instanceof String) {
                    status = Integer.parseInt((String) statusObj);
                } else if (statusObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    status = ((Number) statusObj).intValue();
                }
            }
            
            // 参数验证
            if (materialId == null) {
                return AjaxResult.error("资料ID不能为空");
            }
            if (status == null || (status != 0 && status != 1)) {
                return AjaxResult.error("状态值不正确，只能为0（正常）或1（违规禁用）");
            }
            
            // 检查资料是否存在
            Material material = materialService.getById(materialId);
            if (material == null) {
                return AjaxResult.error("资料不存在");
            }
            
            // 更新资料状态
            material.setStatus(status);
            // 无论状态是否改变，都尝试更新
            materialService.updateById(material);
            
            // 清除Redis中的资料缓存（如果存在）
            String materialCacheKey = "material:detail:" + materialId;
            redisService.deleteCache(materialCacheKey);
            
            // 无论updateById返回true还是false，只要没有异常就返回成功
            return AjaxResult.success("更新资料状态成功");
        } catch (Exception e) {
            return AjaxResult.error("更新资料状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新用户状态（举报处理专用）
     * @param requestBody 请求体，包含用户ID和状态
     * @return 处理结果
     */
    @PutMapping("/user/status")
    public AjaxResult updateUserStatusForReport(@RequestBody java.util.Map<String, Object> requestBody) {
        try {
            // 从请求体中获取参数
            Integer userId = null;
            Object userIdObj = requestBody.get("userId");
            if (userIdObj != null) {
                if (userIdObj instanceof String) {
                    userId = Integer.parseInt((String) userIdObj);
                } else if (userIdObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    userId = ((Number) userIdObj).intValue();
                }
            }
            
            Integer status = null;
            Object statusObj = requestBody.get("status");
            if (statusObj != null) {
                if (statusObj instanceof String) {
                    status = Integer.parseInt((String) statusObj);
                } else if (statusObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    status = ((Number) statusObj).intValue();
                }
            }
            
            // 参数验证
            if (userId == null) {
                return AjaxResult.error("用户ID不能为空");
            }
            if (status == null || (status != 0 && status != 1 && status != 2)) {
                return AjaxResult.error("状态值不正确，只能为0（正常）、1（禁用）或2（封禁）");
            }
            
            // 更新用户状态
            userService.updateUserStatus(Long.valueOf(userId), status);
            
            // 清除Redis中的用户缓存（如果存在）
            String userCacheKey = "user:detail:" + userId;
            redisService.deleteCache(userCacheKey);
            
            // 无论updateById返回true还是false，只要没有异常就返回成功
            return AjaxResult.success("更新用户状态成功");
        } catch (Exception e) {
            return AjaxResult.error("更新用户状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新评论相关状态（举报处理专用）
     * 1. 禁言用户
     * 2. 删除评论
     * @param requestBody 请求体，包含评论ID、用户ID和状态
     * @return 处理结果
     */
    @PutMapping("/comment/status")
    public AjaxResult updateCommentStatusForReport(@RequestBody java.util.Map<String, Object> requestBody) {
        try {
            // 从请求体中获取参数
            Integer commentId = null;
            Object commentIdObj = requestBody.get("commentId");
            if (commentIdObj != null) {
                if (commentIdObj instanceof String) {
                    commentId = Integer.parseInt((String) commentIdObj);
                } else if (commentIdObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    commentId = ((Number) commentIdObj).intValue();
                }
            }
            
            Integer userId = null;
            Object userIdObj = requestBody.get("userId");
            if (userIdObj != null) {
                if (userIdObj instanceof String) {
                    userId = Integer.parseInt((String) userIdObj);
                } else if (userIdObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    userId = ((Number) userIdObj).intValue();
                }
            }
            
            Integer status = null;
            Object statusObj = requestBody.get("status");
            if (statusObj != null) {
                if (statusObj instanceof String) {
                    status = Integer.parseInt((String) statusObj);
                } else if (statusObj instanceof Number) {
                    // 处理所有数字类型，包括Integer、Long、Double等
                    status = ((Number) statusObj).intValue();
                }
            }
            
            // 参数验证
            if (commentId == null) {
                return AjaxResult.error("评论ID不能为空");
            }
            if (userId == null) {
                return AjaxResult.error("用户ID不能为空");
            }
            if (status == null || (status != 0 && status != 1)) {
                return AjaxResult.error("状态值不正确，只能为0（正常）或1（禁言）");
            }
            
            // 1. 更新用户状态为禁言
            userService.updateUserStatus(Long.valueOf(userId), status);
            
            // 获取最新用户信息
            User updatedUser = userService.getById(Long.valueOf(userId));
            if (updatedUser != null) {
                // 更新Redis中的用户登录缓存
                String loginCacheKey = "wechat:user:" + userId;
                redisService.setCache(loginCacheKey, updatedUser, 1800); // 30分钟过期时间
                
                // 更新或清除用户详情缓存
                String detailCacheKey = "user:detail:" + userId;
                redisService.deleteCache(detailCacheKey);
            }
            
            // 2. 删除评论及所有回复
            Comment comment = commentService.getById(commentId);
            if (comment != null) {
                // 删除主评论
                comment.setIsDeleted(1);
                commentService.updateById(comment);
                
                // 删除所有回复评论
                for (Comment replyComment : commentService.list(
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Comment>()
                                .eq("parent_id", commentId)
                                .eq("is_deleted", 0)
                )) {
                    replyComment.setIsDeleted(1);
                    commentService.updateById(replyComment);
                }
                
                // 3. 清除对应资料的评论列表缓存
                String cacheKey = "comment:list:" + comment.getMaterialId();
                redisService.deleteCache(cacheKey);
            }
            
            return AjaxResult.success("操作成功，用户已禁言，评论已删除");
        } catch (Exception e) {
            return AjaxResult.error("操作失败：" + e.getMessage());
        }
    }
}