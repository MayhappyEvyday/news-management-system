package com.news.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;

/**
 * 面向切面日志记录
 */
@Aspect
@Component
public class LogAspect {

    /**
     * Controller层的切入点
     * 拦截所有controller包下的方法
     */
    @Pointcut("execution(* com.news.controller..*(..))")
    public void controllerLog() {
    }

    /**
     * Service层的切入点
     * 拦截所有service包下的方法
     */
    @Pointcut("execution(* com.news.service..*(..))")
    public void serviceLog() {
    }

    /**
     * Controller层方法执行前的日志记录
     */
    @Before("controllerLog()")
    public void doControllerBefore(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            
            System.out.println("===========================================");
            System.out.println("【Controller Before Aspect】");
            System.out.println("请求时间: " + new Date());
            System.out.println("请求URL: " + request.getRequestURL().toString());
            System.out.println("请求方法: " + request.getMethod());
            System.out.println("请求IP: " + getIpAddress(request));
            System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
            System.out.println("方法名: " + joinPoint.getSignature().getName());
            System.out.println("参数: " + Arrays.toString(joinPoint.getArgs()));
            System.out.println("===========================================");
        } else {
            System.out.println("===========================================");
            System.out.println("【Controller Before Aspect】");
            System.out.println("请求时间: " + new Date());
            System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
            System.out.println("方法名: " + joinPoint.getSignature().getName());
            System.out.println("参数: " + Arrays.toString(joinPoint.getArgs()));
            System.out.println("===========================================");
        }
    }

    /**
     * Controller层方法执行后的日志记录
     */
    @After("controllerLog()")
    public void doControllerAfter(JoinPoint joinPoint) {
        System.out.println("===========================================");
        System.out.println("【Controller After Aspect】");
        System.out.println("完成时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        System.out.println("===========================================");
    }

    /**
     * Controller层方法执行后返回结果的日志记录
     */
    @AfterReturning(pointcut = "controllerLog()", returning = "result")
    public void doControllerAfterReturning(JoinPoint joinPoint, Object result) {
        System.out.println("===========================================");
        System.out.println("【Controller AfterReturning Aspect】");
        System.out.println("完成时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        if (result != null) {
            // 如果返回值太大，只显示部分信息
            String resultStr = result.toString();
            if (resultStr.length() > 500) {
                resultStr = resultStr.substring(0, 500) + "...(已截断)";
            }
            System.out.println("返回值: " + resultStr);
        } else {
            System.out.println("返回值: null");
        }
        System.out.println("===========================================");
    }

    /**
     * Controller层方法抛出异常时的日志记录
     */
    @AfterThrowing(pointcut = "controllerLog()", throwing = "exception")
    public void doControllerAfterThrowing(JoinPoint joinPoint, Exception exception) {
        System.out.println("===========================================");
        System.out.println("【Controller AfterThrowing Aspect】");
        System.out.println("异常时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        System.out.println("异常类型: " + exception.getClass().getName());
        System.out.println("异常信息: " + exception.getMessage());
        System.out.println("异常堆栈: ");
        exception.printStackTrace();
        System.out.println("===========================================");
    }

    /**
     * Controller层方法执行时间统计（环绕通知）
     */
    @Around("controllerLog()")
    public Object doControllerAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;
            
            System.out.println("===========================================");
            System.out.println("【Controller Around Aspect - 执行时间统计】");
            System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
            System.out.println("方法名: " + joinPoint.getSignature().getName());
            System.out.println("执行时间: " + executeTime + "ms");
            System.out.println("===========================================");
            
            return result;
        } catch (Throwable e) {
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;
            
            System.out.println("===========================================");
            System.out.println("【Controller Around Aspect - 异常执行时间统计】");
            System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
            System.out.println("方法名: " + joinPoint.getSignature().getName());
            System.out.println("执行时间: " + executeTime + "ms (异常中断)");
            System.out.println("===========================================");
            
            throw e;
        }
    }

    /**
     * Service层方法执行前的日志记录
     */
    @Before("serviceLog()")
    public void doServiceBefore(JoinPoint joinPoint) {
        System.out.println("===========================================");
        System.out.println("【Service Before Aspect】");
        System.out.println("请求时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        System.out.println("参数: " + Arrays.toString(joinPoint.getArgs()));
        System.out.println("===========================================");
    }

    /**
     * Service层方法执行后的日志记录
     */
    @After("serviceLog()")
    public void doServiceAfter(JoinPoint joinPoint) {
        System.out.println("===========================================");
        System.out.println("【Service After Aspect】");
        System.out.println("完成时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        System.out.println("===========================================");
    }

    /**
     * Service层方法执行后返回结果的日志记录
     */
    @AfterReturning(pointcut = "serviceLog()", returning = "result")
    public void doServiceAfterReturning(JoinPoint joinPoint, Object result) {
        System.out.println("===========================================");
        System.out.println("【Service AfterReturning Aspect】");
        System.out.println("完成时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        if (result != null) {
            String resultStr = result.toString();
            if (resultStr.length() > 500) {
                resultStr = resultStr.substring(0, 500) + "...(已截断)";
            }
            System.out.println("返回值: " + resultStr);
        } else {
            System.out.println("返回值: null");
        }
        System.out.println("===========================================");
    }

    /**
     * Service层方法抛出异常时的日志记录
     */
    @AfterThrowing(pointcut = "serviceLog()", throwing = "exception")
    public void doServiceAfterThrowing(JoinPoint joinPoint, Exception exception) {
        System.out.println("===========================================");
        System.out.println("【Service AfterThrowing Aspect】");
        System.out.println("异常时间: " + new Date());
        System.out.println("类名: " + joinPoint.getTarget().getClass().getName());
        System.out.println("方法名: " + joinPoint.getSignature().getName());
        System.out.println("异常类型: " + exception.getClass().getName());
        System.out.println("异常信息: " + exception.getMessage());
        System.out.println("异常堆栈: ");
        exception.printStackTrace();
        System.out.println("===========================================");
    }

    /**
     * 获取客户端IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}

