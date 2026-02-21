package com.my.campussharing.service;

/**
 * 验证码服务接口
 * @author 20225080902007
 * @description 用于生成和验证验证码的服务接口
 * @createDate 2025-12-18
 */
public interface VerificationCodeService {
    
    /**
     * 生成邮箱验证码
     * @param email 邮箱地址
     * @return 生成的验证码
     */
    String generateEmailCode(String email);
    
    /**
     * 发送邮箱验证码
     * @param email 邮箱地址
     * @return 是否发送成功
     */
    boolean sendEmailCode(String email);
    
    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证成功
     */
    boolean verifyEmailCode(String email, String code);
    
    /**
     * 检查验证码是否存在
     * @param email 邮箱地址
     * @return 是否存在
     */
    boolean checkCodeExists(String email);
    
    /**
     * 删除验证码
     * @param email 邮箱地址
     */
    void deleteCode(String email);
}
