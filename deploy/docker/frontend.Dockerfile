# syntax=docker/dockerfile:1

# 构建阶段：Node 20
FROM node:20-alpine AS builder
WORKDIR /app

COPY web/emode-web/package*.json ./
RUN npm install --no-audit --no-fund

COPY web/emode-web/ ./
# 文件访问前缀（MinIO 对外地址），可通过 --build-arg VITE_APP_FILE_PREFIX=... 覆盖
ARG VITE_APP_FILE_PREFIX=http://localhost:9000/e-mode-bucket/
ENV VITE_APP_FILE_PREFIX=${VITE_APP_FILE_PREFIX}
RUN npm run build:prod

# 运行阶段：Nginx 静态资源与接口反向代理
FROM nginx:1.27-alpine
COPY deploy/docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
