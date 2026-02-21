package com.my.campussharing.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解
 * @author 20225080902007
 * @description 用于标识接口所需的角色权限
 * @createDate 2025-11-06 16:39:33
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    /**
     * 所需的角色ID
     * @return 角色ID数组
     */
    int[] value() default {};
    
    /**
     * 角色名称
     * @return 角色名称
     */
    String name() default "";
    
    /**
     * 权限描述
     * @return 权限描述
     */
    String desc() default "";
}