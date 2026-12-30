package com.news.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.news.entity.News;
import com.news.entity.User;
import com.news.mapper.NewsMapper;
import com.news.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NewsService {
    
    @Autowired
    private NewsMapper newsMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    public IPage<News> getNewsList(Integer page, Integer size, String category, String status, Long publisherId) {
        Page<News> pageParam = new Page<>(page, size);
        // 设置是否进行count查询，默认true
        pageParam.setSearchCount(true);
        
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 注意：由于使用了@TableLogic注解，MyBatis-Plus会自动过滤deleted=1的记录，不需要手动添加
        
        // 权限过滤：优先处理publisherId
        if (publisherId != null) {
            // 记者只能看到自己的新闻（包括草稿）
            wrapper.eq(News::getPublisherId, publisherId);
            
            // 栏目过滤
            if (category != null && !category.isEmpty()) {
                wrapper.eq(News::getCategory, category);
            }
            
            // 状态过滤（记者可以选择查看特定状态的新闻）
            if (status != null && !status.isEmpty()) {
                wrapper.eq(News::getStatus, status);
            }
        } else {
            // 管理员查询模式
            // 如果明确选择了状态（包括草稿），则按选择的状态查询
            // 否则默认排除草稿状态
            if (status != null && !status.isEmpty()) {
                // 用户明确选择了状态，包括草稿也可以查看
                wrapper.eq(News::getStatus, status);
            } else {
                // 默认排除草稿状态
                wrapper.ne(News::getStatus, "draft");
            }
            
            // 栏目过滤
            if (category != null && !category.isEmpty()) {
                wrapper.eq(News::getCategory, category);
            }
        }
        
        wrapper.orderByDesc(News::getCreateTime);
        
        IPage<News> result = newsMapper.selectPage(pageParam, wrapper);
        
        return result;
    }
    
    public List<News> getPublishedNewsList(String category) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 注意：由于使用了@TableLogic注解，MyBatis-Plus会自动过滤deleted=1的记录
        wrapper.eq(News::getStatus, "published");
        if (category != null && !category.isEmpty()) {
            wrapper.eq(News::getCategory, category);
        }
        wrapper.orderByDesc(News::getPublishTime);
        return newsMapper.selectList(wrapper);
    }
    
    public News getNewsById(Long id) {
        // 使用selectById，MyBatis-Plus会自动应用@TableLogic的逻辑删除过滤
        News news = newsMapper.selectById(id);
        if (news != null) {
            // 增加浏览次数
            news.setViewCount(news.getViewCount() == null ? 1 : news.getViewCount() + 1);
            newsMapper.updateById(news);
        }
        return news;
    }
    
    public void addNews(News news, Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        news.setPublisherId(userId);
        news.setPublisherName(user.getUserName());
        news.setStatus("draft");
        news.setViewCount(0);
        news.setCreateTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());
        news.setDeleted(0);
        int result = newsMapper.insert(news);
        if (result == 0) {
            throw new RuntimeException("新闻保存失败");
        }
    }
    
    public void updateNews(News news, String role) {
        // 如果新闻是被退回状态，且是记者在编辑，则自动将状态改为草稿
        // 注意：使用selectById而不是getNewsById，避免增加浏览次数
        News oldNews = newsMapper.selectById(news.getId());
        if (oldNews != null && "rejected".equals(oldNews.getStatus()) && "reporter".equals(role)) {
            news.setStatus("draft");
            // 清空退回原因，因为已经重新编辑
            news.setRejectReason(null);
        }
        
        news.setUpdateTime(LocalDateTime.now());
        newsMapper.updateById(news);
    }
    
    public void submitNews(Long id) {
        News news = getNewsById(id);
        if (news == null) {
            throw new RuntimeException("新闻不存在");
        }
        if (!"draft".equals(news.getStatus())) {
            throw new RuntimeException("只能提交草稿状态的新闻");
        }
        news.setStatus("submitted");
        news.setUpdateTime(LocalDateTime.now());
        newsMapper.updateById(news);
    }
    
    public void publishNews(Long id, Long reviewerId) {
        News news = getNewsById(id);
        if (news == null) {
            throw new RuntimeException("新闻不存在");
        }
        if (!"submitted".equals(news.getStatus()) && !"rejected".equals(news.getStatus())) {
            throw new RuntimeException("只能发布已提交或已退回的新闻");
        }
        news.setStatus("published");
        news.setReviewerId(reviewerId);
        news.setReviewTime(LocalDateTime.now());
        news.setPublishTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());
        newsMapper.updateById(news);
    }
    
    public void rejectNews(Long id, Long reviewerId, String rejectReason) {
        News news = getNewsById(id);
        if (news == null) {
            throw new RuntimeException("新闻不存在");
        }
        // 允许退回已提交或已发布的新闻
        if (!"submitted".equals(news.getStatus()) && !"published".equals(news.getStatus())) {
            throw new RuntimeException("只能退回已提交或已发布的新闻");
        }
        news.setStatus("rejected");
        news.setReviewerId(reviewerId);
        news.setReviewTime(LocalDateTime.now());
        news.setRejectReason(rejectReason);
        news.setUpdateTime(LocalDateTime.now());
        newsMapper.updateById(news);
    }
    
    public void deleteNews(Long id) {
        // 先检查新闻是否存在（使用selectById会自动过滤已删除的记录，因为@TableLogic）
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new RuntimeException("新闻不存在或已被删除");
        }
        // 使用deleteById，MyBatis-Plus会自动根据@TableLogic注解进行逻辑删除（设置deleted=1）
        int result = newsMapper.deleteById(id);
        if (result == 0) {
            throw new RuntimeException("删除失败");
        }
    }
    
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询所有已发布的新闻（注意：由于使用了@TableLogic注解，MyBatis-Plus会自动过滤deleted=1的记录）
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, "published");
        List<News> allNews = newsMapper.selectList(wrapper);
        
        // 1. 已发布新闻总数
        stats.put("totalPublished", (long) allNews.size());
        
        // 2. 各栏目新闻数量（柱状图）
        Map<String, Long> categoryCount = new HashMap<>();
        for (News news : allNews) {
            categoryCount.put(news.getCategory(), categoryCount.getOrDefault(news.getCategory(), 0L) + 1);
        }
        stats.put("categoryCount", categoryCount);
        
        // 3. 每日新闻发布数量（曲线图）- 最近30天
        Map<String, Long> dailyCount = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 29; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);
            String dateKey = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dailyCount.put(dateKey, 0L);
        }
        for (News news : allNews) {
            if (news.getPublishTime() != null) {
                String dateKey = news.getPublishTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                if (dailyCount.containsKey(dateKey)) {
                    dailyCount.put(dateKey, dailyCount.get(dateKey) + 1);
                }
            }
        }
        stats.put("dailyCount", dailyCount);
        
        // 4. 记者发布新闻数量统计
        Map<String, Long> reporterCount = new HashMap<>();
        for (News news : allNews) {
            if (news.getPublisherName() != null) {
                reporterCount.put(news.getPublisherName(), 
                    reporterCount.getOrDefault(news.getPublisherName(), 0L) + 1);
            }
        }
        stats.put("reporterCount", reporterCount);
        
        // 5. 各类型新闻信息的浏览量统计
        Map<String, Long> categoryViewCount = new HashMap<>();
        for (News news : allNews) {
            String category = news.getCategory();
            Long viewCount = news.getViewCount() != null ? news.getViewCount() : 0L;
            categoryViewCount.put(category, categoryViewCount.getOrDefault(category, 0L) + viewCount);
        }
        stats.put("categoryViewCount", categoryViewCount);
        
        return stats;
    }
}

