package com.my.campussharing.controller.api;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.domain.Comment;
import com.my.campussharing.domain.Material;
import com.my.campussharing.domain.Notification;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.*;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 20225080902007
 * @description 评论表 前端控制器
 * @createDate 2025-11-11 20:23:34
 */
@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Resource
    private CommentService commentService;

    @Resource
    private UserService userService;

    @Resource
    private MaterialService materialService;

    @Resource
    private NotificationService notificationService;

    @Resource
    private RedisService redisService;

    /**
     * 新增评论和回复评论
     * @param comment 评论信息
     * @return 是否成功
     * 前端请求示例：
     * POST /api/comment/add
     * {
     *     "material_id": 1,
     *     "user_id": 2,
     *     "content": "这是一个评论内容",
     *     "parent_id": null // 如果是一级评论则为null，回复评论则为对应的评论ID
     * }
     */
    @RequestMapping("/add")
    public AjaxResult addComment(@RequestBody Comment comment) {
        //如果父评论ID为空或为0，设置为0表示一级评论
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            comment.setParentId(0);
        }
        //如果父评论ID不为空且不为0，表示回复评论，需检查父评论是否存在，如果不存在则返回错误，如果存在则设置更新时间并继续
        else {
            Comment parentComment = commentService.getById(comment.getParentId());
            if (parentComment == null) {
                return AjaxResult.error("父评论不存在，无法回复");
            }
            //更新父评论的更新时间
            parentComment.setUpdateTime(new java.util.Date());
            commentService.updateById(parentComment);
        }

        //新增评论
        try
        {
            boolean success = commentService.addComment(comment);
            if (success) {
                // 清除对应资料的评论列表缓存
                String cacheKey = "comment:list:" + comment.getMaterialId();
                redisService.deleteCache(cacheKey);
                
                //创建评论通知
                Notification notification = new Notification();
                notification.setContent(comment.getContent());
                notification.setSenderId(comment.getUserId());
                notification.setMaterialId(comment.getMaterialId());
                notification.setCreateTime(new Date());
                notification.setIsRead(0);
                
                //根据评论类型设置不同的通知类型和接收者
                if (comment.getParentId() == 0) {
                    //一级评论：通知资料上传者
                    notification.setType(2); //评论通知
                    //获取资料信息
                    Material material = materialService.getById(comment.getMaterialId());
                    if (material != null) {
                        notification.setReceiverId(material.getUploaderId());
                        //获取发送者信息
                        User user = userService.getById(comment.getUserId());
                        if (user != null) {
                            notification.setTitle("用户：" + user.getNickname() + "评论了您的" + material.getTitle());
                        } else {
                            notification.setTitle("用户评论了您的" + material.getTitle());
                        }
                        //保存通知
                        notificationService.saveOrUpdate(notification);
                        // 清除接收者的通知列表缓存
                        String notificationCacheKey = "notification:user:" + material.getUploaderId();
                        redisService.deleteCache(notificationCacheKey);
                    }
                } else {
                    //回复评论：通知被回复的评论者
                    notification.setType(3); //回复通知
                    //获取父评论信息
                    Comment parentComment = commentService.getById(comment.getParentId());
                    if (parentComment != null) {
                        notification.setReceiverId(parentComment.getUserId());
                        //获取发送者信息
                        User user = userService.getById(comment.getUserId());
                        //获取资料信息
                        Material material = materialService.getById(comment.getMaterialId());
                        if (user != null && material != null) {
                            notification.setTitle("用户：" + user.getUsername() + "回复了您在" + material.getTitle() + "的评论");
                        } else {
                            notification.setTitle("有人回复了您的评论");
                        }
                        //保存通知
                        notificationService.saveOrUpdate(notification);
                        // 清除接收者的通知列表缓存
                        String notificationCacheKey = "notification:user:" + parentComment.getUserId();
                        redisService.deleteCache(notificationCacheKey);
                    }
                }
                
                return AjaxResult.success("评论成功");
            } else {
                return AjaxResult.error("评论失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("评论失败：" + e.getMessage());
        }
    }


    /**
   * 获取评论列表
   * @param materialId 资料ID
   * @return 评论列表，包含用户名信息
   * 前端请求示例：
   * GET /api/comment/list?materialId=1
   */
  @RequestMapping("/list")
  @SuppressWarnings("unchecked")
  public AjaxResult getCommentList(@RequestParam("materialId") Integer materialId) {
    // 构建缓存键
    String cacheKey = "comment:list:" + materialId;
    
    // 先从缓存中获取评论列表
    List<Map<String, Object>> cachedCommentList = (List<Map<String, Object>>) redisService.getCache(cacheKey);
    if (cachedCommentList != null) {
      // 缓存存在，直接返回
      return AjaxResult.success(cachedCommentList);
    }
    
    // 缓存中没有，从数据库查询
    //根据materialId查询评论列表
    List<Comment> commentList = commentService.list(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Comment>()
                    .eq("material_id", materialId)
                    .eq("is_deleted", 0)
                    .orderByDesc("create_time")
    );
    
    //创建返回结果列表，包含用户名信息
    List<Map<String, Object>> resultList = new ArrayList<>();
    
    //遍历评论列表，为每个评论添加用户名信息
    for (Comment comment : commentList) {
      //创建Map存储评论信息和用户名
      Map<String, Object> commentMap = new HashMap<>();
      //将评论信息转换为Map
      commentMap.put("id", comment.getId());
      commentMap.put("materialId", comment.getMaterialId());
      commentMap.put("userId", comment.getUserId());
      commentMap.put("content", comment.getContent());
      commentMap.put("parentId", comment.getParentId());
      commentMap.put("createTime", comment.getCreateTime());
      commentMap.put("updateTime", comment.getUpdateTime());
      commentMap.put("isDeleted", comment.getIsDeleted());
      
      //根据userId获取用户信息
      User user = userService.getById(comment.getUserId());
      if (user != null) {
        //添加用户名和昵称信息
        commentMap.put("username", user.getUsername());
        commentMap.put("nickname", user.getNickname());
        commentMap.put("avatar", user.getAvatar());
      } else {
        //如果用户不存在，添加默认值
        commentMap.put("username", "未知用户");
        commentMap.put("nickname", "未知用户");
        commentMap.put("avatar", "");
      }
      
      //将包含用户名信息的评论添加到结果列表
      resultList.add(commentMap);
    }
    
    // 将结果存入缓存，设置过期时间为30分钟
    redisService.setCache(cacheKey, resultList, 1800);
    
    //返回包含用户名信息的评论列表
    return AjaxResult.success(resultList);
  }

    /**
     * 根据ID查询评论详情
     * @param id 评论ID
     * @return 评论详情，包含用户名信息
     * 前端请求示例：
     * GET /api/comment/detail?id=1
     */
    @RequestMapping("/detail")
    public AjaxResult getCommentDetail(@RequestParam("id") Integer id) {
        // 根据ID查询评论
        Comment comment = commentService.getById(id);
        if (comment == null) {
            return AjaxResult.error("评论不存在");
        }
        
        // 创建返回结果Map，包含用户名信息
        Map<String, Object> resultMap = new HashMap<>();
        
        // 添加评论信息
        resultMap.put("id", comment.getId());
        resultMap.put("materialId", comment.getMaterialId());
        resultMap.put("userId", comment.getUserId());
        resultMap.put("content", comment.getContent());
        resultMap.put("parentId", comment.getParentId());
        resultMap.put("createTime", comment.getCreateTime());
        resultMap.put("updateTime", comment.getUpdateTime());
        resultMap.put("isDeleted", comment.getIsDeleted());
        
        // 获取用户信息
        User user = userService.getById(comment.getUserId());
        if (user != null) {
            resultMap.put("username", user.getUsername());
            resultMap.put("nickname", user.getNickname());
            resultMap.put("avatar", user.getAvatar());
            resultMap.put("userStatus", user.getStatus()); // 添加用户状态
        } else {
            resultMap.put("username", "未知用户");
            resultMap.put("nickname", "未知用户");
            resultMap.put("avatar", "");
            resultMap.put("userStatus", 0);
        }
        
        return AjaxResult.success(resultMap);
    }

    /**
     * 删除评论
     * @param comment 评论信息
     * @return 是否成功
     * 前端请求示例：
     * POST /api/comment/delete
     * {
     *     "id": 1
     * }
     */
    @RequestMapping("/delete")
    public AjaxResult deleteComment(@RequestBody Comment comment) {
        //逻辑删除评论
        Comment existingComment = commentService.getById(comment.getId());
        if (existingComment == null) {
            return AjaxResult.error("评论不存在，无法删除");
        }
        existingComment.setIsDeleted(1);

        try {
        boolean success = commentService.updateById(existingComment);
        //遍历检查评论下是否有回复评论，有则一并删除
        for (Comment replyComment : commentService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Comment>()
                       .eq("parent_id", comment.getId())
                       .eq("is_deleted", 0)
        )) {
            replyComment.setIsDeleted(1);
            commentService.updateById(replyComment);
        }
        if (success) {
            // 清除对应资料的评论列表缓存
            String cacheKey = "comment:list:" + existingComment.getMaterialId();
            redisService.deleteCache(cacheKey);
        }
        if (!success) {
            return AjaxResult.error("删除失败");
        }
        } catch (Exception e) {
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
        return AjaxResult.success("删除成功");
    }

}
