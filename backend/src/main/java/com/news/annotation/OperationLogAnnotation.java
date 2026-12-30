package com.news.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLogAnnotation {
    /**
     * 操作类型
     */
    String operationType();
    
    /**
     * 操作模块
     */
    String operationModule();
    
    /**
     * 操作描述
     */
    String operationDesc() default "";
}

