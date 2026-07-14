# 🎓 CampusLostFound - 智能校园失物招领系统

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk" alt="Java 21" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.5-green?style=flat-square&logo=spring" alt="Spring Boot 3.5" />
  <img src="https://img.shields.io/badge/Vue.js-3.x-4FC08D?style=flat-square&logo=vue.js&logoColor=white" alt="Vue 3" />
  <img src="https://img.shields.io/badge/TypeScript-5.7-blue?style=flat-square&logo=typescript&logoColor=white" alt="TypeScript 5.7" />
  <img src="https://img.shields.io/badge/LangChain4j-1.14-purple?style=flat-square" alt="LangChain4j" />
  <img src="https://img.shields.io/badge/AI-DeepSeek%20%7C%20Qwen-red?style=flat-square" alt="AI Models" />
  <br/>
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="License: MIT" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?style=flat-square&logo=mysql" alt="MySQL" />
  <img src="https://img.shields.io/badge/Redis-7.x-red?style=flat-square&logo=redis" alt="Redis" />
  <img src="https://img.shields.io/badge/WebSocket-Realtime-black?style=flat-square" alt="WebSocket" />
</p>

---

## 📖 项目简介

**CampusLostFound** 是一个基于 **AI 大模型** 驱动的智能校园失物招领系统。系统融合了 **DeepSeek** 和 **通义千问（Qwen）** 等 AI 能力，为师生提供智能化的失物登记、招领匹配、对话式查询等一站式服务。

通过 **WebSocket 实时通信** 和 **流式 AI 响应**，用户可以像与真人助手一样自然地描述失物特征、获取智能推荐，大幅提升失物找回效率。

---

## ✨ 核心功能

### 🎯 失物管理
- 📝 **失物登记** - 详细记录丢失物品信息（名称、时间、地点、特征）
- 🔍 **招领登记** - 拾得物品快速上报入库
- 🔗 **智能匹配** - AI 自动分析失物与招领信息的关联性
- 📊 **状态跟踪** - 实时更新处理状态（已登记 → 已匹配 → 已归还）

### 🤖 AI 智能助手
- 💬 **多模型支持** - 集成 DeepSeek-V4-Pro / Qwen-Max 等主流大模型
- ⚡ **流式响应** - 基于 SSE 实现实时逐字输出，体验流畅自然
- 🧠 **深度推理** - 支持思维链推理模式，提供精准的失物分析建议
- 💾 **上下文记忆** - Redis 存储会话历史，保持对话连贯性
- 🌍 **多语言切换** - 支持中英文界面国际化（i18n）

### 🛠️ 技术亮点
- 🔄 **实时通信** - WebSocket 双向数据传输，消息即时推送
- 📱 **响应式设计** - Vue DevUI 组件库，适配多种屏幕尺寸
- 🔐 **安全配置** - 敏感信息环境变量化管理，API Key 不入库
- 🚀 **高性能架构** - 前后端分离 + Redis 缓存优化

