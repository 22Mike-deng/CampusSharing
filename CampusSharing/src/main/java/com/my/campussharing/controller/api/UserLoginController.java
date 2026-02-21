package com.my.campussharing.controller.api;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.dto.LoginRequestDTO;
import com.my.campussharing.dto.LoginResponseDTO;
import com.my.campussharing.dto.UserRegisterRequestDTO;
import com.my.campussharing.service.RateLimitService;
import com.my.campussharing.service.UserService;
import com.my.campussharing.service.VerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户登录控制器
 * @author 20225080902007
 * @description 微信用户登录控制器，处理用户登录相关请求
 * @createDate 2025-11-06 16:39:33
 */
@RestController
@RequestMapping("/api/user")
public class UserLoginController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private VerificationCodeService verificationCodeService;
    
    @Autowired
    private RateLimitService rateLimitService;
    
    /**
     * 用户登录
     * @param loginRequest 登录请求参数
     * @return 登录结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginRequestDTO loginRequest) {
        try {
            // 手动验证参数
            if (loginRequest.getUsername() == null || loginRequest.getUsername().trim().isEmpty()) {
                return AjaxResult.error("用户名不能为空");
            }
            if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
                return AjaxResult.error("密码不能为空");
            }

            // 设置登录类型为普通用户或者管理员（0为普通用户，1为管理员）
            loginRequest.setLoginType(loginRequest.getLoginType() != 1 ? loginRequest.getLoginType() : 0 );

            // 调用登录服务
            LoginResponseDTO loginResponse = userService.login(loginRequest);

            // 返回登录结果
            return AjaxResult.success("登录成功", loginResponse);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
    
    /**
     * 用户退出登录
     * @return 退出结果
     */
    @PostMapping("/logout")
    public AjaxResult logout() {
        // 由于使用JWT，服务端无需做特殊处理，前端删除token即可
        return AjaxResult.success("退出成功");
    }
    
    /**
     * 获取客户端IP地址
     * @param request HttpServletRequest
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是多级代理，取第一个IP
        if (ip != null && ip.indexOf(",") > 0) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    
    /**
     * 发送邮箱验证码
     * @param params 请求参数，包含邮箱地址
     * @param request HttpServletRequest
     * @return 发送结果
     */
    @PostMapping("/send-email-code")
    public AjaxResult sendEmailCode(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String email = params.get("email");
            // 验证邮箱格式
            if (email == null || email.trim().isEmpty()) {
                return AjaxResult.error("邮箱不能为空");
            }
            if (!email.matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$") || email.length() > 50) {
                return AjaxResult.error("邮箱格式不正确");
            }
            
            // 获取客户端IP
            String ip = getClientIp(request);
            
            // 检查是否允许发送验证码（按邮箱）
            if (!rateLimitService.isAllowedToSendCode(email)) {
                return AjaxResult.error("同一邮箱5分钟内最多发送2次验证码");
            }
            
            // 检查是否允许发送验证码（按IP）
            if (!rateLimitService.isAllowedToSendCodeByIp(ip)) {
                return AjaxResult.error("同一IP每分钟最多发送2次验证码");
            }
            
            // 发送验证码
            boolean success = verificationCodeService.sendEmailCode(email);
            
            // 返回结果
            return success ? AjaxResult.success("验证码发送成功") : AjaxResult.error("验证码发送失败");
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
    
    /**
     * 用户注册
     * @param registerRequest 注册请求参数
     * @return 注册结果
     */
    @PostMapping("/register")
    public AjaxResult register(@RequestBody UserRegisterRequestDTO registerRequest) {
        try {
            // 手动验证参数
            if (registerRequest.getUsername() == null || registerRequest.getUsername().trim().isEmpty()) {
                return AjaxResult.error("用户名不能为空");
            }
            if (registerRequest.getPassword() == null || registerRequest.getPassword().trim().isEmpty()) {
                return AjaxResult.error("密码不能为空");
            }
            if (registerRequest.getPassword().length() < 6) {
                return AjaxResult.error("密码长度不能少于6位");
            }
            if (registerRequest.getEmail() == null || registerRequest.getEmail().trim().isEmpty()) {
                return AjaxResult.error("邮箱不能为空");
            }
            if (!registerRequest.getEmail().matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$") || registerRequest.getEmail().length() > 50) {
                return AjaxResult.error("邮箱格式不正确");
            }

            // 调用注册服务
            boolean success = userService.register(registerRequest);

            // 返回注册结果
            return success ? AjaxResult.success("注册成功") : AjaxResult.error("注册失败");
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
    
    /**
     * 发送忘记密码验证码
     * @param params 请求参数，包含用户名和邮箱
     * @param request HttpServletRequest
     * @return 发送结果
     */
    @PostMapping("/send-forgot-password-code")
    public AjaxResult sendForgotPasswordCode(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String username = params.get("username");
            String email = params.get("email");
            
            // 验证参数
            if (username == null || username.trim().isEmpty()) {
                return AjaxResult.error("用户名不能为空");
            }
            if (email == null || email.trim().isEmpty()) {
                return AjaxResult.error("邮箱不能为空");
            }
            if (!email.matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
                return AjaxResult.error("邮箱格式不正确");
            }
            
            // 检查用户名是否存在
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.my.campussharing.domain.User> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            queryWrapper.eq("username", username.trim());
            com.my.campussharing.domain.User user = userService.getOne(queryWrapper);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 检查用户邮箱是否与输入的邮箱一致
            if (!email.equals(user.getEmail())) {
                return AjaxResult.error("用户账号下绑定的邮箱与输入的邮箱不一致");
            }
            
            // 获取客户端IP
            String ip = getClientIp(request);
            
            // 检查是否允许发送验证码（按邮箱）
            if (!rateLimitService.isAllowedToSendCode(email)) {
                return AjaxResult.error("同一邮箱5分钟内最多发送2次验证码");
            }
            
            // 检查是否允许发送验证码（按IP）
            if (!rateLimitService.isAllowedToSendCodeByIp(ip)) {
                return AjaxResult.error("同一IP每分钟最多发送2次验证码");
            }
            
            // 发送验证码
            boolean success = verificationCodeService.sendEmailCode(email);
            
            // 返回结果
            return success ? AjaxResult.success("验证码发送成功") : AjaxResult.error("验证码发送失败");
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
    
    /**
     * 通过验证码重置密码
     * @param params 请求参数，包含用户名、邮箱、验证码和新密码
     * @return 重置结果
     */
    @PostMapping("/reset-password")
    public AjaxResult resetPassword(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String email = params.get("email");
            String code = params.get("code");
            String newPassword = params.get("newPassword");
            
            // 验证参数
            if (username == null || username.trim().isEmpty()) {
                return AjaxResult.error("用户名不能为空");
            }
            if (email == null || email.trim().isEmpty()) {
                return AjaxResult.error("邮箱不能为空");
            }
            if (code == null || code.trim().isEmpty()) {
                return AjaxResult.error("验证码不能为空");
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return AjaxResult.error("新密码不能为空");
            }
            if (newPassword.length() < 6) {
                return AjaxResult.error("新密码长度不能少于6位");
            }
            
            // 检查用户名是否存在
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.my.campussharing.domain.User> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            queryWrapper.eq("username", username.trim());
            com.my.campussharing.domain.User user = userService.getOne(queryWrapper);
            if (user == null) {
                return AjaxResult.error("用户不存在");
            }
            
            // 检查用户邮箱是否与输入的邮箱一致
            if (!email.equals(user.getEmail())) {
                return AjaxResult.error("用户账号下绑定的邮箱与输入的邮箱不一致");
            }
            
            // 验证验证码
            if (!verificationCodeService.verifyEmailCode(email, code)) {
                return AjaxResult.error("验证码无效或已过期");
            }
            
            // 更新密码
            user.setPassword(com.my.campussharing.utils.Md5Util.encrypt(newPassword));
            user.setUpdateTime(new java.util.Date());
            boolean success = userService.updateById(user);
            
            // 返回结果
            return success ? AjaxResult.success("密码重置成功") : AjaxResult.error("密码重置失败");
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
}