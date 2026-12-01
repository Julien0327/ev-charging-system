# EV Charging System — 项目目录结构说明

```
ev-charging-system/
│
├── pom.xml                                    # Maven 项目配置（Spring Boot 3.4.5 + MyBatis Plus + Druid）
├── STRUCTURE.md                               # 本文件 — 项目结构说明
│
├── doc/                                       # 项目文档
│   ├── database.sql                           #   数据库建表脚本（5张表 + 索引 + 注释）
│   ├── more_test_data.sql                     #   扩展测试数据（5站16桩33订单）
│   └── team_division.md                       #   团队三人分工说明
│
├── src/main/java/com/course/ev_charging_system/
│   │
│   ├── EvChargingSystemApplication.java       # Spring Boot 启动类
│   │
│   ├── common/                                # 通用类
│   │   └── Result.java                        #   统一返回对象 Result<T>（code, message, data）
│   │
│   ├── config/                                # 配置类
│   │   ├── CorsConfig.java                    #   跨域配置（允许 Vue3 localhost:5173）
│   │   ├── MyBatisPlusConfig.java             #   MyBatis Plus 配置（@MapperScan + 乐观锁）
│   │   └── DataInitializer.java               #   启动时自动插入测试数据
│   │
│   ├── constant/                              # 常量/枚举
│   │   ├── OrderStatus.java                   #   订单状态（充电中/已完成/已取消）
│   │   └── PileStatus.java                    #   充电桩状态（空闲/使用中/故障/维护中）
│   │
│   ├── controller/                            # 控制器层（REST API 入口）— 共 16 个接口
│   │   ├── OperatorController.java            #   运营商端（/api/operator）— 11 个接口
│   │   ├── CarOwnerController.java            #   车主端（/api/car-owner）— 5 个接口
│   │   └── RegisterController.java            #   注册（/api）— 2 个接口
│   │
│   ├── service/                               # 服务接口层
│   │   ├── OperatorService.java               #   运营商服务接口（10个方法）
│   │   ├── CarOwnerService.java               #   车主服务接口（5个方法）
│   │   ├── RegisterService.java               #   注册服务接口（2个方法）
│   │   └── impl/                              # 服务实现层
│   │       ├── OperatorServiceImpl.java       #     运营商：登录/站CRUD/桩CRUD/订单/收益/使用率分析
│   │       ├── CarOwnerServiceImpl.java       #     车主：登录/查桩/开始充电/结束充电/历史订单
│   │       └── RegisterServiceImpl.java       #     注册：运营商注册/车主注册（密码加密+重名校验）
│   │
│   ├── dao/                                   # 数据访问层（继承 BaseMapper，MyBatis Plus 自动 CRUD）
│   │   ├── OperatorDAO.java                   #   运营商 DAO
│   │   ├── CarOwnerDAO.java                   #   车主 DAO
│   │   ├── ChargingStationDAO.java            #   充电站 DAO
│   │   ├── ChargingPileDAO.java               #   充电桩 DAO
│   │   └── ChargingOrderDAO.java              #   充电订单 DAO
│   │
│   ├── entity/                                # 数据库实体类（@TableName 映射表名）
│   │   ├── Operator.java                      #   运营商表
│   │   ├── CarOwner.java                      #   车主表
│   │   ├── ChargingStation.java               #   充电站表
│   │   ├── ChargingPile.java                  #   充电桩表
│   │   └── ChargingOrder.java                 #   充电订单表
│   │
│   ├── dto/                                   # 数据传输对象（前端 → 后端 入参）
│   │   ├── LoginDTO.java                      #   登录请求
│   │   ├── RegisterDTO.java                   #   注册请求（含严格格式校验）
│   │   ├── ChargingStationSaveDTO.java        #   充电站新增/修改
│   │   ├── ChargingPileSaveDTO.java           #   充电桩新增/修改
│   │   ├── ChargingStartDTO.java              #   开始充电
│   │   ├── ChargingEndDTO.java                #   结束充电
│   │   ├── OrderQueryDTO.java                 #   订单分页查询
│   │   └── PileQueryDTO.java                  #   充电桩筛选查询
│   │
│   ├── vo/                                    # 视图对象（后端 → 前端 出参）
│   │   ├── LoginVO.java                       #   登录返回
│   │   ├── ChargingStationVO.java             #   充电站信息
│   │   ├── ChargingPileVO.java                #   充电桩信息（含所属站名）
│   │   ├── ChargingOrderVO.java               #   订单详情（含车主/桩/站）
│   │   ├── RevenueVO.java                     #   收益统计
│   │   └── PileUsageVO.java                   #   桩使用率分析
│   │
│   ├── exception/                             # 异常处理
│   │   ├── BusinessException.java             #   自定义业务异常
│   │   └── GlobalExceptionHandler.java        #   全局异常处理器（@RestControllerAdvice）
│   │
│   └── utils/                                 # 工具类
│       └── BCryptUtil.java                    #   密码 SHA-256 + 随机盐加密/验证
│
├── src/main/resources/
│   └── application.yml                        # 应用主配置（端口/MySQL/Druid/MyBatisPlus/日志）
│
├── src/test/java/                             # 单元测试
│   └── EvChargingSystemApplicationTests.java
│
└── frontend/                                  # Vue3 前端（独立项目）
    ├── index.html                             #   入口 HTML
    ├── package.json                           #   Vue3 + Vite + Vue Router
    ├── vite.config.js                         #   Vite 配置（5173端口 + /api 代理到 8080）
    │
    └── src/
        ├── main.js                            #   Vue 应用入口
        ├── App.vue                            #   根组件
        ├── style.css                          #   全局样式（布局/卡片/表格/状态标签/按钮）
        │
        ├── api/                               #   API 请求层
        │   ├── http.js                        #     基础请求框架（BASE_URL/超时/Result解包/错误拦截）
        │   ├── charging.js                    #     全部 API 封装（login/register/stations/piles/orders/usage）
        │   └── mock.js                        #     Mock 数据（已弃用）
        │
        ├── router/
        │   └── index.js                       #   路由表（5条路由）+ 导航守卫（未登录拦截）
        │
        ├── utils/
        │   └── auth.js                        #   登录态管理（localStorage 存取 userId + role）
        │
        ├── components/
        │   └── AppLayout.vue                  #   侧边栏布局（运营商/车主动态菜单 + 退出登录）
        │
        └── views/                             #   页面
            ├── LoginView.vue                  #     登录/注册页（角色选择/表单校验/trim处理）
            ├── DashboardView.vue              #     首页（统计卡片/站点使用率/最近订单/桩使用排行）
            ├── StationsView.vue               #     充电站管理（卡片展示/搜索过滤）
            ├── PilesView.vue                  #     充电桩管理（表格展示/按站按状态筛选）
            └── OrdersView.vue                 #     订单页（订单列表/开始充电/结束充电）
```

