package com.my.campussharing.service.impl;

import com.my.campussharing.service.EmailService;
import com.my.campussharing.service.RedisService;
import com.my.campussharing.service.VerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * 验证码服务实现类
 * @author 20225080902007
 * @description 用于生成和验证验证码的服务实现类
 * @createDate 2025-12-18
 */
@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

    @Autowired
    private RedisService redisService;

    @Autowired
    private EmailService emailService;

    // 验证码长度
    private static final int CODE_LENGTH = 6;
    // 验证码过期时间（秒）
    private static final long EXPIRE_TIME = 300;
    // 验证码前缀
    private static final String CODE_PREFIX = "email_code:";

    /**
     * 生成6位数字验证码
     * @return 生成的验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 生成邮箱验证码
     * @param email 邮箱地址
     * @return 生成的验证码
     */
    @Override
    public String generateEmailCode(String email) {
        // 生成验证码
        String code = generateCode();
        // 存储到Redis，设置5分钟过期
        redisService.setCache(CODE_PREFIX + email, code, EXPIRE_TIME);
        return code;
    }

    /**
     * 发送邮箱验证码
     * @param email 邮箱地址
     * @return 是否发送成功
     */
    @Override
    public boolean sendEmailCode(String email) {
        // 生成验证码
        String code = generateEmailCode(email);
        // 构建邮件内容
        String subject = "校园资料分享平台 - 验证码";
        String content = "您的验证码是：" + code + "，有效期为5分钟，请尽快使用。";
        // 发送邮件
        return emailService.sendSimpleEmail(email, subject, content);
    }

    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证成功
     */
    @Override
    public boolean verifyEmailCode(String email, String code) {
        // 从Redis获取验证码
        Object storedCode = redisService.getCache(CODE_PREFIX + email);
        if (storedCode == null) {
            return false;
        }
        // 验证验证码
        return storedCode.toString().equals(code);
    }

    /**
     * 检查验证码是否存在
     * @param email 邮箱地址
     * @return 是否存在
     */
    @Override
    public boolean checkCodeExists(String email) {
        return redisService.hasKey(CODE_PREFIX + email);
    }

    /**
     * 删除验证码
     * @param email 邮箱地址
     */
    @Override
    public void deleteCode(String email) {
        redisService.deleteCache(CODE_PREFIX + email);
    }
}
