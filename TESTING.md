# TechInsight AI - 测试文档

## 📋 概述

本文档描述了 TechInsight AI 项目的测试策略、测试环境配置和测试执行流程。项目采用全栈测试方案，包括后端单元测试、集成测试和前端组件测试。

---

## 🧪 测试框架

### 后端测试
- **JUnit 5**: Java 测试框架
- **Mockito**: 模拟框架
- **TestContainers**: 容器化测试
- **Spring Boot Test**: Spring 测试支持
- **Reactor Test**: 响应式编程测试

### 前端测试
- **Vitest**: Vite 原生测试框架
- **Vue Test Utils**: Vue 3 组件测试工具
- **Happy DOM**: 轻量级 DOM 实现
- **@vitest/coverage-v8**: 代码覆盖率

---

## 📁 测试文件结构

```
TechInsightAI/
├── backend/
│   └── src/test/
│       ├── java/com/techinsight/
│       │   ├── service/
│       │   │   ├── ArticleServiceTest.java
│       │   │   ├── ai/
│       │   │   │   └── OpenAIServiceTest.java
│       │   │   └── crawler/
│       │   │       └── GitHubFetcherTest.java
│       │   └── controller/
│       │       └── ArticleControllerTest.java
│       └── resources/
│           └── application-test.yml
└── frontend/
    ├── src/
    │   ├── components/
    │   │   ├── ArticleCard.test.vue
    │   │   ├── VirtualList.test.vue
    │   │   └── LazyImage.test.vue
    │   ├── stores/
    │   │   └── article.test.ts
    │   ├── api/
    │   │   └── article.test.ts
    │   ├── utils/
    │   │   └── performance.test.ts
    │   └── test/
    │       └── setup.ts
    ├── vitest.config.ts
    └── package.json
```

---

## 🎯 测试覆盖范围

### 后端测试统计

| 测试类型 | 测试类数量 | 测试方法数量 | 覆盖率目标 |
|---------|-----------|-------------|-----------|
| 单元测试 | 3 | 20+ | 80%+ |
| 集成测试 | 1 | 10+ | 70%+ |
| **总计** | **4** | **30+** | **75%+** |

### 前端测试统计

| 测试类型 | 测试文件数量 | 测试用例数量 | 覆盖率目标 |
|---------|-------------|-------------|-----------|
| 组件测试 | 3 | 40+ | 80%+ |
| Store测试 | 1 | 20+ | 85%+ |
| API测试 | 1 | 15+ | 90%+ |
| 工具函数测试 | 1 | 30+ | 95%+ |
| **总计** | **6** | **105+** | **85%+** |

---

## 🔧 测试环境配置

### 后端测试配置

**application-test.yml**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: password

  redis:
    host: localhost
    port: 6379
    timeout: 1000ms

  # 禁用外部 API 调用
  openai:
    api-key: test-key
    base-url: http://localhost:8080

# 禁用调度器
scheduler:
  enabled: false

# 启用详细日志
logging:
  level:
    com.techinsight: DEBUG
```

### 前端测试配置

**vitest.config.ts**
```typescript
export default defineConfig({
  plugins: [vue()],
  test: {
    globals: true,
    environment: 'happy-dom',
    setupFiles: ['./src/test/setup.ts'],
    coverage: 'v8: {
      provider',
      reporter: ['text', 'json', 'html'],
      exclude: [
        'node_modules/',
        'src/test/',
        '**/*.d.ts'
      ]
    }
  }
})
```

---

## 🚀 运行测试

### 后端测试

```bash
# 运行所有测试
cd backend
mvn test

# 运行特定测试类
mvn test -Dtest=ArticleServiceTest

# 生成测试报告
mvn surefire-report:report

# 查看覆盖率报告
mvn jacoco:report
```

### 前端测试

```bash
# 运行所有测试
cd frontend
npm test

# 运行测试并生成覆盖率报告
npm run test:coverage

# 运行测试 UI
npm run test:ui

# 监视模式
npm test -- --watch
```

### Docker 环境测试

```bash
# 启动测试环境
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d

# 运行后端测试
docker-compose exec backend mvn test

