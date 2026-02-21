package com.my.campussharing.controller.api;

import com.my.campussharing.common.AjaxResult;
import com.my.campussharing.dto.WechatLoginRequestDTO;
import com.my.campussharing.dto.WechatLoginResponseDTO;
import com.my.campussharing.dto.WechatRegisterRequestDTO;
import com.my.campussharing.service.WechatLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 20225080902007
 * @description 微信小程序授权登录控制器
 * @createDate 2025-11-14
 */
@RestController
@RequestMapping("/api/wechat")
public class WechatLoginController {

    @Autowired
    private WechatLoginService wechatLoginService;

    /**
     * 微信一键授权登录
     * @param loginRequest 微信登录请求参数
     * @return 登录响应结果
     */
    @PostMapping("/login")
    public AjaxResult wechatLogin(@RequestBody WechatLoginRequestDTO loginRequest) {
        try {
            WechatLoginResponseDTO response = wechatLoginService.wechatLogin(loginRequest);
            return AjaxResult.success("微信登录成功", response);
        } catch (Exception e) {
            // 捕获所有异常，包括RuntimeException
            String errorMessage = e.getMessage();
    
            
            // 检查是否是用户不存在的异常
            if (errorMessage != null && errorMessage.contains("用户不存在")) {
                // 尝试从错误信息中提取openid
                String openid = "";
                if (errorMessage.contains("openid=")) {
                    openid = errorMessage.substring(errorMessage.indexOf("openid=") + 7);
                    System.out.println("从错误信息中提取到openid: " + openid);
                }
                
                // 构建返回数据，包含openid，供前端注册使用
                Map<String, Object> data = new HashMap<>();
                data.put("openid", openid);
                data.put("needRegister", true);
                
                System.out.println("返回401错误，openid: " + openid);
                return AjaxResult.error(401, "用户不存在，请先注册，openid=" + openid, data);
            }
            return AjaxResult.error("微信登录失败：" + errorMessage);
        }
    }

    /**
     * 微信用户注册
     * @param registerRequest 微信用户注册请求参数
     * @return 登录响应结果
     */
    @PostMapping("/register")
    public AjaxResult wechatRegister(@RequestBody WechatRegisterRequestDTO registerRequest) {
        try {
            WechatLoginResponseDTO response = wechatLoginService.wechatRegister(registerRequest);
            return AjaxResult.success("微信用户注册成功", response);
        } catch (Exception e) {
            return AjaxResult.error("微信用户注册失败：" + e.getMessage());
        }
    }

    /**
     * 通过微信OpenID获取用户信息
     * @param openid 微信OpenID
     * @return 用户信息
     */
    @GetMapping("/user/{openid}")
    public AjaxResult getUserByWechatOpenid(@PathVariable String openid) {
        try {
            WechatLoginResponseDTO response = wechatLoginService.getUserByWechatOpenid(openid);
            if (response == null) {
                return AjaxResult.error("用户不存在");
            }
            return AjaxResult.success("获取用户信息成功", response);
        } catch (Exception e) {
            return AjaxResult.error("获取用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 通过用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/info")
    public AjaxResult getUserInfo(@RequestParam Long userId) {
        try {
            WechatLoginResponseDTO response = wechatLoginService.getUserInfo(userId);
            if (response == null) {
                return AjaxResult.error("用户不存在");
            }
            return AjaxResult.success("获取用户信息成功", response);
        } catch (Exception e) {
            return AjaxResult.error("获取用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 绑定用户手机号
     * @param userId 用户ID
     * @param phoneNumber 手机号
     * @return 绑定结果
     */
    @PostMapping("/bind-phone")
    public AjaxResult bindUserPhone(@RequestParam Long userId, @RequestParam String phoneNumber) {
        try {
            // 参数验证
            if (userId == null) {
                return AjaxResult.error("用户ID不能为空");
            }
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                return AjaxResult.error("手机号不能为空");
            }
            // 简单的手机号格式验证
            if (!phoneNumber.matches("^1[3-9]\\d{9}$")) {
                return AjaxResult.error("手机号格式不正确");
            }
            
            boolean result = wechatLoginService.bindUserPhone(userId, phoneNumber);
            if (result) {
                return AjaxResult.success("绑定手机号成功");
            } else {
                return AjaxResult.error("绑定手机号失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("绑定手机号失败：" + e.getMessage());
        }
    }
}