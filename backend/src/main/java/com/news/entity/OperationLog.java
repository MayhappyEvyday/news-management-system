package com.news.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;           // 操作用户ID
    private String userName;       // 操作用户姓名
    private String userRole;       // 操作用户角色：admin-管理员，reporter-记者
    private String operationType;  // 操作类型：login-登录，add-新增，update-更新，delete-删除，publish-发布，reject-退回，submit-提交等
    private String operationModule; // 操作模块：user-用户管理，news-新闻管理，auth-认证等
    private String operationDesc;  // 操作描述
    private String requestMethod;  // 请求方法：GET、POST等
    private String requestUrl;     // 请求URL
    private String requestParams;  // 请求参数
    private String ipAddress;      // IP地址
    private String status;         // 操作状态：success-成功，fail-失败
    private String errorMessage;   // 错误信息
    private Long executeTime;      // 执行时间（毫秒）
    private LocalDateTime createTime; // 创建时间
}

