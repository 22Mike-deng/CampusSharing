package com.my.campussharing.config;

import com.my.campussharing.interceptor.AdminAuthInterceptor;
import com.my.campussharing.interceptor.JwtAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * @author 26440
 * @description Web MVC配置类，用于注册拦截器等配置
 * @createDate 2025-11-06 16:39:33
 * @updateDate 2024-10-26 移除CORS配置，使用独立的CorsConfig类
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;
    
    @Autowired
    private AdminAuthInterceptor adminAuthInterceptor;
    
    /**
     * 注册拦截器
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册JWT认证拦截器
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")  // 只拦截api路径
                .excludePathPatterns(
                        "/api/user/login",   // 放行用户登录接口
                        "/api/user/logout",   // 放行用户退出接口
                        "/api/wechat/login",  // 放行微信登录接口
                        "/api/user//send-email-code",
                        "/api/user/send-forgot-password-code",
                        "/api/user/reset-password",
                        "/api/user/send-email-code", // 放行发送邮箱验证码接口
//                        "/api/material/**" ,// 测试时放行资料接口
//                        "/api/material/UpdateMtags", // 放行资料更新标签接口
//                        "/api/category/**", // 测试时放行分类接口
//                        "/api/favorite/**", // 测试时放行收藏接口
//                        "/api/comment/**", // 测试时放行评论相关接口
//                        "/api/count/**", // 测试时放行统计接口
//                        "/api/user/**", // 测试时放行用户信息接口
//                        "/api/notice/**", // 测试时放行通知接口
                        "/api/feedback/login-feedback", // 放行登录界面的反馈接口
                        "/api/feedback/get-username", // 放行反馈获取用户名接口
                        "/api/wechat/register", // 放行微信注册接口
                        "/api/user/register" // 放行用户注册接口



                );
        
        // 注册管理员权限拦截器
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**")  // 拦截所有admin路径
                .excludePathPatterns(
                        "/admin/login",   // 放行管理员登录接口
                        "/admin/logout"//放行管理员退出接口
//                        "/admin/tag/**" // 放行标签相关接口
                );
    }
}