---

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        用户浏览器                             │
│                    (Vue 3 + TypeScript)                      │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP / WebSocket (端口: 8000)
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot 后端                          │
│  ┌───────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │ Controller │  │ AI Service   │  │ WebSocket Handler    │  │
│  │ (RESTful)  │  │ (LangChain4j)│  │ (实时通信)           │  │
│  └─────┬─────┘  └──────┬───────┘  └──────────┬───────────┘  │
│        │                │                     │              │
│  ┌─────▼────────────────▼─────────────────────▼───────────┐  │
│  │              业务逻辑层 (Service)                        │  │
│  │    失物管理 │ 招领管理 │ 对话历史 │ 智能匹配            │  │
│  └────────────────────┬───────────────────────────────────┘  │
│                       │                                      │
│  ┌────────────────────▼───────────────────────────────────┐  │
│  │              数据持久层 (MyBatis-Plus + Redis)           │  │
│  └────────────────────┬──────────┬────────────────────────┘  │
│                       │          │                            │
┌───────────────────────▼──────────▼──────────────────────────┐
│  MySQL 8.0              │        Redis 7.x                   │
│  (失物/招领/聊天表)      │        (会话缓存/记忆存储)         │
└─────────────────────────┴───────────────────────────────────┘
```

---

## 🛠️ 技术栈详情

### 后端技术栈
| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 21 LTS | 开发语言（最新长期支持版本）|
| Spring Boot | 3.5.13 | 应用框架核心 |
| MyBatis-Plus | 3.5.7 | ORM 数据访问层 |
| LangChain4j | 1.14.1 | AI 大模型集成框架 |
| MySQL Connector | 8.0.33 | 数据库驱动 |
| Hutool | 5.8.40 | Java 工具类库 |
| Spring Data Redis | 3.5.x | 缓存与会话存储 |
| Spring WebSocket | 3.5.x | 实时双向通信 |

### 前端技术栈
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue.js | 3.5.13 | 渐进式前端框架 |
| TypeScript | 5.7.2 | 类型安全的 JavaScript 超集 |
| Vite | 6.2.0 | 下一代前端构建工具 |
| Pinia | 3.0.2 | 状态管理（Vue Store）|
| Vue Router | 4.5.0 | 单页面路由管理 |
| Vue DevUI | 1.6.32 | 企业级 UI 组件库 |
| Vue i18n | 11.1.2 | 国际化多语言支持 |
| Sass | 1.89.2 | CSS 预处理器 |
| OpenAI SDK | 5.3.0 | AI 接口客户端 |

### AI 模型支持
| 模型名称 | 提供商 | 特点 |
|----------|--------|------|
| DeepSeek V4 Pro | DeepSeek | 高性能推理模型，性价比优异 |
| Qwen Max | 阿里云百炼 | 中文理解能力强劲 |
| Qwen Plus | 阿里云百炼 | 轻量级深度思考场景 |

---

## 🚀 快速开始

### 环境要求

- **JDK**: 21+ ([下载地址](https://adoptium.net/))
- **Node.js**: 18+ ([下载地址](https://nodejs.org/))
- **MySQL**: 8.0+ ([下载地址](https://dev.mysql.com/downloads/))
- **Redis**: 7.x+ ([下载地址](https://redis.io/download))
- **pnpm**: 10.x (`npm install -g pnpm`)

### 1️⃣ 克隆项目

```bash
git clone https://github.com/YOUR_USERNAME/CampusLostFound.git
cd CampusLostFound
```

### 2️⃣ 初始化数据库

在 MySQL 中执行 SQL 脚本：

```bash
mysql -u root -p < sql/campuslostfound.sql
mysql -u root -p < sql/test-data.sql  # 可选：导入测试数据
```

> 这将创建 `lostfound` 数据库及以下三张核心表：
> - `lost_item` - 失物登记表
> - `found_item` - 招领登记表
> - `chat_his_msg` - 对话历史表

### 3️⃣ 配置后端

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lostfound?serverTimezone=Asia/Shanghai...
    username: your_username
    password: your_password
  data:
    redis:
      host: 127.0.0.1
      port: 6379

langchain4j:
  community:
    dashscope:
      chat-model:
        api-key: ${LLM_API_KEY}  # 从环境变量读取

deepseek:
  api-key: ${DEEPSEEK_API_KEY}  # 从环境变量读取
  base-url: https://api.deepseek.com
  model-name: deepseek-v4-pro
```

设置环境变量：

```bash
# Linux/Mac
export LLM_API_KEY="your_dashscope_api_key"
export DEEPSEEK_API_KEY="your_deepseek_api_key"

# Windows (CMD)
set LLM_API_KEY=your_dashscope_api_key
set DEEPSEEK_API_KEY=your_deepseek_api_key
```

### 4️⃣ 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

后端将在 **http://localhost:8000** 启动。

### 5️⃣ 安装并启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

前端开发服务器将在 **http://localhost:5173** 启动（Vite 默认端口）。

---

## 📁 项目结构

