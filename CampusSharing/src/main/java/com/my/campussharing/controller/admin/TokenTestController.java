package com.my.campussharing.controller.admin;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.utils.JwtUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * Token测试控制器
 * @author 20225080902007
 * @description 用于测试JWT token解析和权限验证
 * @createDate 2025-11-06 16:39:33
 */
@RestController
@RequestMapping("/admin/token-test")
public class TokenTestController {
    
    /**
     * 测试token解析
     * @param authorization 请求头中的token
     * @param request HTTP请求对象
     * @return 解析结果
     */
    @GetMapping("/parse")
    public AjaxResult testTokenParse(@RequestHeader("Authorization") String authorization, HttpServletRequest request) {
        try {
            // 去掉Bearer前缀（如果有）
            String token = authorization;
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // 解析token
            Long userId = JwtUtil.getUserId(token);
            String username = JwtUtil.getUsername(token);
            Integer role = JwtUtil.getRole(token);
            
            // 获取request中的属性
            Object reqUserId = request.getAttribute("userId");
            Object reqUsername = request.getAttribute("username");
            Object reqRole = request.getAttribute("role");
            
            return AjaxResult.success("token解析成功", 
                "token解析结果 - userId: " + userId + 
                ", username: " + username + 
                ", role: " + role + 
                ", isAdmin: " + (role != null && role == 1) +
                "<br>request属性 - userId: " + reqUserId + 
                ", username: " + reqUsername + 
                ", role: " + reqRole + 
                ", isAdmin: " + (reqRole != null && reqRole.equals(1)));
        } catch (Exception e) {
            return AjaxResult.error("token解析失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成测试token
     * @return 生成的token
     */
    @GetMapping("/generate")
    public AjaxResult generateToken() {
        try {
            // 生成管理员token
            String adminToken = JwtUtil.createToken(1L, "admin", 1);
            
            // 生成普通用户token
            String userToken = JwtUtil.createToken(2L, "user", 0);
            
            return AjaxResult.success("token生成成功", 
                "adminToken: " + adminToken + 
                "<br>userToken: " + userToken);
        } catch (Exception e) {
            return AjaxResult.error("token生成失败: " + e.getMessage());
        }
    }
}