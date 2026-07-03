# LightOA 简捷OA

轻量级办公自动化系统，为中小团队提供日常办公协作工具。

## 技术栈

### 前端
- **框架**：Vue 3 + TypeScript
- **构建**：Vite 8
- **UI库**：Element Plus
- **状态管理**：Pinia
- **路由**：Vue Router 5
- **样式**：UnoCSS
- **HTTP**：Axios

### 后端
- **框架**：Spring Boot 2.7
- **ORM**：MyBatis-Plus
- **认证**：Sa-Token
- **数据库**：MySQL 5.7+
- **连接池**：Druid
- **API文档**：Knife4j

## 功能模块

| 模块 | 功能 |
|------|------|
| 登录 | 账号密码登录、Token认证 |
| 工作台 | 待办统计、快捷入口、公告滚动 |
| 审批管理 | 发起审批(请假/报销/出差/用印)、我的申请、我的审批 |
| 通讯录 | 部门树、员工列表、详情查看 |
| 日程管理 | 月历视图、新建/删除日程 |
| 通知公告 | 系统公告、部门通知、发布/已读 |
| 个人设置 | 修改密码、通知偏好 |
| 系统管理 | 用户管理、部门管理、操作日志 |

## 审批流程

```
员工发起审批 → 选择审批人 → 提交
                          ↓
              审批人在"我的审批"中查看 → 同意/驳回
                          ↓
              申请人在"我的申请"中查看结果
```

- 员工可自选审批人（不能选自己）
- 记住上次选择的审批人，下次默认选中
- 不能审批自己的申请

## 快速开始

### 环境要求
- Node.js >= 16
- JDK >= 8
- MySQL >= 5.7
- Maven >= 3.6

### 1. 数据库初始化

```bash
mysql -u root -p < backend_code/sql/oa_init.sql
```

### 2. 启动后端

```bash
cd backend_code

# 修改数据库连接信息
# src/main/resources/application.yml

mvn spring-boot:run
```

后端启动在 `http://localhost:32001`

### 3. 启动前端

```bash
cd web

pnpm install
pnpm dev
```

前端启动在 `http://localhost:33001`

### 4. 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 系统管理员 |
| zhangsan | 123456 | 部门主管 |
| lisi | 123456 | 普通员工 |

## 项目结构

```
LightOA/
├── backend_code/                # 后端
│   ├── sql/                     # 数据库脚本
│   ├── src/main/java/com/stack/api/
│   │   ├── controller/          # 控制器
│   │   ├── entity/              # 实体类
│   │   ├── mapper/              # 数据访问
│   │   ├── service/             # 业务逻辑
│   │   ├── pojo/                # 数据传输对象
│   │   └── config/              # 配置类
│   └── pom.xml
│
└── web/                         # 前端
    └── src/
        ├── api/                 # 接口定义
        ├── components/          # 公共组件
        ├── layout/              # 主布局
        ├── mock/                # Mock数据
        ├── router/              # 路由配置
        ├── stores/              # 状态管理
        ├── styles/              # 主题变量
        ├── types/               # 类型定义
        └── views/               # 页面
            ├── login/           # 登录
            ├── dashboard/       # 工作台
            ├── approval/        # 审批管理
            ├── contact/         # 通讯录
            ├── calendar/        # 日程管理
            ├── notification/    # 通知公告
            ├── profile/         # 个人设置
            └── admin/           # 系统管理
```

## API接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /auth/login | 登录 |
| GET | /auth/user/info | 获取当前用户 |
| POST | /auth/user/logout | 退出登录 |
| GET | /api/user/list | 用户列表 |
| POST | /api/user/add | 新增用户 |
| POST | /api/user/update | 编辑用户 |
| POST | /api/user/delete | 删除用户 |
| POST | /api/user/password | 修改密码 |
| GET | /api/department/list | 部门列表 |
| GET | /api/approval/list | 审批列表 |
| POST | /api/approval/create | 发起审批 |
| POST | /api/approval/approve | 审批操作 |
| GET | /api/calendar/list | 日程列表 |
| POST | /api/calendar/create | 新建日程 |
| POST | /api/calendar/delete | 删除日程 |
| GET | /api/notification/list | 通知列表 |
| POST | /api/notification/create | 发布公告 |
| POST | /api/notification/read | 标记已读 |
| GET | /api/log/list | 操作日志 |
