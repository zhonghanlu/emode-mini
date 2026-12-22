# emode-framework-web

emode-framework 后台管理前端（Vue 3 + TypeScript + Vite + Ant Design Vue）。

## 命令

```bash
npm install
npm run dev            # 开发，端口 9000，/dev-api 代理到 http://127.0.0.1:18099
npm run build:prod     # 生产构建，产物在 dist/
npm run build:stage    # staging 构建
npm run eslint         # 代码检查
npm run prettier:write # 格式化
```

## 文档

完整的目录说明、请求封装、动态路由、权限指令与 CRUD 页面写法见主仓库 Wiki：

- [前端开发指南](../../wiki/前端开发指南.md)
- [Wiki 首页](../../wiki/Home.md)

## 环境变量

`.env.development` / `.env.production` / `.env.staging`：

- `VITE_APP_TITLE`：系统标题
- `VITE_APP_BASE_API`：接口前缀（开发 `/dev-api`，生产 `/prod-api`）
- `VITE_APP_SM2_PUBLIC_KEY`：SM2 公钥，需与后端 `sm.crypto.public-key` 一致
- `VITE_APP_SM2_CIPHER_MODE`：SM2 密文模式（默认 `1`）
- `VITE_APP_FILE_PREFIX`：MinIO 文件访问前缀
