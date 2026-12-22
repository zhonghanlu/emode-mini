# emode-framework

基于 **Spring Boot 2.7 + MyBatis-Plus + Sa-Token + Redis + Undertow** 与 **Vue 3 + TypeScript + Vite 5 + Ant Design Vue 4** 的前后端分离后台管理框架。

## 特性

- **开箱即用的后台基础能力**：用户、角色、权限（菜单/按钮）、参数配置、文件管理、登录日志、操作日志、站内信、个人中心
- **RBAC 动态权限**：后端接口使用 `@SaCheckPermission`，前端菜单与按钮权限由后端动态下发
- **多端 Token**：支持 `PC`、`MANAGER`、`MINI` 三端登录与独立续期策略
- **统一响应与异常处理**：统一 `Restful<T>` 响应、业务异常、全局异常处理、参数校验
- **框架能力 AOP**：操作日志（事件解耦）、请求日志、接口限流、防重复提交
- **插件化架构**：微信、短信、MinIO、AI、go-judge 独立 Maven 模块，按需引入
- **代码生成器**：读取数据库表结构，一键预览/下载符合项目分层的后端 CRUD 代码与前端页面
- **CRUD 模板**：内置一套完整的“示例实体 + 领域服务 + Biz + Controller + 前端页面”，复制即可开发新业务
- **现代化前端**：Vue 3 + TS + Pinia + vue-router + Ant Design Vue，内置表格分页、弹窗表单、文件上传等通用组件

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 2.7.18、Undertow、Maven 多模块 |
| 持久层 | MyBatis-Plus 3.5.6、HikariCP、dynamic-datasource |
| 权限认证 | Sa-Token 1.37（JWT Simple）、RBAC |
| 缓存/锁 | Redis、Redisson、lock4j |
| 对象映射 | MapStruct、Jackson |
| 加密 | 国密 SM2 / SM3 / SM4、BCProv |
| 接口文档 | Knife4j（OpenAPI 3） |
| 前端 | Vue 3.4、TypeScript 5、Vite 5、Pinia 2、vue-router 4、Ant Design Vue 4、axios、vue-request |
| 运行环境 | JDK 8、MySQL 8、Redis 5+、Node.js 18+ |

## 项目结构

### 后端

```
emode-framework
├── emode-app                  # 启动与接口暴露层：Controller、配置、插件装配
├── emode-biz                  # 顶层业务编排（Biz）：系统业务 + 示例业务
├── emode-example              # CRUD 模板示例领域层：Entity/Mapper/Service/DTO/VO/MapStruct
├── emode-core                 # 核心配置与 AOP：Sa-Token、MyBatis-Plus、Jackson、全局异常、限流等
├── emode-common               # 通用工具、常量、枚举、统一响应、事件模型、国密工具
├── emode-sys-auth             # 认证授权领域服务：用户、角色、权限及关联表
├── emode-sys-base             # 系统基础领域服务：参数配置、登录/操作日志、站内信
├── emode-sys-file             # 文件记录领域服务
├── emode-sys-gen              # 代码生成领域服务：读取表元数据、Freemarker 模板渲染、zip 打包
├── emode-plugin-wx            # 微信插件：AccessToken、公众号/小程序消息、微信支付 v3
├── emode-plugin-sms           # 阿里云短信插件
├── emode-plugin-minio         # MinIO 对象存储插件
├── emode-plugin-ai            # DeepSeek 流式对话插件 + IP 黑名单
├── emode-plugin-judge         # go-judge 判题服务客户端插件
├── sql/初始化/emode_framework.sql  # 框架初始化 SQL
└── web/emode-web              # 管理后台前端
```

**依赖方向**：`emode-app → emode-biz → emode-example / emode-plugin-* → emode-core / emode-sys-* → emode-common`

分层约定（沿用原项目）：

- **Controller** 放在 `emode-app`（`com.emode.web.controller.*`）
- **顶层业务编排（Biz）** 放在 `emode-biz`（`com.emode.biz.*`）
- **领域服务/数据访问** 放在 `emode-example` 或 `emode-sys-*`（`com.emode.<domain>.mapper / service / model`）
- **插件** 放在 `emode-plugin-*`，在 `emode-app/pom.xml` 引入即启用

### 前端

```
web/emode-web
├── src
│   ├── api             # 接口封装：system 系统管理、login 登录、example 示例
│   ├── components      # 通用组件：PageWithSearch、UploadFile、IconSelect 等
│   ├── directive       # v-hasPermi 权限指令等
│   ├── layout          # 布局与侧边栏
│   ├── router          # 静态路由 + dynamicRoutes 动态菜单映射
│   ├── store           # Pinia：用户、权限、系统配置等
│   ├── utils           # request、常量、字典转换、工具函数
│   └── views           # 页面：system 系统管理、example 示例、login/error 等
├── .env.development / .env.production / .env.staging
└── vite.config.ts
```

