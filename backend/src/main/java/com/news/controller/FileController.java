package com.news.controller;

import com.news.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin
public class FileController {
    
    @Value("${news.upload.image-path}")
    private String imagePath;
    
    @Value("${news.upload.file-path}")
    private String filePath;
    
    /**
     * 获取文件存储的绝对路径
     * 支持绝对路径配置（开发和生产环境共享）和相对路径配置（兼容旧版本）
     */
    private String getAbsolutePath(String configuredPath) {
        String separator = System.getProperty("file.separator");
        String absolutePath;
        

        boolean isAbsolutePath = configuredPath.length() >= 2 && 
            (configuredPath.charAt(1) == ':' || configuredPath.startsWith("/"));
        
        if (isAbsolutePath) {
            // 配置已经是绝对路径，直接使用（开发和生产环境共享）
            absolutePath = configuredPath.replace("/", separator);
        } else {
            // 配置是相对路径，需要动态计算（兼容旧版本）
            String basePath = null;
            
            try {
                // 方法1：尝试获取jar包所在目录（生产环境）
                java.net.URL location = this.getClass().getProtectionDomain().getCodeSource().getLocation();
                String jarPath = location.getPath();
                
                // 处理URL编码（Windows路径可能包含%20等）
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
                    // jar包模式：使用jar包所在目录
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
            absolutePath = basePath + separator + configuredPath.replace("/", separator);
        }
        
        // 确保目录存在
        File dir = new File(absolutePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        return absolutePath;
    }
    
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            
            // 获取绝对路径
            String absoluteImagePath = getAbsolutePath(imagePath);
            
            // 创建目录
            File dir = new File(absoluteImagePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String separator = System.getProperty("file.separator");
            File dateDirFile = new File(absoluteImagePath + separator + dateDir.replace("/", separator));
            if (!dateDirFile.exists()) {
                dateDirFile.mkdirs();
            }
            
            // 保存文件
            Path path = Paths.get(absoluteImagePath + separator + dateDir.replace("/", separator) + separator + filename);
            Files.write(path, file.getBytes());
            
            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/images/" + dateDir + "/" + filename);
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/file")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            
            // 获取绝对路径
            String absoluteFilePath = getAbsolutePath(filePath);
            
            // 创建目录
            File dir = new File(absoluteFilePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String separator = System.getProperty("file.separator");
            File dateDirFile = new File(absoluteFilePath + separator + dateDir.replace("/", separator));
            if (!dateDirFile.exists()) {
                dateDirFile.mkdirs();
            }
            
            // 保存文件
            Path path = Paths.get(absoluteFilePath + separator + dateDir.replace("/", separator) + separator + filename);
            Files.write(path, file.getBytes());
            
            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/files/" + dateDir + "/" + filename);
            result.put("filename", originalFilename);
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传用户头像
     */
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            
            // 验证文件类型（只允许图片）
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                return Result.error("文件格式不正确");
            }
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)")) {
                return Result.error("只支持 JPG、PNG、GIF、WEBP 格式的图片");
            }
            
            // 验证文件大小（限制5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("头像大小不能超过 5MB");
            }
            
            // 获取绝对路径（使用图片路径）
            String absoluteImagePath = getAbsolutePath(imagePath);
            
