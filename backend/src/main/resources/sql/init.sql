-- TechInsight AI Platform Database Initialization
-- 创建文章表

CREATE TABLE IF NOT EXISTS articles (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    source VARCHAR(50) NOT NULL,
    url TEXT NOT NULL UNIQUE,
    raw_content TEXT,
    summary TEXT,
    category VARCHAR(100),
    keywords VARCHAR(500),
    depth_level VARCHAR(50),
    publish_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_articles_publish_time ON articles (publish_time DESC);
CREATE INDEX IF NOT EXISTS idx_articles_category ON articles (category);
CREATE INDEX IF NOT EXISTS idx_articles_create_time ON articles (create_time DESC);
CREATE INDEX IF NOT EXISTS idx_articles_keywords ON articles USING GIN (to_tsvector('english', keywords));

-- 创建更新时间触发器
CREATE OR REPLACE FUNCTION update_modified_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_articles_modtime
    BEFORE UPDATE ON articles
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_column();

-- 插入示例数据（开发测试用）
INSERT INTO articles (title, source, url, summary, category, keywords, depth_level, publish_time)
VALUES
    ('欢迎使用 TechInsight AI Platform', 'system', 'https://techinsight.example.com/welcome',
     '这是 TechInsight AI 技术信息整合平台的示例文章。平台正在开发中，敬请期待更多功能。',
     'AI', '欢迎,平台,AI', '新闻', NOW())
ON CONFLICT (url) DO NOTHING;

-- 创建视图：今日文章
CREATE OR REPLACE VIEW v_today_articles AS
SELECT *
FROM articles
WHERE DATE(create_time) = CURRENT_DATE
  AND deleted = 0;

-- 创建视图：热门文章（按创建时间倒序）
CREATE OR REPLACE VIEW v_hot_articles AS
SELECT *
FROM articles
WHERE deleted = 0
ORDER BY create_time DESC
LIMIT 100;