动态菜单来自后端接口 `/sys-auth/user-detail-router`，前端 `router/index.js` 中的 `dynamicRoutes` 通过菜单 `menuUrl` 与后端返回的路径进行匹配，跳转到对应页面组件。

## 功能清单

### 系统管理

- 用户管理：新增、编辑、删除、分页、重置密码、分配角色
- 角色管理：新增、编辑、删除、分页、角色授权
- 权限管理：目录 / 菜单 / 按钮三级权限树维护
- 参数配置：系统参数增删改查及缓存刷新
- 文件管理：文件上传、分页、下载、删除（MinIO 插件）
- 日志管理：登录登出日志、用户操作日志分页查询
- 站内信：发送、分页、详情、最新广播通知
- 代码生成：数据库表列表、字段查看、生成配置预览、zip 下载
- 个人中心：个人资料与密码修改

### 插件能力

| 插件 | 提供能力 | 配置前缀 |
| --- | --- | --- |
| `emode-plugin-ai` | `POST /plugin/ai/chat`（SSE 流式对话）、`/plugin/security/blacklist` IP 黑名单管理与过滤 | `plugin.ai.deepseek.*` |
| `emode-plugin-minio` | `MinIoUtil` 对象存储工具，供文件上传与业务使用 | `minio.*` |
| `emode-plugin-sms` | `SmsUtil`、`PhoneNumberUtil` | `sms.*` |
| `emode-plugin-wx` | `WxTokenService`、`WxMessageService`、`WxPayService` | `wx.*` |
| `emode-plugin-judge` | `GoJudgeClient.run()` / `deleteFile()` | `go-judge.*` |

## 快速开始

### 1. 环境要求

- JDK 8
- Maven 3.6+
- MySQL 8.0+
- Redis 5+
- Node.js 18+（前端）
- MinIO（仅使用文件上传 / MinIO 插件时需要）

### 2. 初始化数据库

```bash
# 创建数据库（库名默认 emode_framework，可按需修改）
mysql -uroot -p -e "CREATE DATABASE emode_framework DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

# 导入初始化脚本
mysql -uroot -p emode_framework < sql/初始化/emode_framework.sql
```

脚本包含 11 张系统表（`auth_user`、`auth_role`、`auth_permission`、`auth_user_role`、`auth_role_permission`、`sys_config`、`sys_file`、`sys_login_opt`、`sys_notice`、`sys_user_notice`、`sys_user_opt`）以及示例表 `ex_demo_item`，并初始化了系统菜单权限与示例菜单权限。

默认管理员账号：`admin` / `123456`，首次登录后请立即修改密码。

### 3. 配置环境变量

后端敏感配置均支持环境变量覆盖，可通过 IDE 启动参数或系统环境变量注入。核心变量如下：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | MySQL 地址、端口、库名 | `127.0.0.1` / `3306` / `emode_framework` |
| `DB_USERNAME` / `DB_PASSWORD` | MySQL 账号密码 | `root` / 空 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_DATABASE` / `REDIS_PASSWORD` | Redis 连接 | `127.0.0.1` / `6379` / `0` / 空 |
| `SERVER_PORT` | 服务端口（生产配置） | `18099` |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_ENDPOINT` | MinIO 连接 | `minioadmin` / `minioadmin` / `http://127.0.0.1:9000` |
| `MINIO_BUCKET` / `MINIO_STATIC_BUCKET` | 默认桶 / 静态资源桶 | `e-mode-bucket` / `e-mode-app-static` |
| `SA_TOKEN_JWT_SECRET` | Sa-Token JWT 密钥 | 生产环境必填 |
| `SM_CRYPTO_PUBLIC_KEY` / `SM_CRYPTO_PRIVATE_KEY` / `SM_CRYPTO_SM4_KEY` / `SM_CRYPTO_SM4_IV` | 国密 SM2/SM4 密钥 | 生产环境必填 |
| `DEEPSEEK_URL` / `DEEPSEEK_API_KEY` / `DEEPSEEK_MODEL` | AI 插件配置 | `https://api.deepseek.com/chat/completions` / 空 / `deepseek-chat` |
| `GO_JUDGE_URL` | go-judge 服务地址 | 空 |
| `WX_APP_ID`、`WX_MCH_ID`、`WX_SECRET`、`WX_GZH_APP_ID`、`WX_GZH_APP_SECRET`、`WX_SERIAL_NO`、`WX_API_V3`、`WX_PUBLIC_KEY_PATH`、`WX_PRIVATE_KEY_PATH`、`WX_NOTIFY_URL` | 微信插件配置 | 空 |
| `SMS_ENABLED`、`SMS_SIGN_NAME`、`SMS_ACCESS_KEY_ID`、`SMS_ACCESS_KEY_SECRET`、`SMS_TEMPLATE_*` | 短信插件配置 | `false` / `emode` / 空 |

