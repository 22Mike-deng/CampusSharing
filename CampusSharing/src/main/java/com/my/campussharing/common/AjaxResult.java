package com.my.campussharing.common;

/**
 * 统一响应结果类
 * @author 20225080902007
 * @description 统一响应结果类，用于封装API接口返回结果
 * @createDate 2025-11-06 16:39:33
 */
public class AjaxResult {
    
    /**
     * 状态码
     */
    private Integer code;
    
    /**
     * 返回消息
     */
    private String message;
    
    /**
     * 返回数据
     */
    private Object data;
    
    /**
     * 成功状态码
     */
    public static final int SUCCESS_CODE = 200;
    
    /**
     * 失败状态码
     */
    public static final int ERROR_CODE = 500;
    
    /**
     * 未授权状态码
     */
    public static final int UNAUTHORIZED_CODE = 401;
    
    /**
     * 禁止访问状态码
     */
    public static final int FORBIDDEN_CODE = 403;
    
    /**
     * 私有构造方法
     */
    private AjaxResult() {}
    
    /**
     * 私有构造方法
     * @param code 状态码
     * @param message 消息
     * @param data 数据
     */
    private AjaxResult(Integer code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    
    /**
     * 返回成功结果
     * @return AjaxResult
     */
    public static AjaxResult success() {
        return new AjaxResult(SUCCESS_CODE, "操作成功", null);
    }
    
    /**
     * 返回成功结果
     * @param data 数据
     * @return AjaxResult
     */
    public static AjaxResult success(Object data) {
        return new AjaxResult(SUCCESS_CODE, "操作成功", data);
    }
    
    /**
     * 返回成功结果
     * @param message 消息
     * @param data 数据
     * @return AjaxResult
     */
    public static AjaxResult success(String message, Object data) {
        return new AjaxResult(SUCCESS_CODE, message, data);
    }
    
    /**
     * 返回失败结果
     * @return AjaxResult
     */
    public static AjaxResult error() {
        return new AjaxResult(ERROR_CODE, "操作失败", null);
    }
    
    /**
     * 返回失败结果
     * @param message 消息
     * @return AjaxResult
     */
    public static AjaxResult error(String message) {
        return new AjaxResult(ERROR_CODE, message, null);
    }
    
    /**
     * 返回失败结果
     * @param code 状态码
     * @param message 消息
     * @return AjaxResult
     */
    public static AjaxResult error(Integer code, String message) {
        return new AjaxResult(code, message, null);
    }
    
    /**
     * 返回失败结果
     * @param code 状态码
     * @param message 消息
     * @param data 数据
     * @return AjaxResult
     */
    public static AjaxResult error(Integer code, String message, Object data) {
        return new AjaxResult(code, message, data);
    }
    
    /**
     * 返回未授权结果
     * @param message 消息
     * @return AjaxResult
     */
    public static AjaxResult unauthorized(String message) {
        return new AjaxResult(UNAUTHORIZED_CODE, message, null);
    }
    
    /**
     * 返回禁止访问结果
     * @param message 消息
     * @return AjaxResult
     */
    public static AjaxResult forbidden(String message) {
        return new AjaxResult(FORBIDDEN_CODE, message, null);
    }
    
    public Integer getCode() {
        return code;
    }
    
    public void setCode(Integer code) {
        this.code = code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Object getData() {
        return data;
    }
    
    public void setData(Object data) {
        this.data = data;
    }
}