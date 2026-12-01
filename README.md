# EV Charging System 充电桩管理系统

一个基于 **Spring Boot 3 + Vue 3** 的充电桩管理系统课程项目，包含运营商端与车主端两条业务线，覆盖充电站/充电桩管理、订单计费、收益统计与桩使用率分析。

## 功能概览

**运营商端**

- 运营商注册 / 登录
- 充电站查询与新增
- 充电桩增删改查（按站点、状态、类型筛选）
- 订单分页查询
- 收益统计
- 充电桩使用率分析

**车主端**

- 车主注册 / 登录
- 按站点、状态、类型查询充电桩
- 开始充电（充电桩状态变更 + 创建订单）
- 结束充电（计时计费 + 释放充电桩）
- 历史订单分页查询

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.4.5 |
| JDK | Java | 17 |
| ORM | MyBatis Plus | 3.5.10 |
| 连接池 | Druid | 1.2.24 |
| 数据库 | MySQL | 8.4 |
| 参数校验 | Spring Validation | 内置 |
| 前端框架 | Vue 3 | ^3.5 |
| 前端路由 | Vue Router | ^4.5 |
| 构建工具 | Vite | ^6.3 |

## 项目结构

```
ev-charging-system/
├── pom.xml                     # Maven 配置
├── STRUCTURE.md                # 详细目录结构说明
├── doc/
│   ├── database.sql            # 建库建表脚本（5 张表 + 索引）
│   ├── more_test_data.sql      # 扩展测试数据
│   └── team_division.md        # 团队分工说明
├── src/main/java/com/course/ev_charging_system/
│   ├── controller/             # REST 接口层
│   ├── service/                # 业务接口与实现
│   ├── dao/                    # MyBatis Plus Mapper
│   ├── entity/                 # 数据库实体
│   ├── dto/                    # 请求参数对象
│   ├── vo/                     # 响应视图对象
│   ├── config/                 # 跨域、MyBatis Plus、数据初始化
│   ├── exception/              # 全局异常处理
│   └── utils/                  # 密码加密工具
├── src/main/resources/
│   └── application.yml         # 应用配置
└── frontend/                   # Vue 3 前端
    ├── src/api/                # API 请求封装
    ├── src/views/              # 页面
    ├── src/router/             # 路由与登录守卫
    └── src/components/         # 布局组件
```

更详细的目录与分层说明见 [STRUCTURE.md](STRUCTURE.md)。

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < doc/database.sql
# 可选：导入扩展测试数据
mysql -u root -p ev_charging < doc/more_test_data.sql
```

### 2. 配置数据库连接

`src/main/resources/application.yml` 中的敏感配置已改为环境变量占位符：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DB_URL` | JDBC 连接串 | `jdbc:mysql://localhost:3306/ev_charging?...` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | 空 |
| `DRUID_USERNAME` | Druid 监控页用户名 | `admin` |
| `DRUID_PASSWORD` | Druid 监控页密码 | 空 |

启动前请设置 `DB_PASSWORD`（以及需要时覆盖的其他变量）。例如 PowerShell：

```powershell
$env:DB_PASSWORD = "your_password"
```

### 3. 启动后端

```bash
./mvnw spring-boot:run
```

后端默认运行在 `http://localhost:8080`，Druid 监控页为 `http://localhost:8080/druid/`。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，已通过 Vite 代理将 `/api` 转发到后端 8080 端口。

## API 接口总览

共 16 个 REST 接口：

- 运营商端 `/api/operator`：登录、充电站、充电桩增删改查、订单分页、收益统计、使用率分析
- 车主端 `/api/car-owner`：登录、充电桩查询、开始/结束充电、历史订单
- 注册 `/api`：运营商注册、车主注册

完整接口列表见 [STRUCTURE.md](STRUCTURE.md#api-接口总览16-个)。

## 数据库表

`operator`（运营商）、`car_owner`（车主）、`charging_station`（充电站）、`charging_pile`（充电桩）、`charging_order`（充电订单）。

## 说明

- 本项目为 Java 面向对象课程作业。
- 仓库内的配置默认不包含真实数据库密码，请通过环境变量注入。
