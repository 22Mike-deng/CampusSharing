package com.my.campussharing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.my.campussharing.config.WechatConfig;
import com.my.campussharing.domain.User;
import com.my.campussharing.service.WechatLoginService;
import com.my.campussharing.mapper.UserMapper;
import com.my.campussharing.dto.WechatLoginRequestDTO;
import com.my.campussharing.dto.WechatLoginResponseDTO;
import com.my.campussharing.dto.WechatRegisterRequestDTO;
import com.my.campussharing.utils.Md5Util;
import com.my.campussharing.utils.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
* @author 20225080902007
* @description 微信登录服务实现类，提供微信小程序登录相关功能
* @createDate 2025-11-14
*/
@Service
public class WechatLoginServiceImpl extends ServiceImpl<UserMapper, User> implements WechatLoginService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private WechatConfig wechatConfig;
    
    /**
     * 微信一键授权登录
     * @param loginRequest 微信登录请求参数
     * @return 登录响应结果
     * @throws Exception 登录失败时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WechatLoginResponseDTO wechatLogin(WechatLoginRequestDTO loginRequest) throws Exception {
        // 1. 参数校验
        if (loginRequest == null || !StringUtils.hasText(loginRequest.getCode())) {
            throw new IllegalArgumentException("微信授权码不能为空");
        }
        
        // 2. 调用微信API获取OpenID和SessionKey
        // 实际项目中应该调用微信API：https://api.weixin.qq.com/sns/jscode2session
        String openid;
        
        try {
            // 调用微信API获取真实的OpenID
            String appId = wechatConfig.getAppId();
            String appSecret = wechatConfig.getAppSecret();
            
            // 构建请求URL
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appId + 
                        "&secret=" + appSecret + 
                        "&js_code=" + loginRequest.getCode() + 
                        "&grant_type=authorization_code";
            
            // 发送HTTP请求
            String response = restTemplate.getForObject(url, String.class);
            
            // 解析响应获取openid
            if (response != null && response.contains("openid")) {
                // 使用简单的字符串解析获取openid
                int openidIndex = response.indexOf("\"openid\":\"");
                if (openidIndex != -1) {
                    int startIndex = openidIndex + "\"openid\":\"".length();
                    int endIndex = response.indexOf("\"", startIndex);
                    openid = response.substring(startIndex, endIndex);
                } else {
                    throw new RuntimeException("解析微信API响应失败，未找到openid");
                }
            } else {
                throw new RuntimeException("调用微信API失败：" + response);
            }
            
            // 打印日志，便于调试
    
            
        } catch (Exception e) {
            // 如果调用微信API失败，降级处理：使用code生成固定的openid
            System.err.println("调用微信API获取openid失败，降级处理: " + e.getMessage());
            
            // 检查Redis中是否已有该code对应的openid
            String redisKey = "wechat:code:" + loginRequest.getCode();
            Object cachedOpenid = redisTemplate.opsForValue().get(redisKey);
            
            if (cachedOpenid != null) {
                openid = (String) cachedOpenid;
            } else {
                // 生成一个基于code的固定OpenID，确保同一code总是生成相同的OpenID
                // 使用MD5加密确保一致性
                try {
                    MessageDigest md = MessageDigest.getInstance("MD5");
                    byte[] digest = md.digest(loginRequest.getCode().getBytes(StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    for (byte b : digest) {
                        sb.append(String.format("%02x", b));
                    }
                    openid = "wx_" + sb.toString();
                    
                    // 将openid缓存到Redis，设置24小时过期
                    redisTemplate.opsForValue().set(redisKey, openid, 24, TimeUnit.HOURS);
                } catch (NoSuchAlgorithmException ex) {
                    // 如果MD5不可用，使用简单的方式
                    openid = "wx_" + loginRequest.getCode().hashCode();
                    redisTemplate.opsForValue().set(redisKey, openid, 24, TimeUnit.HOURS);
                }
            }
        }
        
        // 3. 根据OpenID查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("wechat_openid", openid);
        User user = baseMapper.selectOne(queryWrapper);
        
        // 4. 判断用户是否存在
        boolean isNewUser = (user == null);
        
        if (user == null) {
            // 用户不存在，抛出异常，让前端处理注册流程
            throw new RuntimeException("用户不存在，请先注册，openid=" + openid);
        } else {
            // 检查用户状态
            if (user.getStatus() == 2) {
                // 账号被封禁
                throw new RuntimeException("您的账号已被封禁！");
            }
            // 用户已存在，更新最后登录时间
            user.setLastLoginTime(new Date());
            baseMapper.updateById(user);
        }
        
        // 5. 生成JWT token
        String token;
        try {
            token = JwtUtil.createToken(Long.valueOf(user.getId()), user.getUsername(), user.getRole());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("生成token失败", e);
        }
        
        // 6. 将用户信息缓存到Redis，缓存30分钟
        String userRedisKey = "wechat:user:" + user.getId();
        redisTemplate.opsForValue().set(userRedisKey, user, 30, TimeUnit.MINUTES);
        
        // 7. 构建并返回登录响应
        WechatLoginResponseDTO loginResponse = new WechatLoginResponseDTO();
        loginResponse.setToken(token);
        loginResponse.setUserId(Long.valueOf(user.getId()));
        loginResponse.setUsername(user.getUsername());
        loginResponse.setNickname(user.getNickname());
        loginResponse.setAvatar(user.getAvatar());
        loginResponse.setRole(user.getRole());
        loginResponse.setStatus(user.getStatus());
        loginResponse.setPhone(user.getPhone());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setIsNewUser(isNewUser);
        // 不再需要绑定手机号，直接设置为false
        loginResponse.setNeedBindPhone(false);
        
        return loginResponse;
    }
    
    /**
     * 微信用户注册
     * @param registerRequest 微信用户注册请求参数
     * @return 注册结果
     * @throws Exception 注册失败时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WechatLoginResponseDTO wechatRegister(WechatRegisterRequestDTO registerRequest) throws Exception {
        // 1. 参数校验
        if (registerRequest == null || !StringUtils.hasText(registerRequest.getWechatOpenid())) {
            throw new IllegalArgumentException("微信OpenID不能为空");
        }
        
        if (!StringUtils.hasText(registerRequest.getPassword())) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        // 2. 检查用户是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("wechat_openid", registerRequest.getWechatOpenid());
        User existingUser = baseMapper.selectOne(queryWrapper);
        
        if (existingUser != null) {
            throw new RuntimeException("用户已存在");
        }
        
        // 3. 检查用户名是否已存在
        if (StringUtils.hasText(registerRequest.getUsername())) {
            QueryWrapper<User> usernameQueryWrapper = new QueryWrapper<>();
            usernameQueryWrapper.eq("username", registerRequest.getUsername().trim());
            if (baseMapper.selectCount(usernameQueryWrapper) > 0) {
                throw new RuntimeException("用户名已存在");
            }
        }
        
        // 4. 检查手机号是否已存在
        if (StringUtils.hasText(registerRequest.getPhone())) {
            QueryWrapper<User> phoneQueryWrapper = new QueryWrapper<>();
            phoneQueryWrapper.eq("phone", registerRequest.getPhone().trim());
            if (baseMapper.selectCount(phoneQueryWrapper) > 0) {
                throw new RuntimeException("手机号已存在");
            }
        }
        
        // 5. 创建用户实体
        User user = new User();
        user.setWechat_openid(registerRequest.getWechatOpenid());
        user.setUsername(StringUtils.hasText(registerRequest.getUsername()) ? registerRequest.getUsername().trim() : "wx_user_" + System.currentTimeMillis());
        user.setNickname(StringUtils.hasText(registerRequest.getNickname()) ? registerRequest.getNickname() : "微信用户");
        user.setAvatar(registerRequest.getAvatar());
        user.setPhone(StringUtils.hasText(registerRequest.getPhone()) ? registerRequest.getPhone().trim() : null);
        user.setGender(registerRequest.getGender() != null ? registerRequest.getGender() : 2); // 默认未知
        user.setEmail(StringUtils.hasText(registerRequest.getEmail()) ? registerRequest.getEmail().trim() : null);
        
        // 处理出生日期
        if (StringUtils.hasText(registerRequest.getBirthDate())) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                user.setBirthDate(sdf.parse(registerRequest.getBirthDate()));
            } catch (Exception e) {
                // 日期解析失败，设置为null
                user.setBirthDate(null);
            }
        }
        
        user.setRole(0); // 普通用户
        user.setStatus(0); // 正常状态
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        user.setLastLoginTime(new Date());
        
        // 6. 设置用户密码（使用MD5加密）
        try {
            user.setPassword(Md5Util.encrypt(registerRequest.getPassword()));
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
        
        // 7. 插入用户
        if (baseMapper.insert(user) <= 0) {
            throw new RuntimeException("用户注册失败");
        }
        
        // 8. 生成JWT token
        String token;
        try {
            token = JwtUtil.createToken(Long.valueOf(user.getId()), user.getUsername(), user.getRole());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("生成token失败", e);
        }
        
        // 9. 将用户信息缓存到Redis，缓存30分钟
        String userRedisKey = "wechat:user:" + user.getId();
        redisTemplate.opsForValue().set(userRedisKey, user, 30, TimeUnit.MINUTES);
        
        // 10. 构建并返回登录响应
        WechatLoginResponseDTO loginResponse = new WechatLoginResponseDTO();
        loginResponse.setToken(token);
        loginResponse.setUserId(Long.valueOf(user.getId()));
        loginResponse.setUsername(user.getUsername());
        loginResponse.setNickname(user.getNickname());
        loginResponse.setAvatar(user.getAvatar());
        loginResponse.setRole(user.getRole());
        loginResponse.setStatus(user.getStatus());
        loginResponse.setPhone(user.getPhone());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setIsNewUser(true);
        // 不再需要绑定手机号，直接设置为false
        loginResponse.setNeedBindPhone(false);
        
        return loginResponse;
    }
    
    /**
     * 通过微信OpenID获取用户信息
     * @param openid 微信OpenID
     * @return 用户信息
     */
    @Override
    public WechatLoginResponseDTO getUserByWechatOpenid(String openid) {
        // 1. 参数校验
        if (!StringUtils.hasText(openid)) {
            return null;
        }
        
        // 2. 从Redis缓存中获取用户信息
        String redisKey = "wechat:openid:" + openid;
        User user = (User) redisTemplate.opsForValue().get(redisKey);
        
        if (user == null) {
            // 3. 缓存中没有，从数据库查询
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("wechat_openid", openid);
            user = baseMapper.selectOne(queryWrapper);
            
            if (user != null) {
                // 4. 将用户信息缓存到Redis，缓存30分钟
                redisTemplate.opsForValue().set(redisKey, user, 30, TimeUnit.MINUTES);
            }
        }
        
        if (user == null) {
            return null;
        }
        
        // 5. 构建并返回用户信息
        WechatLoginResponseDTO response = new WechatLoginResponseDTO();
        response.setUserId(Long.valueOf(user.getId()));
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setIsNewUser(false);
        response.setNeedBindPhone(!StringUtils.hasText(user.getPhone()));
        
        return response;
    }
    
    /**
     * 通过用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public WechatLoginResponseDTO getUserInfo(Long userId) {
        // 1. 参数校验
        if (userId == null) {
            return null;
        }
        
        // 2. 从Redis缓存中获取用户信息
        String redisKey = "wechat:user:" + userId;
        User user = (User) redisTemplate.opsForValue().get(redisKey);
        
        if (user == null) {
            // 3. 缓存中没有，从数据库查询
            user = baseMapper.selectById(userId);
            
            if (user != null) {
                // 4. 将用户信息缓存到Redis，缓存30分钟
                redisTemplate.opsForValue().set(redisKey, user, 30, TimeUnit.MINUTES);
            }
        }
        
        if (user == null) {
            return null;
        }
        
        // 5. 构建并返回用户信息
        WechatLoginResponseDTO response = new WechatLoginResponseDTO();
        response.setUserId(Long.valueOf(user.getId()));
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setIsNewUser(false);
        response.setNeedBindPhone(!StringUtils.hasText(user.getPhone()));
        
        return response;
    }
    
    /**
     * 绑定用户手机号
     * @param userId 用户ID
     * @param phoneNumber 手机号
     * @return 绑定结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindUserPhone(Long userId, String phoneNumber) {
        // 1. 参数校验
        if (userId == null || !StringUtils.hasText(phoneNumber)) {
            return false;
        }
        
        // 2. 检查手机号是否已被其他用户使用
        QueryWrapper<User> phoneQueryWrapper = new QueryWrapper<>();
        phoneQueryWrapper.eq("phone", phoneNumber.trim());
        phoneQueryWrapper.ne("id", userId);
        if (baseMapper.selectCount(phoneQueryWrapper) > 0) {
            throw new RuntimeException("手机号已被其他用户使用");
        }
        
        // 3. 更新用户手机号和用户名
        UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", userId);
        updateWrapper.set("phone", phoneNumber.trim());
        updateWrapper.set("username", phoneNumber.trim());
        updateWrapper.set("update_time", new Date());
        
        boolean result = baseMapper.update(null, updateWrapper) > 0;
        
        if (result) {
            // 4. 更新Redis缓存
            String redisKey = "wechat:user:" + userId;
            User user = (User) redisTemplate.opsForValue().get(redisKey);
            if (user != null) {
                user.setPhone(phoneNumber.trim());
                user.setUsername(phoneNumber.trim());
                redisTemplate.opsForValue().set(redisKey, user, 30, TimeUnit.MINUTES);
            }
        }
        
        return result;
    }
}