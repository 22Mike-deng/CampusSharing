package com.my.campussharing.service.impl;

import com.my.campussharing.service.RedisService;
import com.my.campussharing.service.RateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 限流服务实现类
 * @author 20225080902007
 * @description 用于处理请求限流的服务实现类
 * @createDate 2025-12-18
 */
@Service
public class RateLimitServiceImpl implements RateLimitService {
    
    @Autowired
    private RedisService redisService;
    
    // 限流前缀
    private static final String RATE_LIMIT_PREFIX = "rate_limit:";
    // 验证码限流前缀
    private static final String CODE_LIMIT_PREFIX = "code_limit:";
    // IP限流前缀
    private static final String IP_LIMIT_PREFIX = "ip_limit:";
    
    // 默认配置：同一邮箱5分钟内最多发送3次验证码
    private static final long DEFAULT_MAX_REQUESTS_PER_EMAIL = 2;
    private static final long DEFAULT_EXPIRE_TIME_PER_EMAIL = 300;
    
    // 默认配置：同一IP每分钟最多发送2次验证码
    private static final long DEFAULT_MAX_REQUESTS_PER_IP = 2;
    private static final long DEFAULT_EXPIRE_TIME_PER_IP = 60;
    
    /**
     * 检查是否允许请求
     * @param key 限流键（可以是IP地址、邮箱等）
     * @param maxRequests 最大请求次数
     * @param expireTime 过期时间（秒）
     * @return 是否允许请求
     */
    @Override
    public boolean isAllowed(String key, long maxRequests, long expireTime) {
        String redisKey = RATE_LIMIT_PREFIX + key;
        
        // 从Redis获取当前请求次数
        Object countObj = redisService.getCache(redisKey);
        Long count = countObj != null ? Long.valueOf(countObj.toString()) : 0L;
        
        if (count < maxRequests) {
            // 请求次数未达到限制，自增并设置过期时间
            redisService.setCache(redisKey, count + 1, expireTime);
            return true;
        } else {
            // 请求次数达到限制
            return false;
        }
    }
    
    /**
     * 检查是否允许发送验证码
     * @param email 邮箱地址
     * @return 是否允许发送验证码
     */
    @Override
    public boolean isAllowedToSendCode(String email) {
        String redisKey = CODE_LIMIT_PREFIX + email;
        return isAllowed(redisKey, DEFAULT_MAX_REQUESTS_PER_EMAIL, DEFAULT_EXPIRE_TIME_PER_EMAIL);
    }
    
    /**
     * 检查是否允许发送验证码（按IP）
     * @param ip IP地址
     * @return 是否允许发送验证码
     */
    @Override
    public boolean isAllowedToSendCodeByIp(String ip) {
        String redisKey = IP_LIMIT_PREFIX + ip;
        return isAllowed(redisKey, DEFAULT_MAX_REQUESTS_PER_IP, DEFAULT_EXPIRE_TIME_PER_IP);
    }
}
