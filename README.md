# XL Copyright Out

版权对外服务项目，包含 Java 后端服务和 Vue 前端页面。

## 目录结构

- `backend/`：Spring Boot 后端服务
- `frontend/`：Vue 3 + Vite 前端项目

## 后端

```bash
cd backend
mvn -q -DskipTests compile
```

后端配置文件未提交到仓库。请在 `backend/src/main/resources/` 下按实际环境创建：

- `application.yml`
- `application-dev.yml`
- `application-prod.yml`

## 前端

```bash
cd frontend
npm install
npm run build
```

前端环境变量文件未提交到仓库。请在 `frontend/` 下按实际环境创建：

- `.env.development`
- `.env.test`
- `.env.production`

## 上传说明

本仓库只提交源码、静态资源、SQL 脚本和构建所需的工程文件，不提交本地配置、账号密钥、日志、依赖目录和构建产物。
