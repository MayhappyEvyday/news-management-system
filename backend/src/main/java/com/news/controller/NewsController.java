package com.news.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.news.annotation.OperationLogAnnotation;
import com.news.common.PageResult;
import com.news.common.Result;
import com.news.entity.News;
import com.news.service.NewsService;
import com.news.util.RequestUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
@CrossOrigin
public class NewsController {
    
    @Autowired
    private NewsService newsService;
    
    @PostMapping("/list")
    public Result<PageResult<News>> getNewsList(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size,
                                                @RequestParam(required = false) String category,
                                                @RequestParam(required = false) String status,
                                                HttpServletRequest request) {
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
        Long publisherId = null;
        String role = RequestUtil.getRole(request);
        Long userId = RequestUtil.getUserId(request);
        
        if ("reporter".equals(role)) {
            publisherId = userId;
        }
        
        // 处理空字符串，转换为null
        if (category != null && category.trim().isEmpty()) {
            category = null;
        }
        if (status != null && status.trim().isEmpty()) {
            status = null;
        }
        
        IPage<News> pageResult = newsService.getNewsList(page, size, category, status, publisherId);
        PageResult<News> result = new PageResult<>(pageResult.getTotal(), pageResult.getRecords());
        return Result.success(result);
    }
    
    @GetMapping("/list")
    public Result<List<News>> getPublishedNewsList(@RequestParam(required = false) String category) {
        List<News> newsList = newsService.getPublishedNewsList(category);
        return Result.success(newsList);
    }
    
    @GetMapping("/detail/{id}")
    public Result<News> getNewsDetail(@PathVariable Long id) {
        News news = newsService.getNewsById(id);
        return Result.success(news);
    }
    
    @PostMapping("/add")
    @OperationLogAnnotation(operationType = "add", operationModule = "news", operationDesc = "新增新闻")
    public Result<Void> addNews(@RequestBody News news, HttpServletRequest request) {
        try {
            Long userId = RequestUtil.getUserId(request);
            if (userId == null) {
                return Result.error("用户ID获取失败");
            }
            newsService.addNews(news, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/edit")
    @OperationLogAnnotation(operationType = "update", operationModule = "news", operationDesc = "更新新闻")
    public Result<Void> updateNews(@RequestBody News news, HttpServletRequest request) {
        try {
            Long userId = RequestUtil.getUserId(request);
            String role = RequestUtil.getRole(request);
            
            // 记者只能修改自己发布的新闻
            News oldNews = newsService.getNewsById(news.getId());
            if (oldNews == null) {
                return Result.error("新闻不存在");
            }
            if ("reporter".equals(role) && userId != null && !oldNews.getPublisherId().equals(userId)) {
                return Result.error("无权限修改此新闻");
            }
            
            // 传递角色信息，用于判断是否需要将退回状态改为草稿
            newsService.updateNews(news, role);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/submit/{id}")
    @OperationLogAnnotation(operationType = "submit", operationModule = "news", operationDesc = "提交新闻审核")
    public Result<Void> submitNews(@PathVariable Long id, HttpServletRequest request) {
        try {
            newsService.submitNews(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/publish/{id}")
    @OperationLogAnnotation(operationType = "publish", operationModule = "news", operationDesc = "发布新闻")
    public Result<Void> publishNews(@PathVariable Long id, HttpServletRequest request) {
        try {
            String role = RequestUtil.getRole(request);
            if (!"admin".equals(role)) {
                return Result.error("无权限发布新闻");
            }
            Long reviewerId = RequestUtil.getUserId(request);
            if (reviewerId == null) {
                return Result.error("用户ID获取失败");
            }
            newsService.publishNews(id, reviewerId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/reject/{id}")
    @OperationLogAnnotation(operationType = "reject", operationModule = "news", operationDesc = "退回新闻")
    public Result<Void> rejectNews(@PathVariable Long id, 
                                    @RequestParam String rejectReason,
                                    HttpServletRequest request) {
        try {
            String role = RequestUtil.getRole(request);
            if (!"admin".equals(role)) {
                return Result.error("无权限退回新闻");
            }
            Long reviewerId = RequestUtil.getUserId(request);
            if (reviewerId == null) {
                return Result.error("用户ID获取失败");
            }
            newsService.rejectNews(id, reviewerId, rejectReason);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    @OperationLogAnnotation(operationType = "delete", operationModule = "news", operationDesc = "删除新闻")
    public Result<Void> deleteNews(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = RequestUtil.getUserId(request);
            String role = RequestUtil.getRole(request);
            
            News news = newsService.getNewsById(id);
            if (news == null) {
                return Result.error("新闻不存在");
            }
            
            // 记者只能删除自己发布的新闻
            if ("reporter".equals(role) && userId != null && !news.getPublisherId().equals(userId)) {
                return Result.error("无权限删除此新闻");
            }
            
            newsService.deleteNews(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(HttpServletRequest request) {
        String role = RequestUtil.getRole(request);
        if (!"admin".equals(role)) {
            return Result.error("无权限查看统计");
        }
        Map<String, Object> statistics = newsService.getStatistics();
        return Result.success(statistics);
    }
}

