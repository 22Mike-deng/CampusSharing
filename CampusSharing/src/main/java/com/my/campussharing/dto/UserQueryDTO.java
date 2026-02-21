package com.my.campussharing.dto;

/**
 * 用户查询DTO
 * @author 20225080902007
 * @description 用户查询数据传输对象，用于接收前端用户查询请求参数
 * @createDate 2025-11-06 16:39:33
 */
public class UserQueryDTO {
    
    /**
     * 用户名（模糊查询）
     */
    private String username;
    
    /**
     * 昵称（模糊查询）
     */
    private String nickname;
    
    /**
     * 邮箱（模糊查询）
     */
    private String email;
    
    /**
     * 手机号（模糊查询）
     */
    private String phone;
    
    /**
     * 角色：0-普通用户，1-管理员
     */
    private Integer role;
    
    /**
     * 状态：0-正常，1-禁言，2-封禁
     */
    private Integer status;
    
    /**
     * 当前页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量
     */
    private Integer pageSize = 10;
    
    public UserQueryDTO() {}
    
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
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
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
    
    public Integer getPageNum() {
        return pageNum;
    }
    
    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }
    
    public Integer getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}