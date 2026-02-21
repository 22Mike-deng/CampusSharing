package com.my.campussharing.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * @author 20225080902007
 * @description JWT工具类，用于生成、验证和解析JWT令牌
 * @createDate 2025-11-06 16:39:33
 */
public class JwtUtil {
    
    /**
     * 过期时间：24小时
     */
    private static final long EXPIRE_TIME = 24 * 60 * 60 * 1000;
    
    /**
     * 密钥
     */
    private static final String SECRET = "campus-sharing-jwt-secret";
    
    /**
     * 生成jwt token
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色（0-普通用户，1-管理员）
     * @return token字符串
     */
    public static String createToken(Long userId, String username, Integer role) throws UnsupportedEncodingException {
        // 过期时间
        Date date = new Date(System.currentTimeMillis() + EXPIRE_TIME);
        // 创建JWT
        Algorithm algorithm = Algorithm.HMAC256(SECRET);
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withClaim("role", role)
                .withExpiresAt(date)
                .sign(algorithm);
    }
    
    /**
     * 校验token是否正确
     * @param token 密钥
     * @return 是否正确
     */
    public static boolean verify(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(SECRET);
            JWTVerifier verifier = JWT.require(algorithm).build();
            verifier.verify(token);
            return true;
        } catch (JWTVerificationException | UnsupportedEncodingException exception) {
            return false;
        }
    }
    
    /**
     * 获取token中的用户ID
     * @param token token字符串
     * @return 用户ID
     */
    public static Long getUserId(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim("userId").asLong();
        } catch (JWTDecodeException e) {
            return null;
        }
    }
    
    /**
     * 获取token中的用户名
     * @param token token字符串
     * @return 用户名
     */
    public static String getUsername(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim("username").asString();
        } catch (JWTDecodeException e) {
            return null;
        }
    }
    
    /**
     * 获取token中的用户角色
     * @param token token字符串
     * @return 用户角色（0-普通用户，1-管理员）
     */
    public static Integer getRole(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim("role").asInt();
        } catch (JWTDecodeException e) {
            return null;
        }
    }
    
    /**
     * 判断token是否过期
     * @param token token字符串
     * @return 是否过期
     */
    public static boolean isExpired(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getExpiresAt().before(new Date());
        } catch (JWTDecodeException e) {
            return true;
        }
    }
}