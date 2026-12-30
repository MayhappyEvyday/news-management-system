package com.news.controller;

import com.news.common.Result;
import com.news.entity.OperationLog;
import com.news.entity.User;
import com.news.service.OperationLogService;
import com.news.service.UserService;
import com.news.util.CaptchaUtil;
import com.news.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private OperationLogService operationLogService;
    
    @PostMapping("/getVerifyCode")
    public Result<Map<String, String>> getVerifyCode(@RequestParam(required = false) String loginCode) {
        CaptchaUtil.CaptchaResult captcha = CaptchaUtil.generateCaptcha();
        String key = UUID.randomUUID().toString();
        
        // 存储验证码到Redis，5分钟过期
        redisTemplate.opsForValue().set("captcha:" + key, captcha.getCode(), 5, TimeUnit.MINUTES);
        
        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", key);
        result.put("captchaImage", captcha.getImage());
        return Result.success(result);
    }
    
    @PostMapping("/loginCheck")
    public Result<Map<String, Object>> login(@RequestParam String loginAccount,
                                              @RequestParam String password,
                                              @RequestParam String captcha,
                                              @RequestParam String captchaKey,
                                              @RequestParam(required = false, defaultValue = "false") boolean rememberMe) {
        long startTime = System.currentTimeMillis();
        OperationLog log = new OperationLog();
        log.setOperationType("login");
        log.setOperationModule("auth");
        log.setOperationDesc("用户登录");
        
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
            
            if (request != null) {
                log.setRequestMethod(request.getMethod());
                log.setRequestUrl(request.getRequestURL().toString());
                log.setIpAddress(getIpAddress(request));
            }
            
            User user = userService.login(loginAccount, password, captcha, captchaKey, rememberMe);
            String token = jwtUtil.generateToken(user.getId(), user.getLoginAccount(), user.getRole(), rememberMe);
            
            // 设置用户信息
            log.setUserId(user.getId());
            log.setUserName(user.getUserName());
            log.setUserRole(user.getRole());
            log.setStatus("success");
            log.setExecuteTime(System.currentTimeMillis() - startTime);
            log.setCreateTime(LocalDateTime.now());
            
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", user);
            
            // 保存日志
            try {
                operationLogService.saveLog(log);
            } catch (Exception e) {
                // 日志保存失败不影响登录
                System.err.println("操作日志保存失败: " + e.getMessage());
            }
            
            return Result.success("登录成功", result);
        } catch (Exception e) {
            // 记录失败日志
            log.setStatus("fail");
            log.setErrorMessage(e.getMessage());
            log.setExecuteTime(System.currentTimeMillis() - startTime);
            log.setCreateTime(LocalDateTime.now());
            try {
                operationLogService.saveLog(log);
            } catch (Exception ex) {
                // 忽略日志保存失败
            }
            return Result.error(e.getMessage());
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
    
    /**
     * 验证Token状态
     * 前端可以调用此接口检查token是否有效
     * 总是返回200，通过status字段表示token是否有效
     */
    @GetMapping("/checkToken")
    public Result<Map<String, Object>> checkToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取Token
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }
        
        // 验证Token
        if (token != null && jwtUtil.validateToken(token)) {
            result.put("status", "ok");
            result.put("valid", true);
            result.put("message", "Token验证成功");
            
            // 返回用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", userId);
            userInfo.put("username", username);
            userInfo.put("role", role);
            result.put("user", userInfo);
            
            return Result.success("Token有效", result);
        } else {
            result.put("status", "invalid");
            result.put("valid", false);
            result.put("message", "Token无效或已过期");
            // 即使token无效，也返回200，但status是invalid
            return Result.success("Token验证完成", result);
        }
    }
}