# 运行前端测试
docker-compose exec frontend npm test
```

---

## 📝 测试用例详解

### 后端测试用例

#### ArticleServiceTest
- ✅ 文章保存测试
- ✅ ID 查询测试
- ✅ 分类查询测试
- ✅ 来源查询测试
- ✅ 关键词搜索测试
- ✅ 最新文章测试
- ✅ 删除测试
- ✅ 统计测试

#### OpenAIServiceTest
- ✅ 摘要生成测试
- ✅ 分类测试
- ✅ 关键词提取测试
- ✅ 日报生成测试
- ✅ 深度评级测试
- ✅ 文章处理测试
- ✅ Token 统计测试

#### GitHubFetcherTest
- ✅ Trending 仓库测试
- ✅ 关键词搜索测试
- ✅ 自定义查询测试
- ✅ URL 验证测试
- ✅ 仓库元数据测试

#### ArticleControllerTest
- ✅ 今日文章 API 测试
- ✅ 文章详情 API 测试
- ✅ 分类查询 API 测试
- ✅ 搜索 API 测试
- ✅ 最新文章 API 测试
- ✅ 来源查询 API 测试
- ✅ 统计信息 API 测试
- ✅ 分类列表 API 测试
- ✅ 清理 API 测试
- ✅ 更新摘要 API 测试

### 前端测试用例

#### ArticleCard.test.vue
- ✅ 渲染文章信息
- ✅ 点击事件发射
- ✅ 分类标签显示
- ✅ 深度级别标签
- ✅ 关键词显示
- ✅ 日期格式化
- ✅ 来源信息显示
- ✅ 悬停效果样式
- ✅ 不同分类的标签类型
- ✅ 不同深度级别的标签类型
- ✅ 关键词处理（修剪、过滤）
- ✅ 必需区块渲染

#### VirtualList.test.vue
- ✅ 正确渲染属性
- ✅ 计算总高度
- ✅ 只渲染可见项目
- ✅ 滚动事件发射
- ✅ 计算可见范围
- ✅ 滚动到特定位置
- ✅ 计算偏移量
- ✅ 自定义 getItemKey
- ✅ 空项目数组处理
- ✅ 单个项目处理
- ✅ 项目变化更新
- ✅ itemHeight 变化更新
- ✅ 传递正确属性给 slot
- ✅ 大 overscan 值处理
- ✅ 基于滚动位置的可见项目

#### LazyImage.test.vue
- ✅ 懒加载且不可见时渲染占位符
- ✅ 关闭懒加载时渲染图片
- ✅ 可见时渲染图片
- ✅ 图片成功加载时显示加载状态
- ✅ 图片加载成功时发射 load 事件
- ✅ 处理图片加载错误
- ✅ 图片加载失败时发射 error 事件
- ✅ 未加载时使用占位符
- ✅ 加载后使用实际 src
- ✅ 关闭懒加载时使用实际 src
- ✅ 图片上显示 alt 文本
- ✅ 可见时设置正确的图片源
- ✅ 卸载时清理观察器
- ✅ 卸载时移除滚动监听器
- ✅ 加载后应用 loaded 类
- ✅ 加载前不应用 loaded 类
- ✅ 处理空 src 属性
- ✅ 使用默认占位符（当占位符属性为空时）
- ✅ 显示带图标的占位符
- ✅ 正确设置阈值

#### article.test.ts
- ✅ 初始状态
- ✅ 正确计算总页数
- ✅ dailyDigest 为空时返回空分类统计
- ✅分类统计
- 从 dailyDigest 返回 ✅ dailyDigest 为空时返回空热门文章
- ✅ 从 dailyDigest 返回热门文章
- ✅ dailyDigest 为空时返回空今日摘要
- ✅ 从 dailyDigest 返回今日摘要
- ✅ 成功获取今日摘要
- ✅ 处理 fetchTodayDigest 错误
- ✅ 成功获取文章详情
- ✅ 按分类成功获取文章
- ✅ 成功获取最新文章
- ✅ 成功搜索文章
- ✅ 成功获取相关文章
- ✅ 处理 fetchRelatedArticles 错误（不抛出）
- ✅ 成功获取分类
- ✅ 处理 fetchCategories 错误
- ✅ 清理文章数据
- ✅ 清理当前文章
- ✅ 设置分页
- ✅ 异步操作期间设置加载状态

#### article.test.ts (API)
- ✅ getTodayDigest 调用正确端点
- ✅ getArticleDetail 用 id 调用正确端点
- ✅ getArticlesByCategory 用分类和参数调用正确端点
- ✅ getArticlesByCategory 无参数时工作
- ✅ searchArticles 用参数调用正确端点
- ✅ getLatestArticles 用参数调用正确端点
- ✅ getLatestArticles 无参数时工作
- ✅ getArticlesBySource 用来源和参数调用正确端点
- ✅ getStats 调用正确端点
- ✅ getCategories 调用正确端点
- ✅ cleanupArticles 调用正确端点
- ✅ updateArticleSummary 用 id 和摘要调用正确端点
- ✅ getRelatedArticles 用 id 调用正确端点
- ✅ 所有方法返回 Promise
- ✅ 处理分类参数中的特殊字符
- ✅ 处理来源参数中的特殊字符
- ✅ 传递所有搜索参数

#### performance.test.ts
- ✅ 防抖延迟函数执行
- ✅ 立即执行（immediate 为 true）
- ✅ 向函数传递正确参数
- ✅ 重复调用时取消前一个超时
- ✅ 节流限制函数执行频率
- ✅ 向函数传递正确参数
- ✅ 保持正确的上下文（this）
- ✅ 深度克隆原始值
- ✅ 深度克隆对象
- ✅ 深度克隆数组
- ✅ 克隆 Date 对象
- ✅ 处理循环引用
- ✅ 缓存函数结果
- ✅ 使用不同参数缓存
- ✅ 使用自定义键生成器
- ✅ 处理 undefined 和 null 参数
- ✅ 在 requestAnimationFrame 中执行所有更新
- ✅ 按正确顺序执行更新
- ✅ 测量函数执行时间
- ✅ 测量异步函数执行时间
- ✅ 等待指定时间
- ✅ 限制并发
- ✅ 处理大于任务的限制
- ✅ 处理空任务数组
- ✅ 开始和结束测量
- ✅ 测量异步函数执行
- ✅ 结束时警告（不存在测量）
- ✅ 清理测量标记
- ✅ 处理测量函数中的错误

---

## 📊 覆盖率报告

### 生成覆盖率报告

#### 后端
```bash
cd backend
mvn clean test jacoco:report
# 报告生成在: target/site/jacoco/index.html
```

#### 前端
```bash
cd frontend
npm run test:coverage
# 报告生成在: coverage/index.html
```

### 覆盖率阈值

| 模块 | 覆盖率要求 |
|------|----------|
| Service 层 | ≥ 85% |
| Controller 层 | ≥ 80% |
| 组件 | ≥ 80% |
| Store | ≥ 85% |
| 工具函数 | ≥ 95% |
| **整体** | **≥ 80%** |

---

## 🔄 CI/CD 集成

### GitHub Actions 示例

**.github/workflows/test.yml**
```yaml
name: Test

