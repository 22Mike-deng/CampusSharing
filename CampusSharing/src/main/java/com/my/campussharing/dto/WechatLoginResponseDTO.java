package com.my.campussharing.dto;

/**
 * 微信登录响应DTO
 * @author 20225080902007
 * @description 微信登录响应数据传输对象，用于返回微信登录结果给前端
 * @createDate 2025-11-14
 */
public class WechatLoginResponseDTO {
    
    /**
     * JWT令牌
     */
    private String token;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 用户头像
     */
    private String avatar;
    
    /**
     * 用户角色（0-普通用户，1-管理员）
     */
    private Integer role;
    
    /**
     * 用户状态（0-正常，1-禁言，2-封禁）
     */
    private Integer status;
    
    /**
     * 用户手机号
     */
    private String phone;
    
    /**
     * 用户邮箱
     */
    private String email;
    
    /**
     * 是否为新用户（true-新用户，false-老用户）
     */
    private Boolean isNewUser;
    
    /**
     * 是否需要绑定手机号（true-需要，false-不需要）
     */
    private Boolean needBindPhone;
    
    public WechatLoginResponseDTO() {}
    
    public WechatLoginResponseDTO(String token, Long userId, String username, String nickname, 
                                 String avatar, Integer role, Integer status, String phone, 
                                 String email, Boolean isNewUser, Boolean needBindPhone) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.avatar = avatar;
        this.role = role;
        this.status = status;
        this.phone = phone;
        this.email = email;
        this.isNewUser = isNewUser;
        this.needBindPhone = needBindPhone;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
    
    public Integer getRole() {
        return role;
    }
    
    public void setRole(Integer role) {
        this.role = role;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Boolean getIsNewUser() {
        return isNewUser;
    }
    
    public void setIsNewUser(Boolean isNewUser) {
        this.isNewUser = isNewUser;
    }
    
    public Boolean getNeedBindPhone() {
        return needBindPhone;
    }
    
    public void setNeedBindPhone(Boolean needBindPhone) {
        this.needBindPhone = needBindPhone;
    }
    
    @Override
    public String toString() {
        return "WechatLoginResponseDTO{" +
                "token='" + token + '\'' +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", nickname='" + nickname + '\'' +
                ", avatar='" + avatar + '\'' +
                ", role=" + role +
                ", status=" + status +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", isNewUser=" + isNewUser +
                ", needBindPhone=" + needBindPhone +
                '}';
    }
}