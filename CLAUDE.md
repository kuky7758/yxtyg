# 一线体验官专项数据分析系统（yxtyg）

## 项目总览

本项目是江苏移动省公司一线体验官专项的数据分析平台，采用前后端分离的单体架构。

当前项目处于 AICoding 培训阶段，在现有系统（体验官管理、工单、评审、转培）基础上，需要开发**工作量核定管理系统**。培训任务文档见根目录 [需求文档.md](需求文档.md)。

## 文档索引

| 文档 | 路径 | 内容 |
|------|------|------|
| 业务上下文 | [docs/business-context.md](docs/business-context.md) | 原项目背景 + 培训任务（工作量核定管理系统）需求 |
| 原系统需求 | [docs/需求文档.md](docs/需求文档.md) | 四大模块的详细功能需求（体验官/工单/评审/转培） |
| 设计文档 | [docs/设计文档.md](docs/设计文档.md) | 系统架构、数据库表结构、接口设计、前端页面结构 |
| 开发文档 | [docs/开发文档.md](docs/开发文档.md) | 项目结构、开发规范、部署说明、常见问题 |
| 后端初始化 | [yxtyg-admin/INIT.md](yxtyg-admin/INIT.md) | 后端启动指南、数据库初始化步骤、接口分组、已知注意点 |
| 前端初始化 | [yxtyg-web/INIT.md](yxtyg-web/INIT.md) | 前端启动指南、页面模块、请求约定、联调自检 |
| 培训任务文档 | [需求文档.md](需求文档.md) | 环境准备 + 工作量核定管理系统完整需求 |

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 前端框架 | Vue 2 + Vue Router + Vuex | 2.6.14 |
| UI 组件库 | Element UI | 2.15.13 |
| 图表 | ECharts | 6.0.0 |
| 构建工具 | Vue CLI (Webpack) | 5.0.0 |
| 后端框架 | Spring Boot | 2.7.18 |
| ORM | MyBatis Plus | 3.5.3.1 |
| 数据库 | MySQL | 8.x |
| 缓存 | Redis | 6.x+ |
| Excel 处理 | EasyExcel | 3.1.1 |
| 工具类 | Hutool | 5.8.11 |

## 项目结构

```
yxtyg/
├── yxtyg-web/              # Vue 2 前端
│   ├── src/
│   │   ├── api/            # API 接口封装
│   │   ├── views/          # 页面组件
│   │   ├── utils/request.js # Axios 封装
│   │   └── router/index.js # 路由配置
│   ├── vue.config.js       # 开发代理：/api → localhost:10010
│   └── package.json
├── yxtyg-admin/            # Spring Boot 后端
│   ├── src/main/java/com/jscm/yxtyg/
│   │   ├── controller/     # 控制器
│   │   ├── service/        # 服务层
│   │   ├── mapper/         # Mapper 接口
│   │   ├── entity/         # 实体类
│   │   ├── dto/            # 数据传输对象
│   │   └── vo/             # 视图对象
│   ├── src/main/resources/
│   │   ├── application.yml # 主配置（数据库、Redis、AI）
│   │   ├── mapper/         # XML 映射文件
│   │   └── db/             # 数据库初始化脚本
│   └── pom.xml
└── docs/                   # 项目文档
```

## 启动命令

```bash
# 1. 启动依赖容器
docker start local-mysql local-redis

# 2. 启动后端（端口 10010）
cd yxtyg-admin
mvn spring-boot:run

# 3. 启动前端（端口 10011）
cd yxtyg-web
npm run serve
```

访问地址：**http://localhost:10011/**

后端自检接口：`GET http://localhost:10010/api/dashboard/overview`

## 关键配置

| 配置项 | 文件路径 | 说明 |
|--------|----------|------|
| 后端主配置 | `yxtyg-admin/src/main/resources/application.yml` | MySQL、Redis、AI 服务地址 |
| 前端代理 | `yxtyg-web/vue.config.js` | /api → localhost:10010 |
| 数据库脚本 | `yxtyg-admin/src/main/resources/db/init_final.sql` | 全新库初始化 |
| 补充脚本 | `docs/update_agent_user_prompt.sql` | agent_config 缺少字段补充 |

### 当前本地配置（已调整）

- MySQL：`jdbc:mysql://127.0.0.1:3306/yxtyg_db`，root / 123456
- Redis：`127.0.0.1:6379`
- AI Ollama：`http://gugang.i234.me:11868`（外网，基础功能不依赖）

## 主要接口分组

- `/api/dashboard` — 月度看板
- `/api/experimenter` — 体验官管理
- `/api/workorder` — 工单导入、详情、删除
- `/api/review` — 评审纪要
- `/api/training` — 转培上报、截图读取
- `/api/model-config` — 模型配置
- `/api/agent-config` — 智能体参数
- `/api/ai` — AI 解析接口

## 关键约定

- 统一响应格式：`{ code, message, data }`，业务成功码固定为 `200`
- 接口前缀：`/api`
- 逻辑删除字段：`deleted`（1-删除，0-未删除）
- 代码注释使用中文（专有名词除外）
- 类名大驼峰，方法名小驼峰，常量全大写下划线
