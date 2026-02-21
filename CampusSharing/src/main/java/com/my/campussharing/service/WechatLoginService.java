package com.my.campussharing.service;

import com.my.campussharing.dto.WechatLoginRequestDTO;
import com.my.campussharing.dto.WechatLoginResponseDTO;
import com.my.campussharing.dto.WechatRegisterRequestDTO;

/**
 * 微信登录服务接口
 * @author 20225080902007
 * @description 微信登录服务接口，提供微信小程序登录相关功能
 * @createDate 2025-11-14
 */
public interface WechatLoginService {
    
    /**
     * 微信一键授权登录
     * @param loginRequest 微信登录请求参数
     * @return 登录响应结果
     * @throws Exception 登录失败时抛出异常
     */
    WechatLoginResponseDTO wechatLogin(WechatLoginRequestDTO loginRequest) throws Exception;
    
    /**
     * 微信用户注册
     * @param registerRequest 微信用户注册请求参数
     * @return 登录响应结果
     * @throws Exception 注册失败时抛出异常
     */
    WechatLoginResponseDTO wechatRegister(WechatRegisterRequestDTO registerRequest) throws Exception;
    
    /**
     * 通过微信OpenID获取用户信息
     * @param openid 微信OpenID
     * @return 用户信息
     */
    WechatLoginResponseDTO getUserByWechatOpenid(String openid);
    
    /**
     * 通过用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    WechatLoginResponseDTO getUserInfo(Long userId);
    
    /**
     * 绑定用户手机号
     * @param userId 用户ID
     * @param phoneNumber 手机号
     * @return 绑定结果
     */
    boolean bindUserPhone(Long userId, String phoneNumber);
}