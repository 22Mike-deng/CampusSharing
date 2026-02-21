package com.my.campussharing.service.impl;

import com.my.campussharing.service.RedisService;
import com.my.campussharing.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Redis服务实现类
 * @author 20225080902007
 * @description Redis服务实现类，实现Redis相关的业务操作
 * @createDate 2025-11-14
 */
@Service
public class RedisServiceImpl implements RedisService {

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 设置缓存
     * @param key 缓存键
     * @param value 缓存值
     * @param expireTime 过期时间（秒）
     */
    @Override
    public void setCache(String key, Object value, long expireTime) {
        if (expireTime > 0) {
            redisUtils.set(key, value, expireTime);
        } else {
            redisUtils.set(key, value);
        }
    }

    /**
     * 获取缓存
     * @param key 缓存键
     * @return 缓存值
     */
    @Override
    public Object getCache(String key) {
        return redisUtils.get(key);
    }

    /**
     * 删除缓存
     * @param key 缓存键
     */
    @Override
    public void deleteCache(String key) {
        redisUtils.del(key);
    }

    /**
     * 判断缓存是否存在
     * @param key 缓存键
     * @return 是否存在
     */
    @Override
    public boolean hasKey(String key) {
        return redisUtils.hasKey(key);
    }

    /**
     * 设置缓存过期时间
     * @param key 缓存键
     * @param expireTime 过期时间（秒）
     * @return 是否设置成功
     */
    @Override
    public boolean expire(String key, long expireTime) {
        return redisUtils.expire(key, expireTime);
    }

    /**
     * 获取缓存过期时间
     * @param key 缓存键
     * @return 过期时间（秒）
     */
    @Override
    public long getExpire(String key) {
        return redisUtils.getExpire(key);
    }
    
    /**
     * 根据前缀删除所有匹配的缓存
     * @param prefix 缓存前缀
     */
    @Override
    public void deleteCacheByPrefix(String prefix) {
        redisUtils.delByPrefix(prefix);
    }
}