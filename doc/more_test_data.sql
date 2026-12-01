-- ============================================================
-- 星星充电运营商 — 扩展测试数据
-- ============================================================

USE ev_charging;

-- ========== 新增 3 个充电站 ==========
INSERT INTO charging_station (operator_id, station_name, address, longitude, latitude, status, deleted) VALUES
(1, '丰台区星星充电站', '北京市丰台区科技园区总部基地B座', 116.287040, 39.833570, 1, 0),
(1, '通州区星星充电站', '北京市通州区万达广场地下B2层', 116.663300, 39.904800, 1, 0),
(1, '大兴区星星充电站', '北京市大兴区国际机场P1停车楼3层', 116.412100, 39.509800, 1, 0);

-- ========== 新增充电桩 ==========
-- 朝阳站新增 2 根快充
INSERT INTO charging_pile (station_id, pile_code, type, power, price_per_kwh, status, deleted) VALUES
(1, 'CY-DC-003', 1, 150.00, 1.3000, 1, 0),
(1, 'CY-DC-004', 1, 150.00, 1.3000, 1, 0);

-- 海淀站新增 2 根慢充
INSERT INTO charging_pile (station_id, pile_code, type, power, price_per_kwh, status, deleted) VALUES
(2, 'HD-AC-002', 2, 7.00, 0.7500, 1, 0),
(2, 'HD-DC-002', 1, 90.00, 1.1500, 1, 0);

-- 丰台站：2 快充 + 1 慢充
INSERT INTO charging_pile (station_id, pile_code, type, power, price_per_kwh, status, deleted) VALUES
(3, 'FT-DC-001', 1, 120.00, 1.2000, 1, 0),
(3, 'FT-DC-002', 1, 120.00, 1.2000, 1, 0),
(3, 'FT-AC-001', 2, 7.00, 0.8000, 1, 0);

-- 通州站：2 快充 + 1 慢充
INSERT INTO charging_pile (station_id, pile_code, type, power, price_per_kwh, status, deleted) VALUES
(4, 'TZ-DC-001', 1, 180.00, 1.5000, 1, 0),
(4, 'TZ-DC-002', 1, 180.00, 1.5000, 2, 0), -- 使用中，模拟有车在充
(4, 'TZ-AC-001', 2, 7.00, 0.9000, 1, 0);

-- 大兴站：3 快充（机场高需求场景）
INSERT INTO charging_pile (station_id, pile_code, type, power, price_per_kwh, status, deleted) VALUES
(5, 'DX-DC-001', 1, 200.00, 1.8000, 1, 0),
(5, 'DX-DC-002', 1, 200.00, 1.8000, 1, 0),
(5, 'DX-DC-003', 1, 200.00, 1.8000, 3, 0); -- 故障桩

-- ========== 新增大量已完成订单（用于使用率分析） ==========
-- CY-DC-001：高频使用（朝阳站热门桩）
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260703002', 1, 1, '2026-07-03 08:00:00', '2026-07-03 09:15:00', 4500, 38.20, 45.84, 2, 0),
('ORD20260704001', 2, 1, '2026-07-04 11:00:00', '2026-07-04 12:45:00', 6300, 52.50, 63.00, 2, 0),
('ORD20260705001', 1, 1, '2026-07-05 14:30:00', '2026-07-05 16:00:00', 5400, 44.00, 52.80, 2, 0),
('ORD20260706001', 2, 1, '2026-07-06 09:00:00', '2026-07-06 10:20:00', 4800, 40.50, 48.60, 2, 0);

-- CY-DC-002：中等使用
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260703003', 1, 2, '2026-07-03 17:00:00', '2026-07-03 18:00:00', 3600, 30.00, 36.00, 2, 0),
('ORD20260705002', 2, 2, '2026-07-05 08:30:00', '2026-07-05 09:45:00', 4500, 35.50, 42.60, 2, 0),
('ORD20260706002', 1, 2, '2026-07-06 16:00:00', '2026-07-06 17:30:00', 5400, 42.00, 50.40, 2, 0);

