package com.news.interceptor;

import com.news.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求直接放行
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        String path = request.getRequestURI();
        
        // GET /api/news/list 用于前端首页，不需要登录
        if ("GET".equals(request.getMethod()) && "/api/news/list".equals(path)) {
            return true;
        }
        
        // GET /api/news/detail/** 新闻详情页，不需要登录
        if ("GET".equals(request.getMethod()) && path.startsWith("/api/news/detail/")) {
            return true;
        }
        
        // GET /api/news/category/** 分类新闻列表，不需要登录
        if ("GET".equals(request.getMethod()) && path.startsWith("/api/news/category/")) {
            return true;
        }
        
        // 文件预览和下载接口，不需要登录
        if (path.startsWith("/api/upload/preview/") || path.startsWith("/api/upload/download/")) {
            return true;
        }
        
        // 获取Token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证Token
        if (token != null && jwtUtil.validateToken(token)) {
            // 将用户信息存入Request
            request.setAttribute("userId", jwtUtil.getUserIdFromToken(token));
            request.setAttribute("username", jwtUtil.getUsernameFromToken(token));
            request.setAttribute("role", jwtUtil.getRoleFromToken(token));
            return true;
        }
        
        // Token无效，返回401
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"未登录或Token已过期\"}");
        return false;
    }
}

