package com.news.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.net.URLDecoder;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${news.upload.path}")
    private String uploadPath;
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 静态资源映射 - 用于直接访问上传的文件
        String separator = System.getProperty("file.separator");
        String absolutePath;
        
        // 判断配置的路径是否是绝对路径（Windows: C:\ 或 D:\，Linux/Mac: /开头）
        boolean isAbsolutePath = uploadPath.length() >= 2 && 
            (uploadPath.charAt(1) == ':' || uploadPath.startsWith("/"));
        
        if (isAbsolutePath) {
            // 配置已经是绝对路径，直接使用
            absolutePath = uploadPath.replace("/", separator);
        } else {
            // 配置是相对路径，需要动态计算
            String basePath = null;
            
            // 方法1：尝试获取jar包所在目录（生产环境）
            try {
                java.net.URL location = this.getClass().getProtectionDomain().getCodeSource().getLocation();
                String jarPath = location.getPath();
                
                // 处理URL编码
                if (jarPath.contains("%")) {
                    jarPath = URLDecoder.decode(jarPath, "UTF-8");
                }
                
                // Windows下可能以/开头，需要去掉
                if (jarPath.startsWith("/") && System.getProperty("os.name").toLowerCase().contains("win")) {
                    if (jarPath.length() > 1 && jarPath.charAt(1) == ':') {
                        jarPath = jarPath.substring(1);
                    }
                }
                
                File jarFile = new File(jarPath);
                if (jarPath.endsWith(".jar") && jarFile.exists()) {
                    basePath = jarFile.getParent();
                }
            } catch (Exception e) {
                // 忽略异常，继续尝试其他方法
            }
            
            // 方法2：如果jar包路径获取失败，使用项目根目录（开发环境）
            if (basePath == null || basePath.isEmpty()) {
                basePath = System.getProperty("user.dir");
            }
            
            // 构建完整路径
            absolutePath = basePath + separator + uploadPath.replace("/", separator);
        }
        
        // 确保路径以分隔符结尾
        if (!absolutePath.endsWith(separator)) {
            absolutePath += separator;
        }
        
        // 确保目录存在
        File uploadDir = new File(absolutePath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absolutePath);
    }
}

