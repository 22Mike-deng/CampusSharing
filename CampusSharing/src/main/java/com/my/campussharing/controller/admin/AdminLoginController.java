package com.my.campussharing.controller.admin;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.dto.LoginRequestDTO;
import com.my.campussharing.dto.LoginResponseDTO;
import com.my.campussharing.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员登录控制器
 * @author 20225080902007
 * @description 管理员登录控制器，处理管理员登录相关请求
 * @createDate 2025-11-06 16:39:33
 */
@RestController
@RequestMapping("/admin")
public class AdminLoginController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 管理员登录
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
            
            // 设置登录类型为管理员（1）
            loginRequest.setLoginType(1);
            
            // 调用登录服务
            LoginResponseDTO loginResponse = userService.login(loginRequest);
            
            // 返回登录结果
            return AjaxResult.success("登录成功", loginResponse);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
    
    /**
     * 管理员退出登录
     * @return 退出结果
     */
    @PostMapping("/logout")
    public AjaxResult logout() {
        // 由于使用JWT，服务端无需做特殊处理，前端删除token即可
        return AjaxResult.success("退出成功");
    }
}