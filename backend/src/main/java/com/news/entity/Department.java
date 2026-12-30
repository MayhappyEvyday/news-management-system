package com.news.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("department")
public class Department {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;           // 部门名称
    private String description;    // 部门描述
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}

