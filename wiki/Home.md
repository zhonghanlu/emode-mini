# emode-framework Wiki

emode-framework 是一套基于 **Spring Boot 2.7 + MyBatis-Plus + Sa-Token + Redis + Undertow** 与 **Vue 3 + TypeScript + Vite 5 + Ant Design Vue 4** 的前后端分离后台管理框架，由 emode-mini 裁剪提取而来。

## 快速导航

### 入门

| 文档 | 内容 |
| --- | --- |
| [快速开始](快速开始.md) | 环境要求、数据库初始化、启动后端与前端 |
| [项目结构](项目结构.md) | 后端模块划分、依赖方向、分层约定、前端目录 |
| [配置与环境变量](配置与环境变量.md) | profile、数据源、插件配置、前端环境变量 |

### 开发

| 文档 | 内容 |
| --- | --- |
| [后端开发指南](后端开发指南.md) | 统一响应、实体与模型分层、Biz/Controller 写法、AOP 注解、开发规范 |
| [前端开发指南](前端开发指南.md) | 请求封装、登录加密、动态路由、权限指令、CRUD 页面写法 |
| [权限与多端登录](权限与多端登录.md) | RBAC、菜单权限、三端 Token、续期策略、登录流程 |
| [代码生成器](代码生成器.md) | 表元数据读取、模板渲染、预览与 zip 下载、模板扩展 |
| [CRUD 模板示例](CRUD模板示例.md) | `DemoItem` 前后端完整示例及复制步骤 |
| [功能插件](功能插件.md) | 微信、短信、MinIO、AI、go-judge 插件说明 |

### 规范与运维

| 文档 | 内容 |
| --- | --- |
| [数据库规范](数据库规范.md) | 库表字段规范、审计字段、逻辑删除、枚举存储、初始化表清单 |
| [部署与运维](部署与运维.md) | 构建、启动、脚本、监控指标、xxl-job、日志与生产注意事项 |
| [开发日志](开发日志.md) | 项目历史迭代记录 |

## 框架特性一览

- 后台基础能力：用户、角色、权限（目录/菜单/按钮）、参数配置、文件管理、登录日志、操作日志、站内信、个人中心、系统监控与在线用户强退
- RBAC 动态权限：`@SaCheckPermission` + 前端动态菜单/按钮权限
- 多端 Token：`pc`、`manager`、`mini` 三端登录与续期
- 统一响应 `Restful<T>`、全局异常处理、参数校验、国密 SM2/SM4
- AOP：操作日志（事件解耦）、请求日志、接口限流、防重复提交
- 插件化：微信 / 短信 / MinIO / AI / go-judge 独立 Maven 模块，按需引入
- 代码生成器：读取数据库表结构，生成符合当前项目分层的后端 CRUD 与前端页面
- CRUD 模板示例：完整演示领域层 + Biz + Controller + 前端页面
- 数据库迁移：Flyway 基线 + 增量脚本，启动自动执行，兼容已有库
- 可观测性与运维：Actuator + Prometheus、异步滚动日志、审计日志分离、xxl-job 分布式定时任务
- 质量与交付：单元测试、GitHub Actions CI、Maven Wrapper、Docker Compose 一键启动

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 2.7.18、Undertow、Maven 多模块 |
| 持久层 | MyBatis-Plus 3.5.6、HikariCP、dynamic-datasource |
| 权限认证 | Sa-Token 1.37（JWT Simple）、RBAC |
| 缓存/锁 | Redis、Redisson、lock4j |
| 对象映射 | MapStruct、Jackson |
| 加密 | 国密 SM2 / SM3 / SM4、BCProv、Hutool |
| 接口文档 | Knife4j（OpenAPI 3） |
| 前端 | Vue 3.4、TypeScript 5、Vite 5、Pinia 2、vue-router 4、Ant Design Vue 4、axios、vue-request |
| 运行环境 | JDK 8、MySQL 8、Redis 5+、Node.js 18+ |
| 数据库迁移 | Flyway 8.5（`flyway-core` + `flyway-mysql`） |
| 测试与 CI | JUnit 5、Mockito 4.5、AssertJ、GitHub Actions、Maven Wrapper 3.9.9 |
| 部署 | Docker 多阶段构建、Docker Compose、Nginx |
