package com.my.campussharing.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.utils.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT认证拦截器
 * @author 20225080902007
 * @description JWT认证拦截器，用于验证用户身份和权限
 * @createDate 2025-11-06 16:39:33
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取token
        String token = request.getHeader("Authorization");
        
        // 如果没有token，返回未授权
        if (token == null || token.isEmpty()) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new ObjectMapper().writeValueAsString(
                AjaxResult.unauthorized("未登录，请先登录")
            ));
            return false;
        }
        
        // 去掉Bearer前缀（如果有）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        try {
            if (!JwtUtil.verify(token)) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(new ObjectMapper().writeValueAsString(
                    AjaxResult.unauthorized("token无效，请重新登录")
                ));
                return false;
            }
            
            // 检查token是否过期
            if (JwtUtil.isExpired(token)) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(new ObjectMapper().writeValueAsString(
                    AjaxResult.unauthorized("token已过期，请重新登录")
                ));
                return false;
            }
            
            // 将用户信息存入请求属性中，方便后续使用
            Long userId = JwtUtil.getUserId(token);
            String username = JwtUtil.getUsername(token);
            Integer role = JwtUtil.getRole(token);
            
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("role", role);
            
            return true;
        } catch (Exception e) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new ObjectMapper().writeValueAsString(
                AjaxResult.unauthorized("token验证失败，请重新登录")
            ));
            return false;
        }
    }
}