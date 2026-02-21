package com.my.campussharing.exception;

import com.my.campussharing.common.AjaxResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * @author 20225080902007
 * @description 全局异常处理器，用于统一处理各种异常
 * @createDate 2025-11-06 16:39:33
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 处理运行时异常
     * @param e 异常对象
     * @return 统一响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    public AjaxResult handleRuntimeException(RuntimeException e) {
        logger.error("运行时异常：", e);
        return AjaxResult.error(e.getMessage());
    }
    
    /**
     * 处理其他异常
     * @param e 异常对象
     * @return 统一响应结果
     */
    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e) {
        logger.error("系统异常：", e);
        return AjaxResult.error("系统异常：" + e.getMessage());
    }
}