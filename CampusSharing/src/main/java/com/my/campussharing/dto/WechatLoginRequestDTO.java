package com.my.campussharing.dto;

import javax.validation.constraints.NotBlank;

/**
 * 微信授权登录请求DTO
 * @author 20225080902007
 * @description 微信授权登录请求数据传输对象，用于接收微信小程序登录请求参数
 * @createDate 2025-11-14
 */
public class WechatLoginRequestDTO {
    
    /**
     * 微信授权码
     */
    @NotBlank(message = "微信授权码不能为空")
    private String code;
    
    /**
     * 微信用户昵称
     */
    private String nickname;
    
    /**
     * 微信用户头像URL
     */
    private String avatarUrl;
    
    /**
     * 微信用户性别（0-未知，1-男，2-女）
     */
    private Integer gender;
    
    /**
     * 微信加密数据（包含用户手机号等敏感信息）
     */
    private String encryptedData;
    
    /**
     * 加密算法的初始向量
     */
    private String iv;
    
    /**
     * 微信用户手机号（可选，如果用户授权了手机号）
     */
    private String phoneNumber;
    
    public WechatLoginRequestDTO() {}
    
    public WechatLoginRequestDTO(String code, String nickname, String avatarUrl, Integer gender, 
                                String encryptedData, String iv, String phoneNumber) {
        this.code = code;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.gender = gender;
        this.encryptedData = encryptedData;
        this.iv = iv;
        this.phoneNumber = phoneNumber;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public String getAvatarUrl() {
        return avatarUrl;
    }
    
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    
    public Integer getGender() {
        return gender;
    }
    
    public void setGender(Integer gender) {
        this.gender = gender;
    }
    
    public String getEncryptedData() {
        return encryptedData;
    }
    
    public void setEncryptedData(String encryptedData) {
        this.encryptedData = encryptedData;
    }
    
    public String getIv() {
        return iv;
    }
    
    public void setIv(String iv) {
        this.iv = iv;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    @Override
    public String toString() {
        return "WechatLoginRequestDTO{" +
                "code='" + code + '\'' +
                ", nickname='" + nickname + '\'' +
                ", avatarUrl='" + avatarUrl + '\'' +
                ", gender=" + gender +
                ", encryptedData='[PROTECTED]'" +
                ", iv='[PROTECTED]'" +
                ", phoneNumber='[PROTECTED]'" +
                '}';
    }
}