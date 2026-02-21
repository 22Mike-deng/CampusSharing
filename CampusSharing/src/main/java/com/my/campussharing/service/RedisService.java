package com.my.campussharing.service;

/**
 * Redis服务接口
 * @author 20225080902007
 * @description Redis服务接口，定义Redis相关的业务操作
 * @createDate 2025-11-14
 */
public interface RedisService {

    /**
     * 设置缓存
     * @param key 缓存键
     * @param value 缓存值
     * @param expireTime 过期时间（秒）
     */
    void setCache(String key, Object value, long expireTime);

    /**
     * 获取缓存
     * @param key 缓存键
     * @return 缓存值
     */
    Object getCache(String key);

    /**
     * 删除缓存
     * @param key 缓存键
     */
    void deleteCache(String key);

    /**
     * 判断缓存是否存在
     * @param key 缓存键
     * @return 是否存在
     */
    boolean hasKey(String key);

    /**
     * 设置缓存过期时间
     * @param key 缓存键
     * @param expireTime 过期时间（秒）
     * @return 是否设置成功
     */
    boolean expire(String key, long expireTime);

    /**
     * 获取缓存过期时间
     * @param key 缓存键
     * @return 过期时间（秒）
     */
    long getExpire(String key);
    
    /**
     * 根据前缀删除所有匹配的缓存
     * @param prefix 缓存前缀
     */
    void deleteCacheByPrefix(String prefix);
}