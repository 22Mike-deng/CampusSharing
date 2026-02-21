package com.my.campussharing.dto;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 * @author 20225080902007
 * @description 登录请求数据传输对象，用于接收前端登录请求参数
 * @createDate 2025-11-06 16:39:33
 */
public class LoginRequestDTO {
    
    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 登录类型（0-普通用户登录，1-管理员登录）
     */
    private Integer loginType;
    
    public LoginRequestDTO() {}
    
    public LoginRequestDTO(String username, String password, Integer loginType) {
        this.username = username;
        this.password = password;
        this.loginType = loginType;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public Integer getLoginType() {
        return loginType;
    }
    
    public void setLoginType(Integer loginType) {
        this.loginType = loginType;
    }
    
    @Override
    public String toString() {
        return "LoginRequestDTO{" +
                "username='" + username + '\'' +
                ", password='[PROTECTED]'" +
                ", loginType=" + loginType +
                '}';
    }
}