-- TechInsight AI Platform - 数据库索引优化
-- 本文件包含针对常用查询场景的性能优化索引

-- ==========================================
-- 1. 基础查询索引（已存在）
-- ==========================================
-- CREATE INDEX IF NOT EXISTS idx_articles_publish_time ON articles (publish_time DESC);
-- CREATE INDEX IF NOT EXISTS idx_articles_category ON articles (category);
-- CREATE INDEX IF NOT EXISTS idx_articles_create_time ON articles (create_time DESC);
-- CREATE INDEX IF NOT EXISTS idx_articles_keywords ON articles USING GIN (to_tsvector('english', keywords));

-- ==========================================
-- 2. 复合索引 - 分类+时间查询
-- ==========================================
-- 优化按分类查询最新文章的场景
CREATE INDEX IF NOT EXISTS idx_articles_category_publish_time
ON articles (category, publish_time DESC)
WHERE deleted = 0;

-- ==========================================
-- 3. 复合索引 - 来源+时间查询
-- ==========================================
-- 优化按来源查询最新文章的场景
CREATE INDEX IF NOT EXISTS idx_articles_source_publish_time
ON articles (source, publish_time DESC)
WHERE deleted = 0;

-- ==========================================
-- 4. 复合索引 - 分类+来源+时间查询
-- ==========================================
-- 优化同时按分类和来源查询的场景
CREATE INDEX IF NOT EXISTS idx_articles_category_source_publish
ON articles (category, source, publish_time DESC)
WHERE deleted = 0;

-- ==========================================
-- 5. 部分索引 - 仅未删除记录
-- ==========================================
-- 优化常用查询（大部分查询都不包含已删除记录）
CREATE INDEX IF NOT EXISTS idx_articles_category_active
ON articles (category)
WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS idx_articles_source_active
ON articles (source)
WHERE deleted = 0;

-- ==========================================
-- 6. 全文搜索索引
-- ==========================================
-- 优化标题和摘要的全文搜索
CREATE INDEX IF NOT EXISTS idx_articles_title_search
ON articles USING GIN (to_tsvector('english', title));

CREATE INDEX IF NOT EXISTS idx_articles_summary_search
ON articles USING GIN (to_tsvector('english', summary));

-- 复合全文搜索索引
CREATE INDEX IF NOT EXISTS idx_articles_fulltext_search
ON articles USING GIN (
    to_tsvector('english',
        coalesce(title, '') || ' ' ||
        coalesce(summary, '') || ' ' ||
        coalesce(keywords, '')
    )
);

-- ==========================================
-- 7. 唯一索引 - 防止重复
-- ==========================================
-- URL唯一索引已存在，这里添加其他唯一性约束
-- CREATE UNIQUE INDEX IF NOT EXISTS uk_articles_url ON articles (url);

-- ==========================================
-- 8. 统计查询优化索引
-- ==========================================
-- 优化按分类统计文章数量的查询
CREATE INDEX IF NOT EXISTS idx_articles_category_count
ON articles (category, deleted)
INCLUDE (id);

-- ==========================================
-- 9. 时间范围查询索引
-- ==========================================
-- 优化按时间范围查询文章的场景
CREATE INDEX IF NOT EXISTS idx_articles_publish_time_range
ON articles (publish_time DESC)
WHERE deleted = 0;

-- ==========================================
-- 10. 深度级别查询索引
-- ==========================================
-- 优化按技术深度筛选的查询
CREATE INDEX IF NOT EXISTS idx_articles_depth_level
ON articles (depth_level)
WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS idx_articles_category_depth_publish
ON articles (category, depth_level, publish_time DESC)
WHERE deleted = 0;

-- ==========================================
-- 11. 复合排序索引
-- ==========================================
-- 优化按多字段排序的查询
CREATE INDEX IF NOT EXISTS idx_articles_publish_category
ON articles (publish_time DESC, category)
WHERE deleted = 0;

-- ==========================================
-- 12. 覆盖索引 - 包含常用查询字段
-- ==========================================
-- 为常用查询创建覆盖索引，减少回表操作
CREATE INDEX IF NOT EXISTS idx_articles_list_cover
ON articles (deleted, publish_time DESC)
INCLUDE (id, title, category, source, summary, keywords, depth_level);

-- ==========================================
-- 13. 分区表准备（可选）
-- ==========================================
-- 如果数据量很大，可以考虑按月分区
-- 以下是分区表创建的示例（需要根据实际情况调整）

/*
-- 创建分区表（按月分区）
CREATE TABLE articles_partitioned (
    LIKE articles INCLUDING ALL
) PARTITION BY RANGE (create_time);

-- 创建分区
CREATE TABLE articles_2024_01 PARTITION OF articles_partitioned
    FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');

CREATE TABLE articles_2024_02 PARTITION OF articles_partitioned
    FOR VALUES FROM ('2024-02-01') TO ('2024-03-01');

-- 在每个分区上创建索引
CREATE INDEX IF NOT EXISTS idx_articles_2024_01_publish_time
ON articles_2024_01 (publish_time DESC);

CREATE INDEX IF NOT EXISTS idx_articles_2024_01_category
ON articles_2024_01 (category);
*/

-- ==========================================
-- 14. 索引使用统计
-- ==========================================
-- 查看索引使用情况的查询
-- SELECT schemaname, tablename, indexname, idx_tup_read, idx_tup_fetch
-- FROM pg_stat_user_indexes
-- ORDER BY idx_tup_read DESC;

-- ==========================================
-- 15. 索引维护
-- ==========================================
-- 定期执行索引重建（可选）
-- REINDEX INDEX idx_articles_publish_time;
-- ANALYZE articles;

-- ==========================================
-- 16. 查询性能优化建议
-- ==========================================
-- 1. 使用 EXPLAIN ANALYZE 分析查询计划
-- 2. 避免在 WHERE 子句中使用函数
-- 3. 使用适当的复合索引
-- 4. 定期更新表统计信息
-- 5. 监控慢查询日志
-- 6. 根据实际查询模式调整索引
