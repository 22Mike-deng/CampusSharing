package com.my.campussharing.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.utils.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员权限拦截器
 * @author 20225080902007
 * @description 管理员权限拦截器，用于验证JWT token和管理员权限
 * @createDate 2025-11-06 16:39:33
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        
        // 如果token为空，返回未授权
        if (token == null || token.isEmpty()) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new ObjectMapper().writeValueAsString(
                AjaxResult.unauthorized("未登录，请先登录")
            ));
            return false;
        }
        
        // 去除Bearer前缀（如果有）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token是否有效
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
        
        // 获取用户角色
        Integer role = JwtUtil.getRole(token);
        
        // 如果角色为空或不是管理员（1），返回禁止访问
        if (role == null || role != 1) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write(new ObjectMapper().writeValueAsString(
                AjaxResult.forbidden("您不是管理员，无权访问此资源")
            ));
            return false;
        }
        
        // 将用户信息存入请求属性，供后续使用
        request.setAttribute("userId", JwtUtil.getUserId(token));
        request.setAttribute("username", JwtUtil.getUsername(token));
        request.setAttribute("role", role);
        
        return true;
    }
}