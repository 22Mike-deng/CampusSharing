package com.my.campussharing.dto;

import javax.validation.constraints.NotBlank;

/**
 * 密码修改请求DTO
 * @author 20225080902007
 * @description 密码修改请求数据传输对象，用于接收前端密码修改请求参数
 * @createDate 2025-12-19
 */
public class PasswordUpdateRequestDTO {
    
    /**
     * 旧密码
     */
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;
    
    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
    
    public PasswordUpdateRequestDTO() {}
    
    public PasswordUpdateRequestDTO(String oldPassword, String newPassword) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }
    
    public String getOldPassword() {
        return oldPassword;
    }
    
    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    
    @Override
    public String toString() {
        return "PasswordUpdateRequestDTO{" +
                "oldPassword='[PROTECTED]'" +
                ", newPassword='[PROTECTED]'" +
                '}';
    }
}