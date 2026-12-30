package com.news.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.news.annotation.OperationLogAnnotation;
import com.news.common.PageResult;
import com.news.common.Result;
import com.news.entity.User;
import com.news.service.UserService;
import com.news.util.ExcelUtil;
import com.news.util.RequestUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/list")
    public Result<PageResult<User>> getUserList(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size,
                                                @RequestParam(required = false) String keyword) {
        // 参数验证和转换
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100; // 限制最大每页数量
        }
        
        IPage<User> pageResult = userService.getUserList(page, size, keyword);
        PageResult<User> result = new PageResult<>(pageResult.getTotal(), pageResult.getRecords());
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }
    
    @PostMapping("/add")
    @OperationLogAnnotation(operationType = "add", operationModule = "user", operationDesc = "新增用户")
    public Result<Void> addUser(@RequestBody User user) {
        try {
            userService.addUser(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    @OperationLogAnnotation(operationType = "update", operationModule = "user", operationDesc = "更新用户")
    public Result<Void> updateUser(@RequestBody User user, HttpServletRequest request) {
        try {
            String role = RequestUtil.getRole(request);
            Long userId = RequestUtil.getUserId(request);
            
            // 记者只能修改自己的信息
            if ("reporter".equals(role) && userId != null && !user.getId().equals(userId)) {
                return Result.error("无权限修改其他用户信息");
            }
            
            userService.updateUser(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    @OperationLogAnnotation(operationType = "delete", operationModule = "user", operationDesc = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        try {
            String role = RequestUtil.getRole(request);
            if (!"admin".equals(role)) {
                return Result.error("无权限删除用户");
            }
            userService.deleteUser(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 导出用户数据到Excel
     */
    @GetMapping("/export")
    public void exportUsers(HttpServletRequest request, HttpServletResponse response) {
        try {
            String role = RequestUtil.getRole(request);
            if (!"admin".equals(role)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            
            // 获取所有用户数据（不分页）
            List<User> users = userService.getAllUsers();
            
            // 生成文件名
            String filename = "用户数据_" + System.currentTimeMillis() + ".xlsx";
            
            // 导出Excel
            ExcelUtil.exportUsers(users, response, filename);
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 更新用户头像
     */
    @PostMapping("/updateAvatar")
    public Result<Void> updateAvatar(@RequestParam Long userId, @RequestParam String avatarUrl, HttpServletRequest request) {
        try {
            String role = RequestUtil.getRole(request);
            Long currentUserId = RequestUtil.getUserId(request);
            
            // 记者只能修改自己的头像
            if ("reporter".equals(role) && currentUserId != null && !userId.equals(currentUserId)) {
                return Result.error("无权限修改其他用户头像");
            }
            
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            user.setAvatar(avatarUrl);
            userService.updateUser(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 导入用户数据从Excel
     */
    @PostMapping("/import")
    public Result<Map<String, Object>> importUsers(@RequestParam("file") org.springframework.web.multipart.MultipartFile file, HttpServletRequest request) {
        try {
            String role = RequestUtil.getRole(request);
            if (!"admin".equals(role)) {
                return Result.error("无权限导入用户数据");
            }
            
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            
            // 验证文件格式
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.endsWith(".xlsx") && !originalFilename.endsWith(".xls")) {
                return Result.error("只支持 Excel 文件（.xlsx 或 .xls）");
            }
            
            // 导入Excel
            Map<String, Object> result = ExcelUtil.importUsers(file, userService);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("导入失败：" + e.getMessage());
        }
    }
}

