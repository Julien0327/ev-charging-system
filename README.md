<h1 align="center">EV Charging System</h1>

<h3 align="center">新能源汽车充电系统</h3>

<p align="center">
  面向新能源汽车充电运营场景的全栈管理系统
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.4.5" />
  <img src="https://img.shields.io/badge/MyBatis%20Plus-3.5.10-1B6B93" alt="MyBatis Plus 3.5.10" />
  <img src="https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white" alt="MySQL 8.4" />
  <img src="https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white" alt="Vue 3.5" />
  <img src="https://img.shields.io/badge/Vite-6.3-646CFF?logo=vite&logoColor=white" alt="Vite 6.3" />
  <img src="https://img.shields.io/badge/status-active-success" alt="Status" />
  <img src="https://img.shields.io/badge/PRs-welcome-brightgreen" alt="PRs Welcome" />
</p>

---

## 项目简介

EV Charging System 是一套面向新能源汽车充电运营场景的前后端分离管理系统。系统围绕「运营商—充电站—充电桩—车主—订单」的核心业务链路展开，提供充电设施管理、充电交易、计费结算、运营分析与用户服务等能力。

项目采用企业级分层架构与标准化工程实践，后端基于 Spring Boot 3 + MyBatis Plus 构建 RESTful 服务，前端基于 Vue 3 + Vite 构建单页应用，数据库采用 MySQL 8，并通过 Druid 连接池提供监控能力。

## 系统能力

| 角色 | 核心能力 |
|------|----------|
| **运营商** | 充电站管理、充电桩全生命周期管理、订单分页查询、收益统计、充电桩使用率分析 |
| **车主** | 注册登录、充电桩检索、开始/结束充电、自动计时计费、历史订单查询 |
| **平台** | 双角色注册、统一鉴权入口、参数校验、全局异常处理、运营数据初始化 |

## 系统架构

```mermaid
flowchart LR
    subgraph Client["客户端"]
        V["Vue 3 SPA<br/>Vue Router · Vite"]
    end

    subgraph Server["Spring Boot 应用"]
        C["Controller 层<br/>REST 接口 · 参数校验"]
        S["Service 层<br/>业务编排 · 事务控制"]
        D["DAO 层<br/>MyBatis Plus"]
    end

    DB[("MySQL 8.4<br/>Druid 连接池")]

    V -- "HTTP / JSON · /api/**" --> C
    C --> S --> D --> DB
    S -. "统一响应 Result&lt;T&gt;" .-> C
```

### 分层职责

| 层级 | 目录 | 职责 |
|------|------|------|
| 表现层 | `controller` | 接收请求、参数校验、调用服务、返回统一响应 |
| 业务层 | `service` / `service/impl` | 业务规则、事务管理、领域对象编排 |
| 数据层 | `dao` | 基于 MyBatis Plus `BaseMapper` 的数据访问 |
| 实体层 | `entity` | 数据库表映射与持久化注解 |
| 传输层 | `dto` / `vo` | 入参校验对象与出参视图对象 |
| 基础设施 | `config` / `exception` / `utils` | 跨域、ORM、异常处理、密码加密等 |

## 数据模型

```mermaid
erDiagram
    OPERATOR ||--o{ CHARGING_STATION : owns
    CHARGING_STATION ||--o{ CHARGING_PILE : contains
    CHARGING_PILE ||--o{ CHARGING_ORDER : serves
    CAR_OWNER ||--o{ CHARGING_ORDER : places

    OPERATOR {
        bigint id PK
        varchar username
        varchar password
    }
    CAR_OWNER {
        bigint id PK
        varchar username
        varchar password
        varchar plate_no
    }
    CHARGING_STATION {
        bigint id PK
        bigint operator_id FK
        varchar name
        varchar address
    }
    CHARGING_PILE {
        bigint id PK
        bigint station_id FK
        varchar pile_no
        varchar status
        varchar type
    }
    CHARGING_ORDER {
        bigint id PK
        bigint car_owner_id FK
        bigint pile_id FK
        varchar status
        decimal amount
    }
```

> 实际字段以 [`doc/database.sql`](doc/database.sql) 为准；所有表均为 InnoDB + utf8mb4，并建立了必要索引。

## 技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 后端框架 | Spring Boot | 3.4.5 | Web、Validation、DevTools |
| 运行时 | Java | 17 | LTS |
| ORM | MyBatis Plus | 3.5.10 | 通用 CRUD、分页、逻辑删除 |
| 连接池 | Druid | 1.2.24 | 连接池与 SQL 监控 |
| 数据库 | MySQL | 8.4 | InnoDB / utf8mb4 |
| 前端框架 | Vue | 3.5 | Composition API |
| 前端路由 | Vue Router | 4.5 | 路由表与导航守卫 |
| 构建工具 | Vite | 6.3 | 开发代理与生产构建 |
| 辅助工具 | Lombok | — | 简化实体与 DTO 样板代码 |

## 工程实践