on: [push, pull_request]

jobs:
  test-backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run backend tests
        run: |
          cd backend
          mvn clean test

  test-frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
        with:
          node-version: '18'
      - name: Run frontend tests
        run: |
          cd frontend
          npm ci
          npm run test:coverage
```

---

## 📌 最佳实践

### 编写测试用例

1. **AAA 模式**
   - Arrange: 准备测试数据
   - Act: 执行被测试的代码
   - Assert: 验证结果

2. **测试命名**
   - 使用描述性名称
   - 遵循 `test[Should]ExpectedBehaviorWhenCondition` 格式

3. **隔离原则**
   - 每个测试独立运行
   - 使用 beforeEach 清理状态

4. **Mock 策略**
   - Mock 外部依赖
   - 不测试第三方库代码

### 测试数据管理

1. **使用工厂模式**
   ```typescript
   function createMockArticle(overrides: Partial<Article> = {}): Article {
     return {
       id: 1,
       title: 'Test Article',
       ...overrides
     }
   }
   ```

2. **共享测试工具**
   ```typescript
   // src/test/utils.ts
   export const testUtils = {
     createMockArticle,
     createMockResponse
   }
   ```

---

## 🐛 常见问题

### Q: 测试运行缓慢
**A:**
- 使用 TestContainers 时确保 Docker 运行正常
- 检查测试是否正确隔离
- 考虑并行运行测试

### Q: 模拟（Mock）不生效
**A:**
- 确保在测试前导入模块
- 检查 mock 实现是否正确
- 验证模块路径

### Q: 异步测试失败
**A:**
- 使用 `async/await` 或 `done` 回调
- 确保 Promise 正确解析或拒绝
- 使用 `vi.waitFor` 处理异步断言

### Q: 覆盖率低
**A:**
- 识别未测试的代码分支
- 添加边界条件测试
- 测试错误处理路径

---

## 📚 参考资源

- [JUnit 5 用户指南](https://junit.org/junit5/docs/current/user-guide/)
- [Vue Test Utils 指南](https://vue-test-utils.vuejs.org/)
- [Vitest 文档](https://vitest.dev/)
- [Mockito 教程](https://site.mockito.org/)
- [测试驱动开发](https://en.wikipedia.org/wiki/Test-driven_development)

---

## 📝 更新日志

| 日期 | 版本 | 更新内容 |
|------|------|---------|
| 2024-01 | 1.0.0 | 初始测试框架配置 |
| 2024-01 | 1.1.0 | 添加前端组件测试 |
| 2024-01 | 1.2.0 | 完善覆盖率配置 |

---

**维护者**: TechInsight AI Team
**最后更新**: 2024年1月
