package com.news.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String loginAccount;  // 登录账号
    private String password;       // 密码（加密后）
    private String userName;       // 用户姓名
    private String phone;          // 手机号码
    private String email;          // 电子邮箱
    private String avatar;         // 头像路径
    private String role;           // 角色：admin-管理员, reporter-记者
    private Long departmentId;     // 部门ID
    private Integer status;        // 状态：0-禁用，1-启用
    private Integer loginFailCount; // 登录失败次数
    private LocalDateTime lockTime; // 锁定时间
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;       // 逻辑删除：0-未删除，1-已删除
}

