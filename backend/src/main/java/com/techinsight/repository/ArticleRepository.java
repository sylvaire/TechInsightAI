package com.techinsight.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techinsight.domain.Article;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Article Repository 接口
 *
 * @author TechInsight Team
 */
public interface ArticleRepository extends IService<Article> {

    /**
     * 查询今日文章列表
     */
    List<Article> findTodayArticles();

    /**
     * 按分类查询文章
     */
    List<Article> findByCategory(String category);

    /**
     * 关键词搜索
     */
    List<Article> searchByKeyword(String keyword);

    /**
     * 查询最近N小时的文章
     */
    List<Article> findRecentArticles(int hours);

    /**
     * 检查URL是否已存在
     */
    boolean existsByUrl(String url);

    /**
     * 批量插入文章
     */
    int batchInsert(List<Article> articles);

    /**
     * 更新文章摘要和分类
     */
    void updateArticleSummary(Long id, String summary, String category,
                              String keywords, String depthLevel);

    /**
     * 删除过期文章（超过7天）
     */
    void deleteExpiredArticles();

    /**
     * 统计今日文章数量
     */
    int countTodayArticles();

    /**
     * 按分类统计文章数量
     */
    int countByCategory(String category);

    /**
     * 获取最新文章
     */
    List<Article> findLatestArticles();

    /**
     * 按来源查询文章
     */
    List<Article> findBySource(String source);

    /**
     * 按发布时间范围查询
     */
    List<Article> findByPublishTimeRange(LocalDateTime start, LocalDateTime end);
}
