# AI Agent 信息整合平台开发文档

## 1. 项目背景与目标

### 1.1 项目背景

在 AI、自动驾驶、嵌入式 Linux 等技术领域，信息来源分散且更新频繁，开发人员需要在 GitHub、技术社区、新闻站点、论文平台等多个渠道获取最新动态，信息筛选与整理成本较高。

### 1.2 项目目标

构建一个基于 **AI Agent** 的信息整合平台，实现：

* 自动抓取**当天**与 AI / 自动驾驶 / 嵌入式 Linux 相关的热门信息
* 覆盖 GitHub、技术社区、新闻站点等主流信息源
* 通过 **OpenAI 大模型接口**对信息进行自动摘要、分类与结构化整理
* 提供 Web 前端用于浏览、检索与分析信息
* 支持容器化部署，便于扩展与维护

---

## 2. 系统总体架构

### 2.1 架构概览

系统采用前后端分离架构，整体分为四个核心层次：

1. **数据采集层（Crawler / Fetcher Agent）**
2. **AI 处理层（LLM Agent）**
3. **业务服务层（Spring Backend）**
4. **展示交互层（Vue3 Frontend）**

```
┌────────────┐     ┌──────────────┐
│ 信息源     │ --> │ 采集 Agent   │
│ GitHub     │     │ News / RSS   │
│ HackerNews │     └──────┬───────┘
│ 论坛 / 博客│            │
└────────────┘            ▼
                    ┌──────────────┐
                    │ AI Agent     │
                    │ OpenAI API   │
                    │ 摘要 / 分类  │
                    └──────┬───────┘
                           ▼
                    ┌──────────────┐
                    │ Spring 后端  │
                    │ REST API     │
                    └──────┬───────┘
                           ▼
                    ┌──────────────┐
                    │ Vue3 前端    │
                    │ 可视化展示  │
                    └──────────────┘
```

---

## 3. 功能需求说明

### 3.1 信息采集功能

#### 3.1.1 支持的信息源

* GitHub

  * Trending Repositories
  * Issue / PR 热度
* 技术社区

  * Hacker News
  * Reddit（r/MachineLearning 等）
* 新闻与博客

  * RSS 订阅源
  * 技术博客（AI / 自动驾驶 / Linux）

#### 3.1.2 采集规则

* 仅采集**当天或最近 24 小时**内容
* 支持关键词过滤：

  * AI / LLM / Transformer
  * Autonomous Driving / ADAS
  * Embedded Linux / Kernel / Driver

---

### 3.2 AI Agent 信息处理功能

#### 3.2.1 大模型能力

通过 OpenAI 接口实现以下能力：

* 多条信息的统一摘要（Daily Brief）
* 单条信息精简总结（TL;DR）
* 主题分类（AI / 自动驾驶 / 嵌入式 Linux）
* 关键词提取
* 技术深度评级（新闻 / 工程实践 / 学术）

#### 3.2.2 Prompt 设计示例

```text
你是一个技术情报分析助手，请对以下信息进行处理：
1. 提炼 3~5 行核心摘要
2. 判断技术领域（AI / 自动驾驶 / 嵌入式 Linux）
3. 标注工程实用性（高 / 中 / 低）
4. 给出适合工程师阅读的结论
```

---

## 4. 后端设计（Spring Framework）

### 4.1 技术选型

* Java 17+
* Spring Boot
* WebFlux
* Spring Scheduler（定时任务）
* MyBatis Plus
* PostgreSQL
* Redis（缓存与任务队列）

---

### 4.2 模块划分

```
backend
├── controller
├── service
│   ├── crawler
│   ├── ai
│   └── summary
├── repository
├── domain
├── scheduler
└── config
```

#### 4.2.1 定时任务模块

* 每日定时触发数据抓取
* 支持手动触发（REST API）

#### 4.2.2 AI 服务模块

* OpenAI API 封装
* Prompt 管理
* Token 计费控制
* 请求失败重试
* 欠费邮件通知

---

### 4.3 核心数据模型

```java
class Article {
    Long id;
    String title;
    String source;
    String url;
    String rawContent;
    String summary;
    String category;
    LocalDateTime publishTime;
}
```

---

## 5. 前端设计（Vue3）

### 5.1 技术栈

* Vue 3
* TypeScript
* Vite
* Element Plus
* Axios

---

### 5.2 页面规划

#### 5.2.1 核心页面

* 今日概览（Daily Digest）
* 分类浏览（AI / 自动驾驶 / Embedded Linux）
* 单条信息详情页
* 搜索与过滤

#### 5.2.2 页面组件示例

* 信息卡片组件
* 摘要折叠展示
* 标签与热度标识

---

## 6. AI Agent 设计说明

### 6.1 Agent 角色定义

| Agent         | 职责         |
| ------------- | ---------- |
| Fetcher Agent | 采集原始信息     |
| Filter Agent  | 去重、关键词过滤   |
| LLM Agent     | 摘要、分类、结构化  |
| Orchestrator  | 调度多个 Agent |

---

### 6.2 Agent 调度流程

1. Fetcher Agent 拉取数据
2. Filter Agent 进行清洗
3. LLM Agent 调用 OpenAI API
4. Orchestrator 保存结果

---

## 7. Docker 部署方案

### 7.1 服务拆分

* frontend
* backend
* database
* redis

### 7.2 Docker Compose 示例

```yaml
version: '3'
services:
  backend:
    build: ./backend
    ports:
      - "8080:8080"
  frontend:
    build: ./frontend
    ports:
      - "80:80"
  db:
    image: postgres
  redis:
    image: redis
```

---

## 8. 安全与运维

* OpenAI Key 使用环境变量管理
* API 访问频率限制
* 日志与调用链追踪
* 模型调用成本监控

---

## 9. 扩展方向

* 本地私有大模型替换 OpenAI
* 用户个性化订阅
* 技术趋势统计与可视化
* 向量数据库实现相似内容聚类

---

## 10. 总结

该平台通过 AI Agent + LLM 能力，将分散的技术信息转化为结构化、可阅读、可决策的工程情报系统，适合长期演进为个人或团队技术中台。
