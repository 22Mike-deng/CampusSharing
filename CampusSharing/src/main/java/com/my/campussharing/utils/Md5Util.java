package com.my.campussharing.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 * @author 20225080902007
 * @description MD5加密工具类，用于密码加密存储和验证
 * @createDate 2025-11-06 16:39:33
 */
public class Md5Util {
    
    /**
     * MD5加密方法
     * @param text 要加密的文本
     * @return 加密后的字符串
     */
    public static String encrypt(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(text.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return "";
        }
    }
    
    /**
     * 验证密码是否正确
     * @param text 明文密码
     * @param md5Text MD5加密后的密码
     * @return 是否匹配
     */
    public static boolean verify(String text, String md5Text) {
        return encrypt(text).equals(md5Text);
    }
}