            // 创建目录
            File dir = new File(absoluteImagePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成文件名（使用avatar前缀区分）
            String filename = "avatar_" + UUID.randomUUID().toString() + extension;
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String separator = System.getProperty("file.separator");
            File dateDirFile = new File(absoluteImagePath + separator + dateDir.replace("/", separator));
            if (!dateDirFile.exists()) {
                dateDirFile.mkdirs();
            }
            
            // 保存文件
            Path path = Paths.get(absoluteImagePath + separator + dateDir.replace("/", separator) + separator + filename);
            Files.write(path, file.getBytes());
            
            // 调试：输出上传信息
            System.out.println("[上传头像] 文件保存成功: " + path.toString());
            System.out.println("[上传头像] 文件大小: " + file.getSize() + " bytes");
            
            Map<String, String> result = new HashMap<>();
            String avatarUrl = "/uploads/images/" + dateDir + "/" + filename;
            result.put("url", avatarUrl);
            System.out.println("[上传头像] 返回URL: " + avatarUrl);
            return Result.success(result);
        } catch (IOException e) {
            System.out.println("[上传头像] 上传失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 预览文件（图片或附件）- 在浏览器中直接显示
     */
    @GetMapping("/preview/**")
    public void previewFile(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取请求路径
            String requestPath = request.getRequestURI();
            System.out.println("[预览] 原始请求路径: " + requestPath);
            
            // 移除 /api/upload/preview 前缀
            String relativePath = requestPath.replace("/api/upload/preview", "");
            System.out.println("[预览] 移除前缀后: " + relativePath);
            
            // 判断是图片还是附件
            String fullPath;
            String contentType = "application/octet-stream";
            
            if (relativePath.startsWith("/uploads/images/")) {
                String pathAfterPrefix = relativePath.replace("/uploads/images/", "");
                System.out.println("[预览] 图片路径后缀: " + pathAfterPrefix);
                String imageBasePath = getAbsolutePath(imagePath);
                System.out.println("[预览] 图片基础路径: " + imageBasePath);
                fullPath = imageBasePath + System.getProperty("file.separator") + pathAfterPrefix.replace("/", System.getProperty("file.separator"));
                System.out.println("[预览] 完整文件路径: " + fullPath);
                // 根据文件扩展名设置Content-Type
                String extension = pathAfterPrefix.substring(pathAfterPrefix.lastIndexOf(".") + 1).toLowerCase();
                switch (extension) {
                    case "jpg":
                    case "jpeg":
                        contentType = "image/jpeg";
                        break;
                    case "png":
                        contentType = "image/png";
                        break;
                    case "gif":
                        contentType = "image/gif";
                        break;
                    case "webp":
                        contentType = "image/webp";
                        break;
                    default:
                        contentType = "image/jpeg";
                }
            } else if (relativePath.startsWith("/uploads/files/")) {
                String pathAfterPrefix = relativePath.replace("/uploads/files/", "");
                fullPath = getAbsolutePath(this.filePath) + System.getProperty("file.separator") + pathAfterPrefix.replace("/", System.getProperty("file.separator"));
                // 根据文件扩展名设置Content-Type
                String extension = pathAfterPrefix.substring(pathAfterPrefix.lastIndexOf(".") + 1).toLowerCase();
                switch (extension) {
                    case "pdf":
                        contentType = "application/pdf";
                        break;
                    case "txt":
                        contentType = "text/plain; charset=UTF-8";
                        break;
                    case "doc":
                        contentType = "application/msword";
                        break;
                    case "docx":
                        contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                        break;
                    case "xls":
                        contentType = "application/vnd.ms-excel";
                        break;
                    case "xlsx":
                        contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                        break;
                    default:
                        contentType = "application/octet-stream";
                }
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // 读取文件
            File file = new File(fullPath);
            System.out.println("[预览] 检查文件是否存在: " + fullPath);
            System.out.println("[预览] 文件存在: " + file.exists());
            if (file.exists()) {
                System.out.println("[预览] 是文件: " + file.isFile());
                System.out.println("[预览] 文件大小: " + file.length() + " bytes");
            }
            if (!file.exists() || !file.isFile()) {
                System.out.println("[预览] 文件不存在或不是文件，尝试向后兼容...");
                // 向后兼容：如果新路径不存在，尝试检查旧路径（仅对图片，包括头像）
                if (relativePath.startsWith("/uploads/images/")) {
                    String pathAfterPrefix = relativePath.replace("/uploads/images/", "");
                    System.out.println("[预览] 尝试旧路径，路径后缀: " + pathAfterPrefix);
                    String oldBasePath = null;
                    
                    try {
                        // 尝试获取项目根目录（开发环境）或jar包所在目录（生产环境）
                        java.net.URL location = this.getClass().getProtectionDomain().getCodeSource().getLocation();
                        String jarPath = location.getPath();
                        
                        if (jarPath.contains("%")) {
                            jarPath = URLDecoder.decode(jarPath, "UTF-8");
                        }
                        
                        if (jarPath.startsWith("/") && System.getProperty("os.name").toLowerCase().contains("win")) {
                            if (jarPath.length() > 1 && jarPath.charAt(1) == ':') {
                                jarPath = jarPath.substring(1);
                            }
                        }
                        
                        File jarFile = new File(jarPath);
                        if (jarPath.endsWith(".jar") && jarFile.exists()) {
                            oldBasePath = jarFile.getParent();
                        } else {
                            oldBasePath = System.getProperty("user.dir");
                        }
                        
                        // 尝试旧路径：news-backend/upload/images/
                        String oldPath = oldBasePath + System.getProperty("file.separator") + 
                                       "news-backend" + System.getProperty("file.separator") + 
                                       "upload" + System.getProperty("file.separator") + 
                                       "images" + System.getProperty("file.separator") + 
                                       pathAfterPrefix.replace("/", System.getProperty("file.separator"));
                        File oldFile = new File(oldPath);
                        if (oldFile.exists() && oldFile.isFile()) {
                            System.out.println("[预览] 使用旧路径: " + oldPath);
                            file = oldFile;
                            fullPath = oldPath;
                        } else {
                            // 调试：输出文件路径信息
                            System.out.println("[预览] 文件不存在: " + fullPath);
                            System.out.println("[预览] 请求路径: " + requestPath);
                            System.out.println("[预览] 相对路径: " + relativePath);
                            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                            return;
                        }
                    } catch (Exception e) {
                        // 调试：输出文件路径信息
                        System.out.println("[预览] 文件不存在: " + fullPath);
                        System.out.println("[预览] 请求路径: " + requestPath);
                        System.out.println("[预览] 相对路径: " + relativePath);
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                } else {
                    // 调试：输出文件路径信息
                    System.out.println("[预览] 文件不存在: " + fullPath);
                    System.out.println("[预览] 请求路径: " + requestPath);
                    System.out.println("[预览] 相对路径: " + relativePath);
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            
            // 调试：输出文件信息（仅对头像文件）
            if (fullPath.contains("avatar_")) {
                System.out.println("[预览] 头像文件: " + fullPath);
                System.out.println("[预览] 文件大小: " + file.length() + " bytes");
            }
            
            // 设置响应头 - 预览模式，不下载
            response.setContentType(contentType);
            response.setContentLengthLong(file.length());
            // 不设置Content-Disposition，让浏览器直接显示而不是下载
            
            // 设置CORS头（允许跨域访问图片）
            response.setHeader("Access-Control-Allow-Origin", "*");
            response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "*");
            
            // 写入响应流
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            System.out.println("[预览] 发生异常: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 下载文件（图片或附件）
     */
    @GetMapping("/download/**")
    public void downloadFile(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取请求路径
            String requestPath = request.getRequestURI();
            
            // 移除 /api/upload/download 前缀
            String relativePath = requestPath.replace("/api/upload/download", "");
            
            // 判断是图片还是附件
            String fullPath;
            String separator = System.getProperty("file.separator");
            if (relativePath.startsWith("/uploads/images/")) {
                // 移除 /uploads/images/ 前缀，得到日期目录和文件名
                String pathAfterPrefix = relativePath.replace("/uploads/images/", "");
                String imageBasePath = getAbsolutePath(imagePath);
                fullPath = imageBasePath + separator + pathAfterPrefix.replace("/", separator);
            } else if (relativePath.startsWith("/uploads/files/")) {
                // 移除 /uploads/files/ 前缀，得到日期目录和文件名
                String pathAfterPrefix = relativePath.replace("/uploads/files/", "");
                String fileBasePath = getAbsolutePath(this.filePath);
                fullPath = fileBasePath + separator + pathAfterPrefix.replace("/", separator);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // 读取文件
            File file = new File(fullPath);
            if (!file.exists() || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // 设置响应头
            String filename = file.getName();
            String encodedFilename = java.net.URLEncoder.encode(filename, "UTF-8")
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFilename);
            response.setContentType("application/octet-stream");
            response.setContentLengthLong(file.length());
            
            // 写入响应流
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            System.out.println("[下载] 发生异常: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

