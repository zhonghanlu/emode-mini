# emode-framework

基于 Spring Boot 2.7 + MyBatis-Plus + Sa-Token + Redis + Undertow 与 Vue 3 + TypeScript + Vite + Ant Design Vue 的前后端分离后台管理框架，由 emode-mini 裁剪提取而来。

- 后端包名统一为 `com.emode`
- 通用后台能力（RBAC、多端登录、参数配置、文件、日志、站内信）内置于框架模块
- 微信、短信、MinIO、AI、go-judge 拆分为独立 Maven 插件，按需引入
- 内置一套前后端 CRUD 模板（`emode-example` 领域层 + `emode-biz` 业务编排 + `emode-app` Controller + 前端 `views/example/demoItem`）

## 一、模块结构

### 后端

| 模块 | 说明 |
| --- | --- |
| `emode-common` | 通用工具、常量、枚举、异常、统一响应 `Restful`、国密工具、Redis/线程池/MyBatis 公共封装、操作日志事件 `OptLogEvent` |
| `emode-core` | 框架核心：AOP（请求日志、操作日志、限流、防重提交）、Sa-Token 配置与多端续期、MyBatis-Plus 配置、Jackson/Undertow/WebMvc 配置、全局异常处理 |
| `emode-sys-auth` | 认证授权基础服务：`auth_user`、`auth_role`、`auth_permission` 及关联表 |
| `emode-sys-base` | 系统基础服务：参数配置、登录/操作日志、站内信 |
| `emode-sys-file` | 文件记录服务：`sys_file` |
| `emode-biz` | 顶层业务编排：用户/角色/权限/参数/公告/文件、登录注册、操作日志事件监听、示例模块 `DemoItemBiz` |
| `emode-example` | CRUD 模板示例的领域层（Service/Mapper/Entity/DTO/VO/Request/Edit + MapStruct），不含 Controller/Biz |
| `emode-plugin-wx` | 微信插件：AccessToken、公众号/小程序消息、微信支付 v3、退款、账单、加解密与签名 |
| `emode-plugin-sms` | 阿里云短信插件：`SmsUtil`、`SmsProperties`、手机号工具 |
| `emode-plugin-minio` | MinIO 对象存储插件：`MinIoUtil`、桶权限枚举 |
| `emode-plugin-ai` | DeepSeek 流式对话插件：SSE 对话接口、多轮历史缓存、IP 黑名单过滤器与管理接口 |
| `emode-plugin-judge` | go-judge 判题服务客户端插件：`GoJudgeClient`、参数/响应模型与默认资源配置 |
| `emode-app` | 启动与接口暴露层：系统管理 Controller、文件 Controller、示例 Controller、统一配置与插件装配 |

依赖方向：`app → biz → example/plugin → core/sys-* → common`；`core` 不再反向依赖 `sys-base`（操作日志通过 `OptLogEvent` 解耦，由 `biz` 监听落库）。

### 前端（`web/emode-web`）

- `src/views/system/**`：用户、角色、权限、参数配置、文件、登录日志、操作日志、站内信、个人中心
- `src/views/example/demoItem/**`：CRUD 模板示例页面
- `src/api/system/**`、`src/api/login/**`、`src/api/example/**`
- 动态菜单路由来自 `/sys-auth/user-detail-router`，通过 `dynamicRoutes` 与后端菜单 `menuUrl` 匹配
- 多端 token 相关枚举保留在 `src/api/login/login.d.ts`（`UserTypeEnum`、`DeviceByEnum`）

## 二、快速开始

### 1. 环境要求

- JDK 8
- Maven 3.6+
- MySQL 8.0+
- Redis 5+
- Node.js 18+（前端）
- MinIO（仅启用 `emode-plugin-minio` 时需要）

### 2. 初始化数据库

```sql
-- 新建数据库后执行
source sql/初始化/emode_framework.sql;
```

脚本包含 11 张系统表、`ex_demo_item` 示例表、系统菜单权限与 CRUD 示例菜单权限。
默认管理员：`admin` / `123456`（首次登录后请立即修改）。

### 3. 配置环境变量

后端配置位于 `emode-app/src/main/resources/application-*.yml`，敏感项均支持环境变量覆盖：

