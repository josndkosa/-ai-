# vue_ai

This template should help get you started developing with Vue 3 in Vite.

## Recommended IDE Setup

[VSCode](https://code.visualstudio.com/) + [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur).

## Customize configuration

See [Vite Configuration Reference](https://vite.dev/config/).

## Project Setup

```sh
npm install
```

### Compile and Hot-Reload for Development

```sh
npm run dev
```

## 本地运行说明
要在本机把系统跑起来，需要同时启动三个部分：

- 前端：`vue_ai`，端口默认 `3000`（地址 `http://localhost:3000`）
- 后端：`wwy`，端口默认 `8080`（前端会请求 `/api/*`，开发环境下会直接打到 `http://localhost:8080`）
- 视觉/姿态服务：`face_py/flaskProject1/app.py`，端口默认 `5000`，接口 `POST http://127.0.0.1:5000/analyze_pose`

数据库要求：
- MySQL 数据库已建好，名称为 `wwy`
- 数据库账号/密码以后端 `wwy/src/main/resources/application.yml` 的 `dev` profile 配置为准

启动顺序建议：
1. 启动/确认 MySQL（库名 `wwy`）
2. 启动 Flask（`app.py` 监听 `5000`）
3. 启动后端 Spring Boot（`wwy`，监听 `8080`）
4. 启动前端 Vite（`vue_ai`，监听 `3000`）

### Compile and Minify for Production

```sh
npm run build
```

# 登录名、密码

wwy

123
