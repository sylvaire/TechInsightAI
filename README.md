# TechInsight AI Platform

基于 AI Agent 的技术信息整合平台，自动抓取 AI/自动驾驶/嵌入式Linux 相关热门信息，通过 OpenAI 进行摘要分类，提供 Web 前端浏览。

## 🚀 快速开始

### 前置要求

- Docker & Docker Compose
- 至少 4GB 可用内存
- OpenAI API Key

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd TechInsightAI
```

2. **配置环境变量**
```bash
cp .env.example .env
# 编辑 .env 文件，填入你的 OpenAI API Key
```

3. **启动所有服务**
```bash
docker-compose up -d
```

4. **访问应用**
- 前端界面: http://localhost:3000
- 后端 API: http://localhost:8080/api
- API 文档: http://localhost:8080/api/doc.html

## 📋 服务说明

### 核心服务

| 服务 | 端口 | 描述 |
|------|------|------|
| frontend | 3000 | Vue3 前端应用 |
| backend | 8080 | Spring Boot 后端 API |
| postgres | 5432 | PostgreSQL 数据库 |
| redis | 6379 | Redis 缓存 |

### 可选服务

| 服务 | 端口 | 描述 |
|------|------|------|
| nginx | 80 | 反向代理 (使用 `--profile production`) |

### 启动可选服务
```bash
docker-compose --profile production up -d
```

## 🛠️ 开发模式

### 后端开发

```bash
cd backend
mvn spring-boot:run
```

### 前端开发

```bash
cd frontend
npm install
npm run dev
```

## 📚 API 文档

### 健康检查
```
GET /api/actuator/health
```

### 获取今日文章
```
GET /api/articles/today
```

### 按分类查询
```
GET /api/articles/category/{category}
```

### 搜索文章
```
GET /api/articles/search?keyword={keyword}
```

### 手动触发采集
```
POST /api/tasks/trigger
```

## 🐳 Docker 命令

### 查看日志
```bash
# 所有服务
docker-compose logs -f

# 特定服务
docker-compose logs -f backend
docker-compose logs -f frontend
```

### 重启服务
```bash
docker-compose restart
```

### 停止所有服务
```bash
docker-compose down
```

### 清理数据（谨慎使用）
```bash
docker-compose down -v
```

## 📁 项目结构

```
TechInsightAI/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/techinsight/
│   │       ├── controller/   # REST 控制器
│   │       ├── service/      # 业务逻辑
│   │       │   ├── crawler/  # 数据采集
│   │       │   └── ai/       # AI 处理
│   │       ├── repository/   # 数据访问
│   │       ├── domain/       # 实体类
│   │       └── scheduler/    # 定时任务
│   └── src/main/resources/
│       └── sql/              # 数据库脚本
├── frontend/                 # Vue3 前端
│   ├── src/
│   │   ├── views/            # 页面组件
│   │   ├── components/       # 通用组件
│   │   ├── api/              # API 调用
│   │   └── stores/           # 状态管理
│   └── public/
├── config/                   # 配置文件
│   ├── nginx/
│   └── redis/
└── docker-compose.yml        # Docker 编排
```

## 🔧 配置说明

### OpenAI 配置

编辑 `.env` 文件，设置你的 OpenAI API Key：
```bash
OPENAI_API_KEY=sk-your-openai-api-key-here
```

### GitHub Token（可选）

为了获得更高的 GitHub API 限制，可以配置 Personal Access Token：
```bash
GITHUB_TOKEN=ghp_your-github-token-here
```

## 🧪 测试

### 后端测试
```bash
cd backend
mvn test
```

### 前端测试
```bash
cd frontend
npm test
```

## 📈 监控

### 应用监控
- Spring Actuator: http://localhost:8080/api/actuator
- Redis 监控: http://localhost:8080/api/actuator/prometheus

### 日志查看
```bash
# 后端日志
docker-compose logs -f backend | grep "TechInsight"

# 所有服务
docker-compose logs -f
```

## 🚨 故障排除

### 端口冲突
如果端口被占用，修改 `docker-compose.yml` 中的端口映射。

### 数据库连接失败
确保 PostgreSQL 容器已启动：
```bash
docker-compose up -d postgres
```

### OpenAI API 失败
- 检查 API Key 是否正确
- 检查网络连接
- 查看后端日志: `docker-compose logs backend`

## 📝 开发计划

项目采用分阶段开发，当前已完成：

- ✅ 阶段一：项目基础架构搭建
- 🔄 阶段二：数据层实现
- ⏳ 阶段三：数据采集层实现
- ⏳ 阶段四：AI Agent 层实现
- ⏳ 阶段五：业务服务层实现
- ⏳ 阶段六：前端实现
- ⏳ 阶段七：测试与优化
- ⏳ 阶段八：部署上线

## 📄 许可证

MIT License

## 👥 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

如有问题，请提交 Issue 或联系开发团队。