| 环境变量 | 说明 |
| --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` | MySQL 连接 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_DATABASE` / `REDIS_PASSWORD` | Redis 连接 |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_ENDPOINT` / `MINIO_BUCKET` / `MINIO_STATIC_BUCKET` | MinIO 插件 |
| `SM_CRYPTO_PUBLIC_KEY` / `SM_CRYPTO_PRIVATE_KEY` / `SM_CRYPTO_SM4_KEY` / `SM_CRYPTO_SM4_IV` | 国密密钥（生产必须替换） |
| `SA_TOKEN_JWT_SECRET` | Sa-Token JWT 密钥（生产必须替换） |
| `DEEPSEEK_URL` / `DEEPSEEK_API_KEY` / `DEEPSEEK_MODEL` | AI 插件 |
| `GO_JUDGE_URL` | 判题插件 |
| `WX_*` | 微信插件 |
| `SMS_*` | 短信插件 |

前端环境配置位于 `web/emode-web/.env.development`、`.env.production`、`.env.staging`：
- `VITE_APP_TITLE`：系统标题
- `VITE_APP_BASE_API`：接口前缀
- `VITE_APP_FILE_PREFIX`：MinIO 文件访问前缀
- `VITE_APP_SM2_PUBLIC_KEY`：SM2 公钥，需与后端 `sm.crypto.public-key` 一致

### 4. 启动后端

```bash
mvn clean package -DskipTests
java -jar emode-app/target/emode-app.jar
# 接口文档：http://127.0.0.1:18099/doc.html
```

开发环境默认激活 `dev` profile（`application.yml` 中 include `dev` 与 `hikari-dev`）；生产使用 `--spring.profiles.active=prod`（并调整 include 或启动参数加载 `hikari-prod`）。

### 5. 启动前端

```bash
cd web/emode-web
npm install
npm run dev        # 开发，代理 /dev-api -> http://127.0.0.1:18099
npm run build:prod # 生产构建
```

## 三、插件说明

插件以普通 Maven 模块形式提供，在 `emode-app/pom.xml` 中引入即启用，删除或注释对应依赖即关闭（相关 Controller/配置不会加载）。

| 插件 | 接口/能力 | 配置前缀 |
| --- | --- | --- |
| `emode-plugin-ai` | `POST /plugin/ai/chat`（SSE 流式对话）；`/plugin/security/blacklist` | `plugin.ai.deepseek.*` |
| `emode-plugin-minio` | `MinIoUtil`，供 `CommonFileBiz` 与 `FileController` 使用 | `minio.*` |
| `emode-plugin-sms` | `SmsUtil`、`PhoneNumberUtil` | `sms.*` |
| `emode-plugin-wx` | `WxTokenService`、`WxMessageService`、`WxPayService` | `wx.*` |
| `emode-plugin-judge` | `GoJudgeClient.run()` / `deleteFile()` | `go-judge.*` |

## 四、多端 Token

- 用户类型：`pc`、`manager`、`mini`（`com.emode.common.enums.str.UserType`）
- 登录：`LoginUtils.loginByDevice(loginUser, userType, deviceBy)`，`StpUtil.login` 以 `userType + userId` 区分会话
- 续期：`SaTokenConfig` 中按用户类型读取 `token-renew.pc / manager / mini` 续期
- 前端保留 `UserTypeEnum`、`DeviceByEnum`，登录接口默认以 `manager + pc` 登录，可按端扩展

## 五、CRUD 模板使用说明

### 后端

沿用原项目分层：Controller 在 `emode-app`，顶层业务编排（Biz）在 `emode-biz`，领域服务/数据访问在 `emode-example`。

```
emode-app/src/main/java/com/emode/web/controller/example/
└── DemoItemController.java              # /example/demo-item，含 @OptLog、@SaCheckPermission

emode-biz/src/main/java/com/emode/biz/example/
└── DemoItemBiz.java                     # 业务编排、事务、DTO/VO 转换

emode-example/src/main/java/com/emode/example/demo/
├── service/IDemoItemService.java + impl # 校验、逻辑删除、分页
├── mapper/DemoItemMapper.java           # MyBatis-Plus BaseMapper
├── mapperstruct/DemoItemStructMapper.java
├── entity/DemoItem.java                 # 继承 CommonEntity（del_flag、审计字段）
└── model/{dto,query,request,edit,vo}/   # 入参校验与返回模型
```

新增业务模块时：
1. 领域层（entity/mapper/service/model）新建 Maven 模块或在 `emode-example` 旁按相同分层编写；
2. 顶层 Biz 放入 `emode-biz`，Controller 放入 `emode-app`，替换 `DemoItem` / `example:demo` 命名；
3. 若新建独立领域模块，在 `emode-biz/pom.xml` 与 `emode-app/pom.xml` 引入；
4. 在 `sql/初始化/emode_framework.sql` 或自定义 SQL 中补充菜单与按钮权限；
5. 前端在 `dynamicRoutes` 增加对应路由，在 `views/` 与 `api/` 新增页面和接口。

示例还包含文件上传接口 `POST /example/demo-item/upload`（复用 `CommonFileBiz`）。

### 前端

- 页面：`web/emode-web/src/views/example/demoItem/index.vue`、`AddOrUpdate.vue`
- 接口：`web/emode-web/src/api/example/demoItem/demoItem.ts`、`demoItem.d.ts`
- 动态路由：`web/emode-web/src/router/index.js` 中 `/example/demoItem/index`（与菜单 `menu_url` 一致）
- 菜单权限种子：`sql/初始化/emode_framework.sql` 中 `id = 8 / 132 / 1100~1103`

## 六、安全说明

- `SmCryptoProperties` 与 `SmHutoolUtil` 中内置的仅是演示用国密密钥，生产环境必须通过 `SM_CRYPTO_*` 环境变量替换，并同步更新前端 `VITE_APP_SM2_PUBLIC_KEY`
- `application-prod.yml`、`application-hikari-prod.yml` 中不再包含明文数据库/Redis/Minio 密码，请通过环境变量注入
- 默认关闭登录验证码，生产可在 `captcha.enabled=true` 后启用
