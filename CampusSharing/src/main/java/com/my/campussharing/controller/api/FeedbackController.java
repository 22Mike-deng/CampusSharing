package com.my.campussharing.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.my.campussharing.config.WechatConfig;
import com.my.campussharing.domain.Feedback;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.FeedbackService;
import com.my.campussharing.service.RedisService;
import com.my.campussharing.service.UserService;
import com.my.campussharing.service.WechatLoginService;
import com.my.campussharing.dto.WechatLoginRequestDTO;
import com.my.campussharing.dto.WechatLoginResponseDTO;
import com.my.campussharing.common.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 反馈控制器
 * @author 20225080902007
 * @since 2025-12-16
 */
@RestController("apiFeedbackController")
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private WechatConfig wechatConfig;

    @Autowired
    private WechatLoginService wechatLoginService;
    
    @Autowired
    private RedisService redisService;

    /**
     * 添加反馈
     * @param feedback 反馈信息
     * @return 操作结果
     * 前端请求示例：
     * POST /api/feedback/add
     * {
     *   "reporterId": 1,
     *   "materialId": 1,
     *   "content": "反馈内容",
     *   "contactInfo": "联系方式"
     * }
     */
    @PostMapping("/add")
    public AjaxResult addFeedback(@RequestBody Feedback feedback) {
        try {
            // 设置默认值
            feedback.setStatus(0); // 待处理状态
            feedback.setCreateTime(new Date());
            
            // 保存反馈
            boolean result = feedbackService.save(feedback);
            if (result) {
                // 清除反馈列表缓存，确保管理员端能看到最新数据
                redisService.deleteCacheByPrefix("feedback:list:page:");
                return AjaxResult.success("反馈成功");
            } else {
                return AjaxResult.error("反馈失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("反馈失败：" + e.getMessage());
        }
    }

    /**
     * 登录页面反馈接口
     * 专门用于处理登录页面的反馈，不需要登录权限
     * @param requestBody 请求体，包含username、content、contactInfo
     * @return 操作结果
     * 前端请求示例：
     * POST /api/feedback/login-feedback
     * {
     *   "username": "testuser",
     *   "content": "反馈内容",
     *   "contactInfo": "联系方式"
     * }
     */
    @PostMapping("/login-feedback")
    public AjaxResult loginFeedback(@RequestBody Map<String, Object> requestBody) {
        try {
            // 1. 获取请求参数
            String username = (String) requestBody.get("username");
            String content = (String) requestBody.get("content");
            String contactInfo = (String) requestBody.get("contactInfo");
            
            // 2. 验证参数
            if (username == null || username.trim().isEmpty()) {
                return AjaxResult.error("账号不能为空");
            }
            
            if (content == null || content.trim().isEmpty()) {
                return AjaxResult.error("反馈内容不能为空");
            }
            
            // 3. 检查用户名是否存在
            QueryWrapper<User> userQuery = new QueryWrapper<>();
            userQuery.eq("username", username.trim());
            User user = userService.getOne(userQuery);
            if (user == null) {
                return AjaxResult.error("该账号不存在");
            }
            
            // 4. 获取用户ID
            Integer userId = user.getId();
            
            // 5. 检查提交间隔（12小时）
            String redisKey = "feedback:login:" + userId;
            Object lastSubmitTime = redisTemplate.opsForValue().get(redisKey);
            if (lastSubmitTime != null) {
                long lastTime = (long) lastSubmitTime;
                long currentTime = System.currentTimeMillis();
                long interval = currentTime - lastTime;
                long twelveHours = 2 * 60 * 60 * 1000;
                if (interval < twelveHours) {
                    return AjaxResult.error("您的反馈提交过于频繁，请"+(twelveHours - interval)/60/1000+"分钟后再试");
                }
            }
            
            // 6. 创建Feedback对象
            Feedback feedback = new Feedback();
            feedback.setReporterId(userId);
            feedback.setContent(content.trim());
            feedback.setContactInfo(contactInfo != null ? contactInfo.trim() : "");
            feedback.setStatus(0); // 待处理状态
            feedback.setCreateTime(new Date());
            
            // 7. 保存反馈
            boolean result = feedbackService.save(feedback);
            if (result) {
                // 8. 更新Redis中的提交时间
                redisTemplate.opsForValue().set(redisKey, System.currentTimeMillis(), 12, TimeUnit.HOURS);
                // 清除反馈列表缓存，确保管理员端能看到最新数据
                redisService.deleteCacheByPrefix("feedback:list:page:");
                return AjaxResult.success("反馈成功");
            } else {
                return AjaxResult.error("反馈失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("反馈失败：" + e.getMessage());
        }
    }

    /**
     * 通过微信code获取用户名
     * 专门用于反馈功能，通过微信code获取用户名，不执行登录流程，支持封禁用户
     * @param requestBody 请求体，包含code
     * @return 操作结果，包含用户名
     * 前端请求示例：
     * POST /api/feedback/get-username
     * {
     *   "code": "微信登录code"
     * }
     */
    @PostMapping("/get-username")
    public AjaxResult getUsernameByWechatCode(@RequestBody Map<String, Object> requestBody) {
        try {
            // 1. 获取请求参数
            String code = (String) requestBody.get("code");
            if (code == null || code.trim().isEmpty()) {
                return AjaxResult.error("微信code不能为空");
            }
            
            // 2. 调用微信官方API获取openid
            String appId = wechatConfig.getAppId();
            String appSecret = wechatConfig.getAppSecret();
            
            // 构建请求URL
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appId + 
                        "&secret=" + appSecret + 
                        "&js_code=" + code + 
                        "&grant_type=authorization_code";
            
            // 发送HTTP请求
            String response = restTemplate.getForObject(url, String.class);
            
            // 3. 解析响应获取openid
            String openid = null;
            if (response != null && response.contains("openid")) {
                // 使用简单的字符串解析获取openid
                int openidIndex = response.indexOf("\"openid\":\"");
                if (openidIndex != -1) {
                    int startIndex = openidIndex + "\"openid\":\"".length();
                    int endIndex = response.indexOf("\"", startIndex);
                    openid = response.substring(startIndex, endIndex);
                } else {
                    throw new RuntimeException("解析微信API响应失败，未找到openid");
                }
            } else {
                throw new RuntimeException("调用微信API失败：" + response);
            }
            
            // 4. 根据openid查询用户信息，不检查用户状态
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("wechat_openid", openid);
            User user = userService.getOne(queryWrapper);
            
            // 5. 返回用户名，不检查用户状态
            if (user != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("username", user.getUsername());
                return AjaxResult.success("获取用户名成功", result);
            } else {
                return AjaxResult.error("该微信账号尚未注册");
            }
        } catch (Exception e) {
            // 捕获所有异常，直接返回错误信息
            return AjaxResult.error("获取用户名失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询用户反馈记录列表
     * @param reporterId 反馈人ID
     * @return 反馈记录列表
     * 前端请求示例：
     * GET /api/feedback/list?reporterId=1
     */
    @GetMapping("/list")
    public AjaxResult getFeedbackList(@RequestParam("reporterId") Integer reporterId) {
        try {
            // 使用条件构造器查询用户的反馈记录
            QueryWrapper<Feedback> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("reporter_id", reporterId)
                        .orderByDesc("create_time");
            
            List<Feedback> feedbackList = feedbackService.list(queryWrapper);
            return AjaxResult.success(feedbackList);
        } catch (Exception e) {
            return AjaxResult.error("查询反馈记录失败：" + e.getMessage());
        }
    }
}