-- CY-AC-001：低频使用（慢充，使用率低）
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260704002', 2, 3, '2026-07-04 20:00:00', '2026-07-05 02:00:00', 21600, 28.00, 22.40, 2, 0);

-- HD-DC-001：高需求
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260703004', 1, 4, '2026-07-03 12:00:00', '2026-07-03 13:15:00', 4500, 25.50, 28.05, 2, 0),
('ORD20260704003', 1, 4, '2026-07-04 08:00:00', '2026-07-04 09:30:00', 5400, 33.00, 36.30, 2, 0),
('ORD20260705003', 2, 4, '2026-07-05 15:00:00', '2026-07-05 16:20:00', 4800, 28.50, 31.35, 2, 0),
('ORD20260706003', 2, 4, '2026-07-06 10:00:00', '2026-07-06 11:30:00', 5400, 30.00, 33.00, 2, 0);

-- HD-AC-001：几乎不用
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260705004', 1, 5, '2026-07-05 22:00:00', '2026-07-06 04:00:00', 21600, 20.00, 15.00, 2, 0);

-- 丰台站新桩的订单
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260704004', 2, 8, '2026-07-04 10:00:00', '2026-07-04 11:10:00', 4200, 36.00, 43.20, 2, 0),
('ORD20260706004', 1, 9, '2026-07-06 13:00:00', '2026-07-06 14:40:00', 6000, 48.00, 57.60, 2, 0),
('ORD20260706005', 2, 8, '2026-07-06 18:00:00', '2026-07-06 19:00:00', 3600, 30.50, 36.60, 2, 0);

-- 通州站订单
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260704005', 1, 11, '2026-07-04 07:30:00', '2026-07-04 08:20:00', 3000, 42.00, 63.00, 2, 0),
('ORD20260705005', 2, 11, '2026-07-05 12:00:00', '2026-07-05 13:00:00', 3600, 50.00, 75.00, 2, 0),
('ORD20260706006', 1, 12, '2026-07-06 08:00:00', '2026-07-06 08:50:00', 3000, 45.00, 67.50, 2, 0),
('ORD20260706007', 2, 13, '2026-07-06 20:00:00', '2026-07-07 01:00:00', 18000, 24.00, 21.60, 2, 0);

-- 大兴机场站订单（高电价，高频）
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, end_time, duration, power_consumed, total_amount, status, deleted) VALUES
('ORD20260705006', 1, 14, '2026-07-05 09:00:00', '2026-07-05 09:35:00', 2100, 35.00, 63.00, 2, 0),
('ORD20260705007', 2, 14, '2026-07-05 12:30:00', '2026-07-05 13:10:00', 2400, 38.50, 69.30, 2, 0),
('ORD20260706008', 1, 15, '2026-07-06 07:00:00', '2026-07-06 07:40:00', 2400, 40.00, 72.00, 2, 0),
('ORD20260706009', 2, 15, '2026-07-06 14:00:00', '2026-07-06 14:45:00', 2700, 42.50, 76.50, 2, 0),
('ORD20260707001', 1, 14, '2026-07-07 06:00:00', '2026-07-07 06:30:00', 1800, 28.00, 50.40, 2, 0);

-- TZ-DC-002 正在充电中
INSERT INTO charging_order (order_no, car_owner_id, pile_id, start_time, status, deleted) VALUES
('ORD20260707002', 1, 12, '2026-07-07 08:00:00', 1, 0);

-- 更新 TZ-DC-002 状态为使用中（已在上面设置）
-- DX-DC-003 保持故障状态

SELECT '=== 扩展测试数据插入完成 ===' AS msg;
SELECT COUNT(*) AS station_count FROM charging_station WHERE operator_id = 1;
SELECT COUNT(*) AS pile_count FROM charging_pile WHERE deleted = 0;
SELECT COUNT(*) AS order_count FROM charging_order WHERE deleted = 0;
