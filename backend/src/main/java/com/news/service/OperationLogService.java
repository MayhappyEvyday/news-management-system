package com.news.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.news.entity.OperationLog;
import com.news.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OperationLogService {
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    /**
     * 保存操作日志
     */
    public void saveLog(OperationLog log) {
        if (log.getCreateTime() == null) {
            log.setCreateTime(LocalDateTime.now());
        }
        operationLogMapper.insert(log);
    }
    
    /**
     * 分页查询操作日志
     */
    public IPage<OperationLog> getLogList(Integer page, Integer size, 
                                         String keyword, String operationType, 
                                         String operationModule, String userRole,
                                         String startTime, String endTime) {
        Page<OperationLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（用户名、操作描述）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OperationLog::getUserName, keyword)
                    .or().like(OperationLog::getOperationDesc, keyword));
        }
        
        // 操作类型筛选
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        
        // 操作模块筛选
        if (operationModule != null && !operationModule.isEmpty()) {
            wrapper.eq(OperationLog::getOperationModule, operationModule);
        }
        
        // 用户角色筛选
        if (userRole != null && !userRole.isEmpty()) {
            wrapper.eq(OperationLog::getUserRole, userRole);
        }
        
        // 时间范围筛选
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(OperationLog::getCreateTime, LocalDateTime.parse(startTime));
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(OperationLog::getCreateTime, LocalDateTime.parse(endTime));
        }
        
        wrapper.orderByDesc(OperationLog::getCreateTime);
        return operationLogMapper.selectPage(pageParam, wrapper);
    }
    
    /**
     * 根据ID查询操作日志
     */
    public OperationLog getLogById(Long id) {
        return operationLogMapper.selectById(id);
    }
}

