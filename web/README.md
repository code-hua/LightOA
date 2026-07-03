# vite-vue3

基于 Vite + Vue 3 + TypeScript + Element Plus 的前端项目模板，集成 UnoCSS、Pinia、Vue Router 等常用功能。

## 技术栈

- **框架**: Vue 3.5 + Composition API + `<script setup>`
- **构建**: Vite 8
- **语言**: TypeScript 6
- **UI**: Element Plus 2.14
- **状态管理**: Pinia 3.0
- **路由**: Vue Router 5
- **原子化 CSS**: UnoCSS 66.7
- **包管理**: pnpm 9

## 目录结构

```
vite-vue3/
├── public/              # 静态资源
├── src/
│   ├── assets/          # 资源文件
│   ├── components/      # 公共组件
│   ├── layout/          # 布局组件（顶部导航）
│   ├── router/          # 路由配置
│   ├── views/           # 页面视图
│   ├── App.vue          # 根组件
│   ├── main.ts          # 入口文件
│   └── env.d.ts         # 类型声明
├── vite.config.ts       # Vite 配置
├── uno.config.ts        # UnoCSS 配置
├── tsconfig.json        # TypeScript 配置
└── package.json
```

## 快速开始

### 环境要求

- Node.js >= 18
- pnpm >= 9

### 安装依赖

```bash
pnpm install
```

### 启动开发服务器

```bash
pnpm dev
```

浏览器访问 http://localhost:5051

### 构建生产版本

```bash
pnpm build
```

### 预览构建产物

```bash
pnpm preview
```

### 构建并预览

```bash
pnpm build:preview
```

### 升级所有依赖

```bash
pnpm deps
```

## 可用命令

| 命令 | 说明 |
|------|------|
| `pnpm dev` | 启动开发服务器 |
| `pnpm build` | 类型检查 + 构建生产版本 |
| `pnpm preview` | 预览构建产物 |
| `pnpm build:preview` | 构建并预览 |
| `pnpm deps` | 升级所有依赖到最新版本 |

## 路由

| 路径 | 页面 | 说明 |
|------|------|------|
| `/home` | 首页 | 默认路由 |
| `/about` | 关于 | 项目信息 |

## 开发代理

开发服务器已配置 API 代理，`/api` 前缀的请求会转发到 `http://127.0.0.1:5000/`。


