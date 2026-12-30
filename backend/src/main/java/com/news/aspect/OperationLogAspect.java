package com.news.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.news.annotation.OperationLogAnnotation;
import com.news.entity.OperationLog;
import com.news.entity.User;
import com.news.mapper.UserMapper;
import com.news.service.OperationLogService;
import com.news.util.RequestUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 操作日志切面
 * 记录关键操作到数据库
 */
@Aspect
@Component
public class OperationLogAspect {
    
    @Autowired
    private OperationLogService operationLogService;
    
    @Autowired
    private UserMapper userMapper;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Around("@annotation(com.news.annotation.OperationLogAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        OperationLog log = new OperationLog();
        String status = "success";
        String errorMessage = null;
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
            
            // 获取方法注解
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            OperationLogAnnotation annotation = method.getAnnotation(OperationLogAnnotation.class);
            
            // 获取用户信息
            Long userId = request != null ? RequestUtil.getUserId(request) : null;
            String role = request != null ? RequestUtil.getRole(request) : null;
            String userName = "未知用户";
            
            if (userId != null) {
                User user = userMapper.selectById(userId);
                if (user != null) {
                    userName = user.getUserName();
                    if (role == null) {
                        role = user.getRole();
                    }
                }
            }
            
            // 设置日志基本信息
            log.setUserId(userId);
            log.setUserName(userName);
            log.setUserRole(role != null ? role : "unknown");
            log.setOperationType(annotation.operationType());
            log.setOperationModule(annotation.operationModule());
            log.setOperationDesc(annotation.operationDesc());
            
            // 设置请求信息
            if (request != null) {
                log.setRequestMethod(request.getMethod());
                log.setRequestUrl(request.getRequestURL().toString());
                log.setIpAddress(getIpAddress(request));
                
                // 设置请求参数（简化处理，避免敏感信息）
                try {
                    Object[] args = joinPoint.getArgs();
                    if (args != null && args.length > 0) {
                        // 过滤掉HttpServletRequest等对象
                        Object[] filteredArgs = Arrays.stream(args)
                                .filter(arg -> !(arg instanceof HttpServletRequest))
                                .toArray();
                        if (filteredArgs.length > 0) {
                            String params = objectMapper.writeValueAsString(filteredArgs);
                            // 限制参数长度
                            if (params.length() > 1000) {
                                params = params.substring(0, 1000) + "...";
                            }
                            log.setRequestParams(params);
                        }
                    }
                } catch (Exception e) {
                    // 参数序列化失败，忽略
                }
            }
            
            // 执行目标方法
            Object result = joinPoint.proceed();
            
            // 计算执行时间
            long executeTime = System.currentTimeMillis() - startTime;
            log.setExecuteTime(executeTime);
            log.setStatus(status);
            
            return result;
            
        } catch (Throwable e) {
            // 记录异常信息
            status = "fail";
            errorMessage = e.getMessage();
            long executeTime = System.currentTimeMillis() - startTime;
            log.setExecuteTime(executeTime);
            log.setStatus(status);
            log.setErrorMessage(errorMessage);
            
            throw e;
        } finally {
            // 异步保存日志（避免影响主流程）
            try {
                operationLogService.saveLog(log);
            } catch (Exception e) {
                // 日志保存失败不影响主流程
                System.err.println("操作日志保存失败: " + e.getMessage());
            }
        }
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

