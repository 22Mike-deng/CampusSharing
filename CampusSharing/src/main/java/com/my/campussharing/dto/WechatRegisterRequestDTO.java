package com.my.campussharing.dto;

import javax.validation.constraints.NotBlank;

/**
 * 微信用户注册请求DTO
 * @author 20225080902007
 * @description 微信用户注册请求数据传输对象，用于接收微信小程序用户注册请求参数
 * @createDate 2025-11-14
 */
public class WechatRegisterRequestDTO {
    
    /**
     * 微信OpenID
     */
    @NotBlank(message = "微信OpenID不能为空")
    private String wechatOpenid;
    
    /**
     * 用户密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 用户名（手机号）
     */
    private String username;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 用户头像URL
     */
    private String avatar;
    
    /**
     * 用户手机号
     */
    private String phone;
    
    /**
     * 用户性别（0-男，1-女，2-未知）
     */
    private Integer gender;
    
    /**
     * 用户邮箱
     */
    private String email;
    
    /**
     * 用户出生日期
     */
    private String birthDate;
    
    public WechatRegisterRequestDTO() {}
    
    public WechatRegisterRequestDTO(String wechatOpenid, String password, String username, String nickname, 
                                   String avatar, String phone, Integer gender, String email, String birthDate) {
        this.wechatOpenid = wechatOpenid;
        this.password = password;
        this.username = username;
        this.nickname = nickname;
        this.avatar = avatar;
        this.phone = phone;
        this.gender = gender;
        this.email = email;
        this.birthDate = birthDate;
    }
    
    public String getWechatOpenid() {
        return wechatOpenid;
    }
    
    public void setWechatOpenid(String wechatOpenid) {
        this.wechatOpenid = wechatOpenid;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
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
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public Integer getGender() {
        return gender;
    }
    
    public void setGender(Integer gender) {
        this.gender = gender;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getBirthDate() {
        return birthDate;
    }
    
    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }
    
    @Override
    public String toString() {
        return "WechatRegisterRequestDTO{" +
                "wechatOpenid='" + wechatOpenid + '\'' +
                ", password='" + password + '\'' +
                ", username='" + username + '\'' +
                ", nickname='" + nickname + '\'' +
                ", avatar='" + avatar + '\'' +
                ", phone='" + phone + '\'' +
                ", gender=" + gender +
                ", email='" + email + '\'' +
                ", birthDate='" + birthDate + '\'' +
                '}';
    }
}