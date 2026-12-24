# emode-framework

基于 **Spring Boot 2.7 + MyBatis-Plus + Sa-Token + Redis + Undertow** 与 **Vue 3 + TypeScript + Vite 5 + Ant Design Vue 4** 的前后端分离后台管理框架。

## 文档

完整文档已整理为 Wiki，入口见 [wiki/Home.md](wiki/Home.md)（侧边栏导航见 [wiki/_Sidebar.md](wiki/_Sidebar.md)）。

### 入门

| 文档 | 内容 |
| --- | --- |
| [快速开始](wiki/快速开始.md) | 环境要求、数据库初始化、启动后端与前端 |
| [项目结构](wiki/项目结构.md) | 后端模块划分、依赖方向、分层约定、前端目录 |
| [配置与环境变量](wiki/配置与环境变量.md) | profile、数据源、插件配置、前端环境变量 |

### 开发

| 文档 | 内容 |
| --- | --- |
| [后端开发指南](wiki/后端开发指南.md) | 统一响应、实体与模型分层、Biz/Controller 写法、AOP 注解、开发规范 |
| [前端开发指南](wiki/前端开发指南.md) | 请求封装、登录加密、动态路由、权限指令、CRUD 页面写法 |
| [权限与多端登录](wiki/权限与多端登录.md) | RBAC、菜单权限、三端 Token、续期策略、登录流程 |
| [代码生成器](wiki/代码生成器.md) | 表元数据读取、模板渲染、预览与 zip 下载、模板扩展 |
| [CRUD 模板示例](wiki/CRUD模板示例.md) | `DemoItem` 前后端完整示例及复制步骤 |
| [功能插件](wiki/功能插件.md) | 微信、短信、MinIO、AI、go-judge 插件说明 |

### 规范与运维

| 文档 | 内容 |
| --- | --- |
| [数据库规范](wiki/数据库规范.md) | 库表字段规范、审计字段、逻辑删除、枚举存储、Flyway 迁移规范 |
| [部署与运维](wiki/部署与运维.md) | 构建、启动、Docker 一键部署、CI、脚本、监控指标、xxl-job、日志与生产注意事项 |
| [开发日志](wiki/开发日志.md) | 项目历史迭代记录 |

## 框架特性

- **后台基础能力**：用户、角色、权限（目录/菜单/按钮）、参数配置、文件管理、登录日志、操作日志、站内信、个人中心、系统监控与在线用户强退
- **RBAC 动态权限**：`@SaCheckPermission` + 前端动态菜单与按钮权限
- **多端 Token**：`pc`、`manager`、`mini` 三端登录与独立续期策略
- **统一响应与异常处理**：`Restful<T>`、业务异常、全局异常处理、参数校验
- **AOP 能力**：操作日志（事件解耦）、请求日志、接口限流、防重复提交
- **插件化架构**：微信、短信、MinIO、AI、go-judge 独立 Maven 模块，按需引入
- **代码生成器**：读取数据库表结构，生成符合项目分层的 CRUD 代码与前端页面
- **CRUD 模板**：完整示例（领域层 + Biz + Controller + 前端页面），复制即可开发新业务
- **数据库版本迁移**：Flyway 基线 + 增量脚本（`sql/migration/`），启动自动迁移，兼容已有库
- **可观测性与运维**：Actuator + Micrometer/Prometheus 指标与健康探针、Logback 异步滚动日志、系统日志与审计日志分离、xxl-job 分布式定时任务、在线用户查看/强退
- **质量保障**：JUnit 5 + Mockito 单元测试、GitHub Actions CI（后端 `./mvnw verify` + 前端 lint/build）
- **容器化部署**：`deploy/` 统一管理 Docker 与脚本，`docker compose -f deploy/docker-compose.yml up` 一键启动 MySQL / Redis / MinIO / 后端 / 前端

## 快速开始

### 一键启动（Docker Compose）

