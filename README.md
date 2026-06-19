# AI Interview Tutor (智面)

> AI驱动的智能面试练习平台 | 2026届毕业生求职加分项目

基于 Spring Boot 3 + Vue 3 的全栈项目，集成 DeepSeek AI API，提供模拟面试、AI 评估、报告生成等功能。

---

## 功能特性

- **模拟面试** — 选择目标岗位，AI 面试官实时生成技术面试题
- **AI 智能评估** — 提交回答后 AI 给出评分、优点、改进建议和参考答案
- **面试记录** — 历史面试可回溯查看详细报告
- **多岗位支持** — Java、前端、全栈、Android、算法等常见岗位
- **报告分析** — 每题得分、平均分、优劣势分析一目了然
- **JWT 认证** — 安全的用户注册登录体系

## 技术栈

| 层 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.4.4 + Spring Security |
| 数据库 | JPA / H2（开发）+ MySQL（生产） |
| AI 集成 | DeepSeek API / 兼容 OpenAI 格式 |
| 认证 | JWT (jjwt 0.12.6) |
| 前端 | Vue 3 + Vite + Element Plus |
| 部署 | Docker + docker-compose |

## 快速开始

### 1. 克隆项目

`ash
git clone https://github.com/JiYe08/ai-interview-tutor.git
cd ai-interview-tutor
`

### 2. 启动后端（开发模式）

`ash
cd backend
mvn spring-boot:run
`

后端默认启动在 http://localhost:8080，使用 H2 内存数据库，无需额外配置。

> 如需使用 AI 功能，在 pplication.yml 中配置 i.api.key，或设置环境变量 AI_API_KEY。

### 3. 启动前端

`ash
cd frontend
npm install
npm run dev
`

前端默认启动在 http://localhost:5173，已配置代理转发 API 请求到后端。

### 4. 生产部署

`ash
# 设置环境变量后启动
AI_API_KEY=your-key docker-compose up -d
`

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| GET | /api/positions | 获取岗位列表 |
| POST | /api/interviews/start | 开始面试 |
| POST | /api/interviews/{id}/questions/{qid}/answer | 提交回答 |
| POST | /api/interviews/{id}/next | 下一题 |
| GET | /api/interviews/history | 面试历史 |
| GET | /api/interviews/{id}/report | 面试报告 |

## 项目结构

`
ai-interview-tutor/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/jiye/aitutor/
│   │       ├── config/          # Security, CORS 配置
│   │       ├── controller/      # REST API 控制器
│   │       ├── dto/             # 数据传输对象
│   │       ├── entity/          # JPA 实体
│   │       ├── exception/       # 全局异常处理
│   │       ├── repository/      # 数据访问层
│   │       ├── security/        # JWT 认证
│   │       └── service/         # 业务逻辑层
│   └── src/main/resources/
│       ├── application.yml      # 开发配置
│       └── application-prod.yml # 生产配置
├── frontend/                # Vue 3 前端
│   └── src/
│       ├── api/             # API 请求封装
│       ├── router/          # 路由配置
│       ├── views/           # 页面组件
│       └── styles/          # 全局样式
├── docker-compose.yml       # Docker 编排
├── Dockerfile               # 后端镜像构建
└── .env.example             # 环境变量模板
`

## 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| AI_API_KEY | AI API 密钥 | (必填) |
| AI_API_URL | AI API 地址 | https://api.deepseek.com/v1/chat/completions |
| AI_API_MODEL | AI 模型 | deepseek-chat |
| MYSQL_PASSWORD | MySQL 密码 | root |
| JWT_SECRET | JWT 签名密钥 | (内置默认值) |

## 许可证

MIT License