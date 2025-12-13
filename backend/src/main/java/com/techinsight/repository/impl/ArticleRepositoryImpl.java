package com.techinsight.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techinsight.domain.Article;
import com.techinsight.repository.ArticleMapper;
import com.techinsight.repository.ArticleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Article Repository 实现类
 *
 * @author TechInsight Team
 */
@Slf4j
@Repository
public class ArticleRepositoryImpl extends ServiceImpl<ArticleMapper, Article>
        implements ArticleRepository {

    @Override
    public List<Article> findTodayArticles() {
        log.debug("查询今日文章列表");
        return baseMapper.selectTodayArticles();
    }

    @Override
    public List<Article> findByCategory(String category) {
        log.debug("按分类查询文章: {}", category);
        return baseMapper.selectByCategory(category);
    }

    @Override
    public List<Article> searchByKeyword(String keyword) {
        log.debug("关键词搜索: {}", keyword);
        return baseMapper.searchByKeyword(keyword);
    }

    @Override
    public List<Article> findRecentArticles(int hours) {
        log.debug("查询最近 {} 小时的文章", hours);
        return baseMapper.selectRecentArticles(hours);
    }

    @Override
    public boolean existsByUrl(String url) {
        log.debug("检查URL是否已存在: {}", url);
        int count = baseMapper.selectCountByUrl(url);
        return count > 0;
    }

    @Override
    public int batchInsert(List<Article> articles) {
        if (articles == null || articles.isEmpty()) {
            log.warn("批量插入文章列表为空");
            return 0;
        }

        log.info("批量插入 {} 篇文章", articles.size());
        try {
            baseMapper.batchInsertArticles(articles);
            return articles.size();
        } catch (Exception e) {
            log.error("批量插入文章失败", e);
            throw new RuntimeException("批量插入文章失败", e);
        }
    }

    @Override
    public void updateArticleSummary(Long id, String summary, String category,
                                     String keywords, String depthLevel) {
        log.debug("更新文章摘要: id={}, category={}", id, category);

        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("id", id);
        params.put("summary", summary);
        params.put("category", category);
        params.put("keywords", keywords);
        params.put("depthLevel", depthLevel);

        baseMapper.updateArticleSummary(params);

        log.info("文章摘要更新成功: id={}", id);
    }

    @Override
    public void deleteExpiredArticles() {
        log.info("删除过期文章（超过7天）");
        int count = baseMapper.deleteExpiredArticles();
        log.info("删除过期文章 {} 篇", count);
    }

    @Override
    public int countTodayArticles() {
        return baseMapper.countTodayArticles();
    }

    @Override
    public int countByCategory(String category) {
        return baseMapper.countByCategory(category);
    }

    @Override
    public List<Article> findLatestArticles() {
        log.debug("获取最新文章");
        return baseMapper.selectLatestArticles();
    }

    @Override
    public List<Article> findBySource(String source) {
        log.debug("按来源查询文章: {}", source);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getSource, source)
                .eq(Article::getDeleted, 0)
                .orderByDesc(Article::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<Article> findByPublishTimeRange(LocalDateTime start, LocalDateTime end) {
        log.debug("按发布时间范围查询: {} - {}", start, end);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Article::getPublishTime, start, end)
                .eq(Article::getDeleted, 0)
                .orderByDesc(Article::getPublishTime);
        return baseMapper.selectList(wrapper);
    }
}