```bash
docker compose -f deploy/docker-compose.yml up -d --build
```

启动后访问前端 <http://localhost>、后端接口文档 <http://localhost:18099/doc.html>。默认管理员：`admin` / `123456`（建议登录后及时修改初始密码）。详见 [部署与运维](wiki/部署与运维.md#docker-compose-一键启动)。

### 本地运行

```bash
# 1. 创建数据库（启动时 Flyway 自动执行 sql/migration 下的迁移脚本）
mysql -uroot -p -e "CREATE DATABASE emode_framework DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

# 2. 构建并启动后端（默认 dev 环境）
./mvnw clean package -DskipTests
java -jar emode-app/target/emode-app.jar

# 3. 启动前端
cd web/emode-web
npm install
npm run dev
```

默认管理员账号：`admin` / `123456`（建议登录后及时修改初始密码）。接口文档：<http://127.0.0.1:18099/doc.html>

环境要求与详细配置见 [快速开始](wiki/快速开始.md) 与 [配置与环境变量](wiki/配置与环境变量.md)。

## 项目结构

```
emode-framework
├── emode-app                  # 启动与接口暴露层：Controller、配置、插件装配
├── emode-biz                  # 顶层业务编排（Biz）：系统业务 + 示例业务 + xxl-job 任务处理器
├── emode-example              # CRUD 模板示例领域层：Entity/Mapper/Service/DTO/VO/MapStruct
├── emode-core                 # 核心配置与 AOP：Sa-Token、MyBatis-Plus、Jackson、全局异常、限流、xxl-job 执行器等
├── emode-common               # 通用工具、常量、枚举、统一响应、事件模型、国密工具
├── emode-sys-auth             # 认证授权领域服务：用户、角色、权限及关联表
├── emode-sys-base             # 系统基础领域服务：参数配置、登录/操作日志、站内信
├── emode-sys-file             # 文件记录领域服务
├── emode-sys-gen              # 代码生成领域服务：表元数据、Freemarker 模板渲染、zip 打包
├── emode-plugin-wx            # 微信插件
├── emode-plugin-sms           # 阿里云短信插件
├── emode-plugin-minio         # MinIO 对象存储插件
├── emode-plugin-ai            # DeepSeek 流式对话插件 + IP 黑名单
├── emode-plugin-judge         # go-judge 判题服务客户端插件
├── sql/migration              # Flyway 数据库迁移脚本（V1__baseline.sql 基线 + V{n}__*.sql 增量）
├── deploy                     # 发布与部署：docker-compose、Dockerfile、nginx.conf、启停/监控脚本
│   ├── docker-compose.yml     # 完整环境编排：MySQL / Redis / MinIO / 后端 / 前端
│   ├── docker/                # backend.Dockerfile、frontend.Dockerfile、nginx.conf
│   └── scripts/               # deploy.sh、monitor.sh、linux_crontab.sh
├── .dockerignore              # Docker 构建上下文忽略规则（构建上下文为仓库根目录）
├── .github/workflows          # GitHub Actions CI（后端测试构建 + 前端 lint/构建）
├── mvnw / mvnw.cmd            # Maven Wrapper（Maven 3.9.9）
└── web/emode-web              # 管理后台前端
```

依赖方向：`emode-app → emode-biz → emode-example / emode-plugin-* → emode-core / emode-sys-* → emode-common`。详细分层与目录说明见 [项目结构](wiki/项目结构.md)。

## 安全说明

默认国密密钥与 JWT 密钥仅用于本地演示，生产环境必须通过环境变量替换：`SA_TOKEN_JWT_SECRET`、`SM_CRYPTO_*`，并同步更新前端 `.env.*` 中的 `VITE_APP_SM2_PUBLIC_KEY`。其他生产注意事项见 [部署与运维](wiki/部署与运维.md)。

## 许可证

[Apache License 2.0](LICENSE.txt)