```
CampusLostFound/
├── backend/                          # Spring Boot 后端项目
│   ├── pom.xml                       # Maven 依赖配置
│   └── src/main/java/fun/xingji/campuslostfound/
│       ├── CampusLostFoundApplication.java   # 启动类
│       ├── business/                 # 业务层
│       │   ├── controller/           # RESTful API 控制器
│       │   └── service/              # 业务逻辑实现
│       ├── llm/                      # AI 大模型集成
│       │   ├── aiservice/            # AI 助手服务（DeepSeek/Qwen）
│       │   ├── reasoning/            # 深度推理引擎
│       │   ├── store/                # 会话存储（Redis）
│       │   └── tools/                # 函数调用工具
│       ├── model/                    # 数据传输对象（DTO）
│       ├── persist/                  # 持久层
│       │   ├── domain/               # 数据库实体
│       │   └── mapper/               # MyBatis Mapper
│       └── sys/                      # 系统组件（AOP日志等）
│
├── frontend/                         # Vue 3 前端项目
│   ├── package.json                  # Node.js 依赖配置
│   ├── vite.config.ts                # Vite 构建配置
│   ├── tsconfig.json                 # TypeScript 编译选项
│   └── src/
│       ├── App.vue                   # 根组件
│       ├── main.ts                   # 入口文件
│       ├── api/                      # API 请求封装
│       ├── components/               # 公共组件
│       ├── store/                    # Pinia 状态管理
│       ├── style.scss                # 全局样式
│       ├── types/                    # TypeScript 类型定义
│       ├── utils/                    # 工具函数
│       └── view/                     # 页面视图
│           ├── chat-view/            # 聊天主界面
│           ├── chat-process/         # 对话流程展示
│           ├── chat-setting/         # 聊天设置面板
│           ├── chat-model/           # 模型选择器
│           ├── history/              # 历史记录
│           ├── knowledge/            # 知识库
│           ├── layout/               # 布局容器
│           ├── navbar/               # 导航栏
│           ├── welcome/              # 欢迎页
│           └── ...                   # 其他视图组件
│
├── sql/                              # 数据库脚本
│   ├── campuslostfound.sql           # 建表语句（必选）
│   └── test-data.sql                 # 测试数据（可选）
│
├── .gitignore                        # Git 忽略规则
└── README.md                         # 项目文档（本文件）
```

---

## 📡 API 接口文档

### 核心接口列表

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| `POST` | `/api/lost/register` | 登记丢失物品 | 否 |
| `POST` | `/api/found/register` | 登记拾得物品 | 否 |
| `GET` | `/api/lost/list` | 查询失物列表 | 否 |
| `GET` | `/api/found/list` | 查询招领列表 | 否 |
| `WS` | `/ws/chat` | WebSocket 聊天连接 | 否 |

### 示例请求

#### 登记失物

```bash
curl -X POST http://localhost:8000/api/lost/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "张三",
    "phone": "13800138000",
    "lostName": "Apple AirPods Pro",
    "lostDateTime": "2025-01-14 15:30:00",
    "lostLocation": "图书馆三楼自习室",
    "lostDescription": "白色款，带个性化刻字"
  }'
```

#### WebSocket 连接示例

```javascript
const ws = new WebSocket('ws://localhost:8000/ws/chat');

ws.onopen = () => {
  ws.send(JSON.stringify({
    message: '我在图书馆丢了一副白色AirPods，能帮我查一下吗？',
    chatId: 'user-session-123'
  }));
};

ws.onmessage = (event) => {
  const response = JSON.parse(event.data);
  console.log('AI 回复:', response.message);  // 流式输出
};
```

> 📌 **完整 API 文档** 可通过 Swagger UI 访问（如已配置）：`http://localhost:8000/swagger-ui.html`

---

## 🎨 界面预览

### 主要功能界面

| 功能 | 描述 |
|------|------|
| 💬 **智能对话** | 与 AI 助手进行自然语言交互，描述失物特征获取智能推荐 |
| 📋 **失物列表** | 浏览所有已登记的失物信息，支持筛选和搜索 |
| 🎯 **招领广场** | 查看拾得物品信息，快速联系拾得人 |
| 📜 **历史记录** | 查看完整的对话历史，支持回溯和继续对话 |
| ⚙️ **模型设置** | 切换不同的 AI 模型，调整参数配置 |
| 🌐 **多语言** | 中英文界面一键切换 |

> ✨ *截图即将添加...*

---

## 📦 生产部署

### Docker 部署（推荐）

```bash
# 构建镜像
docker build -t campus-lost-found:v1 .

# 使用 docker-compose 一键启动
docker-compose up -d
```

