-- ============================================================
-- EV Charging System — 数据库初始化脚本
-- 数据库版本: MySQL 8.0+
-- 创建日期:   2026-06-30
-- 说明:       包含完整的建库、建表、索引、注释
-- ============================================================

-- ============================================================
-- 数据库创建
-- ============================================================
CREATE DATABASE IF NOT EXISTS `ev_charging`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `ev_charging`;

-- ============================================================
-- 1. 运营商表
-- ============================================================
CREATE TABLE `operator` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `username`      VARCHAR(50)   NOT NULL                 COMMENT '登录用户名',
    `password_hash` VARCHAR(255)  NOT NULL                 COMMENT '密码哈希值(BCrypt)',
    `name`          VARCHAR(50)   NOT NULL                 COMMENT '运营商名称/公司名',
    `phone`         VARCHAR(20)   DEFAULT NULL             COMMENT '联系电话',
    `email`         VARCHAR(100)  DEFAULT NULL             COMMENT '邮箱',
    `status`        TINYINT       NOT NULL DEFAULT 1       COMMENT '状态: 1=启用, 0=禁用',
    `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT       NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_username` (`username`),
    INDEX `idx_phone` (`phone`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运营商表';


-- ============================================================
-- 2. 车主表
-- ============================================================
CREATE TABLE `car_owner` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `username`      VARCHAR(50)   NOT NULL                 COMMENT '登录用户名',
    `password_hash` VARCHAR(255)  NOT NULL                 COMMENT '密码哈希值(BCrypt)',
    `name`          VARCHAR(50)   NOT NULL                 COMMENT '车主姓名',
    `phone`         VARCHAR(20)   DEFAULT NULL             COMMENT '手机号',
    `plate_number`  VARCHAR(20)   DEFAULT NULL             COMMENT '车牌号(如: 京A12345)',
    `status`        TINYINT       NOT NULL DEFAULT 1       COMMENT '状态: 1=正常, 0=禁用',
    `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT       NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_username` (`username`),
    INDEX `idx_phone` (`phone`),
    INDEX `idx_plate_number` (`plate_number`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车主表';


-- ============================================================
-- 3. 充电站表
-- ============================================================
CREATE TABLE `charging_station` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `operator_id`   BIGINT        NOT NULL                 COMMENT '所属运营商ID',
    `station_name`  VARCHAR(100)  NOT NULL                 COMMENT '充电站名称',
    `address`       VARCHAR(255)  DEFAULT NULL             COMMENT '详细地址',
    `longitude`     DECIMAL(10,7) DEFAULT NULL             COMMENT '经度',
    `latitude`      DECIMAL(10,7) DEFAULT NULL             COMMENT '纬度',
    `status`        TINYINT       NOT NULL DEFAULT 1       COMMENT '状态: 1=运营中, 0=已关闭',
    `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT       NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_operator_id` (`operator_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_location` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充电站表';


-- ============================================================
-- 4. 充电桩表
-- ============================================================
CREATE TABLE `charging_pile` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `station_id`      BIGINT        NOT NULL                 COMMENT '所属充电站ID',
    `pile_code`       VARCHAR(50)   NOT NULL                 COMMENT '充电桩编号(唯一)',
    `type`            TINYINT       NOT NULL                 COMMENT '类型: 1=快充(DC), 2=慢充(AC)',
    `power`           DECIMAL(10,2) NOT NULL                 COMMENT '额定功率(kW)',
    `price_per_kwh`   DECIMAL(10,4) NOT NULL                 COMMENT '每度电价格(元)',
    `status`          TINYINT       NOT NULL DEFAULT 1       COMMENT '状态: 1=空闲, 2=使用中, 3=故障, 4=维护中',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         TINYINT       NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_pile_code` (`pile_code`),
    INDEX `idx_station_id` (`station_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_type` (`type`),
    INDEX `idx_station_status` (`station_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充电桩表';


-- ============================================================
-- 5. 充电订单表
-- ============================================================
CREATE TABLE `charging_order` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `order_no`        VARCHAR(32)   NOT NULL                 COMMENT '订单编号(唯一)',
    `car_owner_id`    BIGINT        NOT NULL                 COMMENT '车主ID',
    `pile_id`         BIGINT        NOT NULL                 COMMENT '充电桩ID',
    `start_time`      DATETIME      DEFAULT NULL             COMMENT '开始充电时间',
    `end_time`        DATETIME      DEFAULT NULL             COMMENT '结束充电时间',
    `duration`        INT           DEFAULT NULL             COMMENT '充电时长(秒)',
    `power_consumed`  DECIMAL(10,2) DEFAULT NULL             COMMENT '消耗电量(kWh)',
    `total_amount`    DECIMAL(10,2) DEFAULT NULL             COMMENT '总金额(元)',
    `status`          TINYINT       NOT NULL DEFAULT 1       COMMENT '状态: 1=充电中, 2=已完成, 3=已取消',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         TINYINT       NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_order_no` (`order_no`),
    INDEX `idx_car_owner_id` (`car_owner_id`),
    INDEX `idx_pile_id` (`pile_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_start_time` (`start_time`),
    INDEX `idx_car_owner_time` (`car_owner_id`, `start_time`),
    INDEX `idx_pile_status` (`pile_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充电订单表';


-- ============================================================
-- 外键约束（可选 —— 在高并发场景下可去掉，由应用层保证）
-- 以下仅作为文档参考，默认注释掉：
-- ============================================================
-- ALTER TABLE `charging_station` ADD CONSTRAINT `fk_station_operator`
--     FOREIGN KEY (`operator_id`) REFERENCES `operator`(`id`);
-- ALTER TABLE `charging_pile` ADD CONSTRAINT `fk_pile_station`
--     FOREIGN KEY (`station_id`) REFERENCES `charging_station`(`id`);
-- ALTER TABLE `charging_order` ADD CONSTRAINT `fk_order_car_owner`
--     FOREIGN KEY (`car_owner_id`) REFERENCES `car_owner`(`id`);
-- ALTER TABLE `charging_order` ADD CONSTRAINT `fk_order_pile`
--     FOREIGN KEY (`pile_id`) REFERENCES `charging_pile`(`id`);


-- ============================================================
-- 索引设计说明
-- ============================================================
-- ┌────────────────────┬──────────────────────────┬──────────────────────┬──────────┬───────────────────────────────┐
-- │ 表名              │ 索引名                     │ 索引列               │ 类型     │ 使用场景                      │
-- ├────────────────────┼──────────────────────────┼──────────────────────┼──────────┼───────────────────────────────┤
-- │ operator           │ uk_username               │ username             │ UNIQUE   │ 登录查询                      │
-- │                    │ idx_phone                 │ phone                │ NORMAL   │ 按手机号检索                  │
-- │                    │ idx_status                │ status               │ NORMAL   │ 启用/禁用过滤                  │
-- ├────────────────────┼──────────────────────────┼──────────────────────┼──────────┼───────────────────────────────┤
-- │ car_owner          │ uk_username               │ username             │ UNIQUE   │ 登录查询                      │
-- │                    │ idx_phone                 │ phone                │ NORMAL   │ 按手机号检索                  │
-- │                    │ idx_plate_number          │ plate_number         │ NORMAL   │ 按车牌号检索                  │
-- │                    │ idx_status                │ status               │ NORMAL   │ 状态过滤                      │
-- ├────────────────────┼──────────────────────────┼──────────────────────┼──────────┼───────────────────────────────┤
-- │ charging_station   │ idx_operator_id           │ operator_id          │ NORMAL   │ 运营商查自己的站               │
-- │                    │ idx_status                │ status               │ NORMAL   │ 运营中过滤                     │
-- │                    │ idx_location              │ longitude, latitude  │ NORMAL   │ 附近充电站查询                 │
-- ├────────────────────┼──────────────────────────┼──────────────────────┼──────────┼───────────────────────────────┤
-- │ charging_pile      │ uk_pile_code              │ pile_code            │ UNIQUE   │ 充电桩编号查询                 │
-- │                    │ idx_station_id            │ station_id           │ NORMAL   │ 站内充电桩列表                 │
-- │                    │ idx_status                │ status               │ NORMAL   │ 按状态筛选                     │
-- │                    │ idx_type                  │ type                 │ NORMAL   │ 按快充/慢充筛选               │
-- │                    │ idx_station_status        │ station_id, status   │ 联合     │ 车主查某站空闲桩               │
-- ├────────────────────┼──────────────────────────┼──────────────────────┼──────────┼───────────────────────────────┤
-- │ charging_order     │ uk_order_no               │ order_no             │ UNIQUE   │ 订单号精确查询                 │
-- │                    │ idx_car_owner_id          │ car_owner_id         │ NORMAL   │ 车主历史订单                   │
-- │                    │ idx_pile_id               │ pile_id              │ NORMAL   │ 充电桩订单列表                 │
-- │                    │ idx_status                │ status               │ NORMAL   │ 按状态过滤                     │
-- │                    │ idx_start_time            │ start_time           │ NORMAL   │ 按时间范围查询                 │
-- │                    │ idx_car_owner_time        │ car_owner_id, start  │ 联合     │ 车主历史订单(分页+排序)       │
-- │                    │ idx_pile_status           │ pile_id, status      │ 联合     │ 检测某桩是否在用(充电中)       │
-- └────────────────────┴──────────────────────────┴──────────────────────┴──────────┴───────────────────────────────┘


-- ============================================================
-- 状态枚举速查
-- ============================================================
-- ┌────────────────────┬─────────────────┬──────────────────────────────────────────┐
-- │ 实体              │ 字段              │ 枚举值                                    │
-- ├────────────────────┼─────────────────┼──────────────────────────────────────────┤
-- │ operator           │ status            │ 0=禁用, 1=正常 (默认)                     │
-- │ car_owner          │ status            │ 0=禁用, 1=正常 (默认)                     │
-- │ charging_station   │ status            │ 0=已关闭, 1=运营中 (默认)                 │
-- │ charging_pile      │ status            │ 1=空闲(默认), 2=使用中, 3=故障, 4=维护中   │
-- │                    │ type              │ 1=快充(DC), 2=慢充(AC)                    │
-- │ charging_order     │ status            │ 1=充电中(默认), 2=已完成, 3=已取消         │
-- │ 所有表              │ deleted           │ 0=正常(默认), 1=已删除                    │
-- └────────────────────┴─────────────────┴──────────────────────────────────────────┘
