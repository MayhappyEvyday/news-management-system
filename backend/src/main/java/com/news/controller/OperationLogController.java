package com.news.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.news.common.PageResult;
import com.news.common.Result;
import com.news.entity.OperationLog;
import com.news.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operationLog")
@CrossOrigin
public class OperationLogController {
    
    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 分页查询操作日志
     */
    @PostMapping("/list")
    public Result<PageResult<OperationLog>> getLogList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String operationModule,
            @RequestParam(required = false) String userRole,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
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
        
        IPage<OperationLog> pageResult = operationLogService.getLogList(
                page, size, keyword, operationType, operationModule, userRole, startTime, endTime);
        PageResult<OperationLog> result = new PageResult<>(pageResult.getTotal(), pageResult.getRecords());
        return Result.success(result);
    }
    
    /**
     * 根据ID查询操作日志详情
     */
    @GetMapping("/{id}")
    public Result<OperationLog> getLogById(@PathVariable Long id) {
        OperationLog log = operationLogService.getLogById(id);
        return Result.success(log);
    }
}