### 手动部署

1. **构建前端**
   ```bash
   cd frontend && pnpm build
   ```
   将生成的 `dist/` 目录部署到 Nginx。

2. **打包后端**
   ```bash
   cd backend && mvn clean package -DskipTests
   ```
   运行 JAR 文件：
   ```bash
   java -jar target/CampusLostFound-1.0-SNAPSHOT.jar
   ```

3. **Nginx 反向代理配置**

   ```nginx
   server {
       listen 80;
       server_name your-domain.com;

       location / {
           root /path/to/dist;
           try_files $uri $uri/ /index.html;
       }

       location /api/ {
           proxy_pass http://localhost:8000;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }

       location /ws/chat {
           proxy_pass http://localhost:8000;
           proxy_http_version 1.1;
           proxy_set_header Upgrade $http_upgrade;
           proxy_set_header Connection "upgrade";
       }
   }
   ```

---

## 🔧 开发指南

### 代码规范

- **后端**: 遵循 Alibaba Java Coding Guidelines
- **前端**: 遵循 Vue 3 Composition API 最佳实践 + ESLint 规则
- **提交规范**: 使用 Conventional Commits 格式（feat/fix/docs/refactor/chore/style/test）

### 本地开发调试

```bash
# 后端热重载（IDEA 中运行 main 方法即可）
# 前端热重载（已内置 Vite HMR）
cd frontend && pnpm dev

# 查看后端 SQL 日志（已在 application.yml 开启）
# mybatis-plus.configuration.log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

### 运行测试

```bash
# 后端单元测试
cd backend && mvn test

# 前端测试（TODO: 待补充测试用例）
cd frontend && pnpm test
```

---

## 📈 性能优化建议

- [ ] 引入 Redis 缓存热点数据（失物列表/招领列表）
- [ ] 数据库索引优化（location/description 字段全文检索）
- [ ] 前端路由懒加载 + 组件按需引入
- [ ] 图片上传至 OSS（减少服务器压力）
- [ ] AI 响应结果本地缓存（相同问题避免重复调用）
- [ ] WebSocket 连接池管理与心跳检测

---

## 🗺️ 路线图

### v1.1（计划中）
- [ ] 用户认证与权限管理系统（JWT/OAuth2）
- [ ] 图片上传与展示功能（失物照片）
- [ ] 地点地图可视化标注
- [ ] 微信小程序接入

### v1.2（远期规划）
- [ ] 多校联盟跨校区失物共享
- [ ] 物品相似度图像识别（CV 技术）
- [ ] 智能通知推送（短信/邮件/微信模板消息）
- [ ] 数据统计与分析看板

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 打开 Pull Request

### 代码贡献规范

- 保持代码格式一致（遵循 Prettier + EditorConfig）
- 新增功能需附带单元测试
- 更新 README 中的相关文档
- Commit Message 请使用中文或英文，保持清晰简洁

---

## 📄 开源协议

本项目采用 [MIT License](LICENSE) 开源协议。

```
MIT License

Copyright (c) 2025 XingJi-love

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```

---

## 🙏 致谢

- **[Spring Boot](https://spring.io/projects/spring-boot)** - 强大的企业级应用框架
- **[Vue.js](https://vuejs.org/)** - 渐进式 JavaScript 框架
- **[LangChain4j](https://docs.langchain4j.dev/)** - 优秀的 Java AI 集成框架
- **[DeepSeek](https://deepseek.com/)** - 高性能开源大语言模型
- **[阿里云百炼](https://bailian.console.aliyun.com/)** - 通义千问模型服务平台
- **[MyBatis-Plus](https://baomidou.com/)** - 简洁高效的 ORM 框架
- **[Vue DevUI](https://github.com/DevCloudFE/devui-vue)** - 企业级 UI 组件库

---

## 📮 联系方式

- **作者**: XingJi-love
- **邮箱**: 3968523679@qq.com
- **GitHub Issues**: [提交 Issue](https://github.com/YOUR_USERNAME/CampusLostFound/issues)

---

<div align="center">

**如果这个项目对你有帮助，请给一个 ⭐ Star 支持一下！**

Made with ❤️ by XingJi-love

</div>
