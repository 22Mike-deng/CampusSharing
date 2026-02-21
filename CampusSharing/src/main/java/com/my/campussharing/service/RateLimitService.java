package com.my.campussharing.service;

/**
 * 限流服务接口
 * @author 20225080902007
 * @description 用于处理请求限流的服务接口
 * @createDate 2025-12-18
 */
public interface RateLimitService {
    
    /**
     * 检查是否允许请求
     * @param key 限流键（可以是IP地址、邮箱等）
     * @param maxRequests 最大请求次数
     * @param expireTime 过期时间（秒）
     * @return 是否允许请求
     */
    boolean isAllowed(String key, long maxRequests, long expireTime);
    
    /**
     * 检查是否允许发送验证码
     * @param email 邮箱地址
     * @return 是否允许发送验证码
     */
    boolean isAllowedToSendCode(String email);
    
    /**
     * 检查是否允许发送验证码（按IP）
     * @param ip IP地址
     * @return 是否允许发送验证码
     */
    boolean isAllowedToSendCodeByIp(String ip);
}