---

## API 接口总览（16 个）

### 运营商端 `/api/operator`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 运营商登录 |
| GET | `/stations?operatorId=` | 我的充电站列表 |
| POST | `/stations?operatorId=` | 新增充电站 |
| GET | `/piles?operatorId=&status=&type=` | 充电桩列表（筛选） |
| GET | `/piles/{id}` | 充电桩详情 |
| POST | `/piles?operatorId=` | 新增充电桩 |
| PUT | `/piles/{id}` | 修改充电桩 |
| DELETE | `/piles/{id}` | 删除充电桩 |
| GET | `/piles/usage?operatorId=` | **桩使用率分析** |
| GET | `/orders?operatorId=&page=&size=&status=` | 查看订单（分页） |
| GET | `/revenue?operatorId=` | 收益统计 |

### 车主端 `/api/car-owner`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 车主登录 |
| GET | `/piles?stationId=&status=&type=` | 查询充电桩（筛选） |
| POST | `/orders/start?carOwnerId=` | **开始充电**（桩状态变更 + 订单创建） |
| PUT | `/orders/{id}/end?carOwnerId=` | **结束充电**（计时计费 + 释放桩） |
| GET | `/orders?carOwnerId=&page=&size=&status=` | 历史订单（分页） |

### 注册 `/api`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/operator/register` | 运营商注册 |
| POST | `/car-owner/register` | 车主注册 |

---

## 分层架构说明

| 层级 | 目录 | 职责 |
|------|------|------|
| **表现层** | `controller` | 接收 HTTP 请求、参数校验、调用 Service、返回 `Result<T>` |
| **业务层** | `service` / `service/impl` | 业务逻辑处理、事务管理、调用 DAO |
| **数据层** | `dao` | 数据库 CRUD、继承 `BaseMapper<T>`（MyBatis Plus 自动生成实现） |
| **实体层** | `entity` | 数据库表映射（`@TableName`、`@TableId`、`@TableLogic`） |
| **DTO层** | `dto` | 入参对象封装、`@Valid` 校验注解 |
| **VO层** | `vo` | 出参对象封装、含关联字段（站名、车主名等） |

## 数据流转

```
前端请求 → Controller → Service接口 → ServiceImpl → DAO → Database
                      ↓
                   DTO 校验
                      ↓
前端响应 ← Result<T> ← VO ← Entity
```

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.4.5 | Java 后端框架 |
| JDK | 17 | Java 运行环境 |
| MyBatis Plus | 3.5.10 | ORM 框架（自动 CRUD + 分页 + 逻辑删除） |
| Druid | 1.2.24 | 数据库连接池 |
| MySQL | 8.4 | 关系型数据库 |
| Lombok | latest | 简化 Java 代码（@Data/@AllArgsConstructor 等） |
| Validation | Spring Boot 内置 | 参数校验（@NotBlank/@Pattern/@Size 等） |
| Vue3 | ^3.5 | 前端框架 |
| Vue Router | ^4.5 | 前端路由 + 导航守卫 |
| Vite | ^6.3 | 前端构建工具 |

## 数据库

| 表名 | 说明 | 引擎 | 字符集 |
|------|------|------|--------|
| `operator` | 运营商 | InnoDB | utf8mb4_unicode_ci |
| `car_owner` | 车主 | InnoDB | utf8mb4_unicode_ci |
| `charging_station` | 充电站 | InnoDB | utf8mb4_unicode_ci |
| `charging_pile` | 充电桩 | InnoDB | utf8mb4_unicode_ci |
| `charging_order` | 充电订单 | InnoDB | utf8mb4_unicode_ci |

## 项目统计

| 指标 | 数量 |
|------|------|
| 后端 Java 文件 | 41 |
| 前端源文件 | 14 |
| REST API 接口 | 16 |
| 数据库表 | 5 |
| 文档文件 | 3 |