后端配置文件位于 `emode-app/src/main/resources/`：

- `application.yml`：默认包含 `dev` 与 `hikari-dev`
- `application-dev.yml` / `application-prod.yml`：业务配置
- `application-hikari-dev.yml` / `application-hikari-prod.yml`：数据源配置

生产环境启动可指定 `--spring.profiles.active=prod` 并加载 `hikari-prod`（或在 `application.yml` 中调整 `spring.profiles.include`）。

### 4. 启动后端

```bash
# 构建
mvn clean package -DskipTests

# 运行（默认 dev 环境）
java -jar emode-app/target/emode-app.jar

# 生产环境示例
java -jar emode-app/target/emode-app.jar --spring.profiles.active=prod
```

接口文档（Knife4j）：<http://127.0.0.1:18099/doc.html>

在接口文档中登录后，可在全局 Header 中设置 `Authorization: Bearer <token>` 调用受保护接口。

### 5. 启动前端

```bash
cd web/emode-web
npm install
npm run dev          # 本地开发，默认代理 /dev-api -> http://127.0.0.1:18099
npm run build:prod   # 生产构建，产物在 dist/
npm run build:stage  # staging 环境构建
```

前端环境文件说明：

- `VITE_APP_TITLE`：系统标题
- `VITE_APP_BASE_API`：接口前缀（开发环境 `/dev-api`，生产 `/prod-api`）
- `VITE_APP_FILE_PREFIX`：MinIO 文件对外访问前缀，按实际部署修改
- `VITE_APP_SM2_PUBLIC_KEY`：SM2 公钥，必须与后端 `sm.crypto.public-key` 保持一致
- `VITE_APP_SM2_CIPHER_MODE`：SM2 密文模式（`1` 为 C1C3C2，`0` 为 C1C2C3）

## 多端 Token

- 用户类型枚举：`UserType`（`pc`、`manager`、`mini`）
- 登录：`LoginUtils.loginByDevice(loginUser, userType, deviceBy)`，Sa-Token 以 `userType + userId` 作为 loginId 区分不同端会话
- 续期：`SaTokenConfig` 根据用户类型读取 `token-renew.pc / manager / mini` 配置
  - 开发环境：`pc=7200`、`manager=7200`、`mini=86400`（秒）
  - 生产环境：`pc=7200`、`manager=7200`、`mini=604800`（秒）
- 前端保留 `UserTypeEnum`、`DeviceByEnum`，登录默认以 `manager + pc` 登录，可按端扩展

## CRUD 模板使用说明

示例功能：`DemoItem`，对应表 `ex_demo_item`，前端路径 `/example/demoItem/index`，后端接口前缀 `/example/demo-item`。

### 后端结构

```
emode-app/src/main/java/com/emode/web/controller/example/
└── DemoItemController.java              # /example/demo-item：add/update/del/page/detail/upload

emode-biz/src/main/java/com/emode/biz/example/
└── DemoItemBiz.java                     # 业务编排、事务、DTO/VO 转换

emode-example/src/main/java/com/emode/example/demo/
├── entity/DemoItem.java                 # 继承 CommonEntity（del_flag、create_by/time 等审计字段）
├── mapper/DemoItemMapper.java           # MyBatis-Plus BaseMapper
├── mapperstruct/DemoItemStructMapper.java
├── model/{dto,query,request,edit,vo}/   # 分层请求/响应模型
├── service/IDemoItemService.java + impl # 编码唯一校验、逻辑删除、分页
```

示例接口：

| 方法 | 路径 | 权限标识 | 操作日志 |
| --- | --- | --- | --- |
| POST | `/example/demo-item/add` | `example:demo:add` | 记录 |
| POST | `/example/demo-item/update` | `example:demo:edit` | 记录 |
| POST | `/example/demo-item/del` | `example:demo:remove` | 记录 |
| GET | `/example/demo-item/page` | `example:demo:query` | 不记录 |
| GET | `/example/demo-item/detail/{id}` | `example:demo:query` | 不记录 |
| POST | `/example/demo-item/upload` | `example:demo:add` | 记录 |

### 前端结构

- 列表页：`web/emode-web/src/views/example/demoItem/index.vue`
- 新增/编辑弹窗：`web/emode-web/src/views/example/demoItem/AddOrUpdate.vue`
- 接口与类型：`web/emode-web/src/api/example/demoItem/demoItem.ts`、`demoItem.d.ts`
- 动态路由：`web/emode-web/src/router/index.js` 中 `/example/demoItem/index`
- 菜单与按钮权限种子数据：`sql/初始化/emode_framework.sql` 中 `id = 8 / 132 / 1100~1103`

