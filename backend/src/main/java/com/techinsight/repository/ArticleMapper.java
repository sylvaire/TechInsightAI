package com.techinsight.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techinsight.domain.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Article Mapper
 *
 * @author TechInsight Team
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /**
     * 查询今日文章列表
     */
    List<Article> selectTodayArticles();

    /**
     * 按分类查询文章
     */
    List<Article> selectByCategory(@Param("category") String category);

    /**
     * 关键词搜索
     */
    List<Article> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 查询最近N小时的文章
     */
    List<Article> selectRecentArticles(@Param("hours") int hours);

    /**
     * 检查URL是否已存在
     */
    int selectCountByUrl(@Param("url") String url);

    /**
     * 批量插入文章
     */
    void batchInsertArticles(@Param("list") List<Article> articles);

    /**
     * 更新文章摘要
     */
    void updateArticleSummary(Map<String, Object> params);

    /**
     * 删除过期文章
     */
    int deleteExpiredArticles();

    /**
     * 统计今日文章数
     */
    int countTodayArticles();

    /**
     * 按分类统计文章数
     */
    int countByCategory(@Param("category") String category);

    /**
     * 获取最新文章
     */
    List<Article> selectLatestArticles();
}
