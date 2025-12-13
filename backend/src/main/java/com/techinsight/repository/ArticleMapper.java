package com.techinsight.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techinsight.domain.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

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
}
