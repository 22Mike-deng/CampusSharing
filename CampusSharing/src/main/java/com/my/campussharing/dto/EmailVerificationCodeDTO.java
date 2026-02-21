package com.my.campussharing.dto;

import javax.validation.constraints.NotBlank;

/**
 * 邮箱验证码修改密码请求DTO
 * @author 20225080902007
 * @description 邮箱验证码修改密码请求数据传输对象，用于接收前端通过验证码修改密码的请求参数
 * @createDate 2025-12-19
 */
public class EmailVerificationCodeDTO {
    
    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
    
    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String verificationCode;
    
    public EmailVerificationCodeDTO() {}
    
    public EmailVerificationCodeDTO(String newPassword, String verificationCode) {
        this.newPassword = newPassword;
        this.verificationCode = verificationCode;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    
    public String getVerificationCode() {
        return verificationCode;
    }
    
    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
    
    @Override
    public String toString() {
        return "EmailVerificationCodeDTO{" +
                "newPassword='[PROTECTED]'" +
                ", verificationCode='" + verificationCode + "'" +
                '}';
    }
}