package com.news.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("news")
public class News {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;          // 新闻标题
    private String category;        // 新闻栏目
    private Long publisherId;      // 发布人ID
    private String publisherName;  // 发布人姓名
    private LocalDateTime publishTime; // 发布时间
    private String content;        // 新闻正文（富文本）
    private String image;          // 新闻图片
    private String attachment;     // 新闻附件
    private String status;         // 状态：draft-草稿, submitted-已提交, published-已发布, rejected-已退回
    private String rejectReason;   // 退回原因
    private Long reviewerId;       // 审核人ID
    private LocalDateTime reviewTime; // 审核时间
    private Integer viewCount;     // 浏览次数
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;       // 逻辑删除
}