- **统一响应契约**：所有接口返回 `Result<T>`，以 `code / message / data` 统一描述结果。
- **全局异常治理**：通过 `@RestControllerAdvice` 集中处理参数校验异常、业务异常与系统异常。
- **入参校验**：使用 Bean Validation 注解对登录、注册、充电等请求做格式与边界校验。
- **事务一致性**：开始充电与结束充电时，充电桩状态变更、订单创建/结算在同一事务内完成。
- **密码安全**：用户密码采用 SHA-256 + 随机盐存储，不保留明文。
- **数据访问规范**：统一使用 MyBatis Plus 分页插件、逻辑删除与乐观锁策略。
- **前后端分离**：后端提供 REST API 并通过 CORS 授权前端域名，前端使用 Vite 代理联调。
- **可观测性**：Druid 提供 SQL 与连接池监控，应用日志按包级别分级输出。
- **初始化体验**：启动时自动初始化基础数据，降低环境准备成本。

## API 概览

共 **16** 个 REST 接口，统一前缀 `/api`。

### 运营商端 `/api/operator`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 运营商登录 |
| GET | `/stations?operatorId=` | 查询旗下充电站 |
| POST | `/stations?operatorId=` | 新增充电站 |
| GET | `/piles?operatorId=&status=&type=` | 充电桩列表与筛选 |
| GET | `/piles/{id}` | 充电桩详情 |
| POST | `/piles?operatorId=` | 新增充电桩 |
| PUT | `/piles/{id}` | 修改充电桩 |
| DELETE | `/piles/{id}` | 删除充电桩 |
| GET | `/piles/usage?operatorId=` | 充电桩使用率分析 |
| GET | `/orders?operatorId=&page=&size=&status=` | 订单分页查询 |
| GET | `/revenue?operatorId=` | 收益统计 |

### 车主端 `/api/car-owner`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 车主登录 |
| GET | `/piles?stationId=&status=&type=` | 检索可用充电桩 |
| POST | `/orders/start?carOwnerId=` | 开始充电 |
| PUT | `/orders/{id}/end?carOwnerId=` | 结束充电并结算 |
| GET | `/orders?carOwnerId=&page=&size=&status=` | 历史订单查询 |

### 注册 `/api`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/operator/register` | 运营商注册 |
| POST | `/car-owner/register` | 车主注册 |

## 快速开始

### 环境要求

| 依赖 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.9+（或使用内置 `mvnw`） |
| MySQL | 8.0+ |
| Node.js | 18+ |
| npm | 9+ |

### 1. 克隆项目

```bash
git clone https://github.com/Julien0327/ev-charging-system.git
cd ev-charging-system
```

### 2. 初始化数据库

```bash
mysql -u root -p < doc/database.sql
# 可选：导入扩展测试数据
mysql -u root -p ev_charging < doc/more_test_data.sql
```

### 3. 配置环境变量

数据库与监控凭据通过环境变量注入，仓库中不保存明文密码。

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DB_URL` | JDBC 连接串 | `jdbc:mysql://localhost:3306/ev_charging?...` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | 空 |
| `DRUID_USERNAME` | Druid 监控页用户名 | `admin` |
| `DRUID_PASSWORD` | Druid 监控页密码 | 空 |

PowerShell：

```powershell
$env:DB_PASSWORD = "your_password"
```

Bash：

```bash
export DB_PASSWORD="your_password"
```

### 4. 启动后端

```bash
./mvnw spring-boot:run
```

- 服务地址：`http://localhost:8080`
- Druid 监控：`http://localhost:8080/druid/`

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

- 访问地址：`http://localhost:5173`
- Vite 已将 `/api` 代理至后端 `8080` 端口，无需额外配置跨域。

## 项目结构

```text
ev-charging-system/
├── doc/                        # 数据库脚本与设计文档
│   ├── database.sql            # 建库建表（5 张表 + 索引）
│   └── more_test_data.sql      # 扩展测试数据
├── src/main/java/com/course/ev_charging_system/
│   ├── controller/             # REST 接口层
│   ├── service/                # 业务接口与实现
│   ├── dao/                    # MyBatis Plus Mapper
│   ├── entity/                 # 数据库实体
│   ├── dto/ vo/                # 入参与出参对象
│   ├── config/                 # 跨域、ORM、数据初始化
│   ├── exception/              # 全局异常处理
│   ├── constant/ utils/        # 枚举与工具类
│   └── common/                 # 统一响应 Result<T>
├── src/main/resources/
│   └── application.yml         # 应用配置
├── src/test/                   # 测试
└── frontend/                   # Vue 3 单页应用
    ├── src/api/                # API 请求封装
    ├── src/views/              # 业务页面
    ├── src/router/             # 路由与导航守卫
    └── src/components/         # 布局组件
```

完整目录与接口说明见 [STRUCTURE.md](STRUCTURE.md)。

## 路线图

- [ ] 引入 JWT 无状态认证与细粒度角色权限
- [ ] 接入 Redis 缓存热点数据并实现分布式锁
- [ ] 基于 WebSocket 实时推送充电桩状态
- [ ] 充电计费策略可配置化（分时电价、服务费）
- [ ] Docker Compose 一键部署
- [ ] 完善单元测试与 CI 流水线

## 项目说明

EV Charging System 参考实际充电运营业务流程设计，覆盖充电设施管理、用户服务、充电交易与运营分析的完整业务链路。项目采用企业级前后端分离架构，遵循统一的接口契约、分层职责与工程规范，注重可维护性与可扩展性，并持续迭代完善。欢迎通过 Issue 或 Pull Request 提出改进建议。