### 复制为新业务模块的步骤

1. 复制领域层结构到新的包或模块（`entity`、`mapper`、`mapperstruct`、`model`、`service`），替换 `DemoItem` 命名与表名；
2. 在 `emode-biz` 中编写 `XxxBiz` 业务编排，在 `emode-app` 中编写 `XxxController`，替换权限标识；
3. 如新建独立 Maven 模块，在 `emode-biz/pom.xml` 与 `emode-app/pom.xml` 引入，并确认 `ModeApplication` 的 `scanBasePackages` 与 `@MapperScan` 能覆盖对应包；
4. 在数据库补充菜单/按钮权限数据，并在前端 `dynamicRoutes`、`views/`、`api/` 中新增对应页面与接口；
5. 页面上使用 `v-hasPermi` 或 `PermissionKeysEnum` 控制按钮权限。

## 代码生成器

系统管理下内置「代码生成」页面（接口前缀 `/sys-gen`，权限标识 `system:gen:list/query/download`）：

| 接口 | 说明 |
| --- | --- |
| `GET /sys-gen/table/page` | 分页查询当前数据库表信息 |
| `GET /sys-gen/column/list?tableName=xxx` | 查询表字段信息 |
| `POST /sys-gen/preview` | 按配置预览生成的全部文件内容 |
| `POST /sys-gen/download` | 下载代码 zip 压缩包 |

生成规则与项目现有分层保持一致：

- 领域层（entity / mapper / mapperstruct / model / service）输出到配置的 `packageName` 下
- 顶层 Biz 输出到 `com.emode.biz.<moduleName>`
- Controller 输出到 `com.emode.web.controller.<moduleName>`
- 前端输出 api（`.ts` / `.d.ts`）与列表页、新增编辑弹窗（`views/<module>/<business>/`）
- 自动忽略 `del_flag`、`create_by`、`create_time`、`update_by`、`update_time` 审计字段（实体继承 `CommonEntity`）
- 遇到 text/blob/json 字段时不会生成查询条件，blob 字段不生成表单输入

操作步骤：

1. 在「代码生成」中按表名/注释搜索目标表，点击「生成代码」；
2. 填写模块名、业务名、类名、基础包名、权限前缀、接口路径等配置，可先「预览代码」确认；
3. 点击「下载代码」得到 zip 包，按 `backend/`、`frontend/` 目录合并到工程；
4. 在数据库补充菜单与按钮权限（可参考 `auth_permission` 中的 `system:gen:*` 与 `example:demo:*` 种子数据），并在前端 `dynamicRoutes` 中增加对应路由。

模板文件位于 `emode-sys-gen/src/main/resources/templates/gen/`，可自行修改后重新构建生效。

## 开发约定

- 统一响应使用 `Restful<T>`（`Restful.SUCCESS()` / `Restful.OBJECT(data)`）；
- 业务失败抛出 `EModeServiceException`，错误码见 `ErrorCodeConstant`（DB/BUSINESS/PARAM）；
- 枚举字段通过 `StringEnumTypeHandler` / `IntEnumTypeHandler` 与 `StringEnum` / `IntEnum` 映射，新增枚举需在 `MybatisPlusConfig` 中注册；
- 数据库表必须包含 `del_flag`、`create_time`、`update_time`、`create_by`、`update_by` 字段，主键统一 `bigint`，时间使用 `datetime`，详见 `MySQL规范文档.md`；
- 控制器写操作可按需加 `@OptLog`，查询/分页接口不加操作日志；
- 操作日志通过 `OptLogEvent` 事件由 `emode-biz` 中的监听器落库，`emode-core` 不直接依赖系统业务模块；
- 插件模块之间保持独立，仅依赖 `emode-common`（AI 插件额外使用基础系统能力），由 `emode-app` 统一装配。

## 安全说明

- 仓库中默认的国密密钥、JWT 密钥仅用于本地演示，生产环境必须通过环境变量替换：
  - 后端：`SA_TOKEN_JWT_SECRET`、`SM_CRYPTO_*`
  - 前端：同步更新 `.env.*` 中的 `VITE_APP_SM2_PUBLIC_KEY`
- 生产配置文件不包含明文数据库/Redis/MinIO 密码，请通过环境变量注入；
- 默认关闭登录验证码（`captcha.enabled=false`），生产环境建议开启；
- 请及时修改默认管理员密码，并按最小权限原则分配角色与按钮权限。

## 许可证

[Apache License 2.0](LICENSE.txt)
