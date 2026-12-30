package com.news.config;

import com.news.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtInterceptor jwtInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/loginCheck",
                        "/api/getVerifyCode",
                        "/api/checkToken",  // Token验证接口，不需要登录（但需要token才能验证）
                        "/api/news/list",  // GET请求获取已发布新闻列表（首页），不需要登录
                        "/api/news/detail/**",  // 新闻详情页，不需要登录
                        "/api/news/category/**",  // 分类新闻列表，不需要登录
                        "/api/upload/download/**",  // 文件下载，不需要登录（新闻详情页是公开的）
                        "/api/upload/preview/**"  // 文件预览，不需要登录
                );
        // 注意：POST /api/news/list 需要登录（后台管理）
        // GET /api/news/list 不需要登录（前端首页），但需要在拦截器中特殊处理
    }
}

