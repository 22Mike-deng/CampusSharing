package com.my.campussharing.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * @author 20225080902007
 * @description 用于记录操作日志
 * @createDate 2025-11-06 16:39:33
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    /**
     * 操作类型
     * @return 操作类型
     */
    String operation() default "";
    
    /**
     * 操作描述
     * @return 操作描述
     */
    String description() default "";
    
    /**
     * 是否记录请求参数
     * @return 是否记录请求参数
     */
    boolean recordParams() default true;
    
    /**
     * 是否记录响应结果
     * @return 是否记录响应结果
     */
    boolean recordResult() default false;
}