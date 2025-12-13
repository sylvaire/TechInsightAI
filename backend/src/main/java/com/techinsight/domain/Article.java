package com.techinsight.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Article Entity - 技术文章实体
 *
 * @author TechInsight Team
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("articles")
public class Article implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 文章标题
     */
    @TableField("title")
    private String title;

    /**
     * 信息来源：github/hackernews/reddit/rss
     */
    @TableField("source")
    private String source;

    /**
     * 原文链接
     */
    @TableField("url")
    private String url;

    /**
     * 原始内容（可能为HTML或文本）
     */
    @TableField("raw_content")
    private String rawContent;

    /**
     * AI生成的摘要
     */
    @TableField("summary")
    private String summary;

    /**
     * 分类：AI/自动驾驶/嵌入式Linux
     */
    @TableField("category")
    private String category;

    /**
     * 关键词（逗号分隔）
     */
    @TableField("keywords")
    private String keywords;

    /**
     * 技术深度：新闻/工程实践/学术
     */
    @TableField("depth_level")
    private String depthLevel;

    /**
     * 发布时间
     */
    @TableField("publish_time")
    private LocalDateTime publishTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
