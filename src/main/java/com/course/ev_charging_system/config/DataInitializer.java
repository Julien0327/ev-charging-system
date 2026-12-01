package com.course.ev_charging_system.config;

import com.course.ev_charging_system.dao.*;
import com.course.ev_charging_system.entity.*;
import com.course.ev_charging_system.utils.BCryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测试数据初始化（仅在数据为空时插入）
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private OperatorDAO operatorDAO;
    @Autowired
    private CarOwnerDAO carOwnerDAO;
    @Autowired
    private ChargingStationDAO stationDAO;
    @Autowired
    private ChargingPileDAO pileDAO;
    @Autowired
    private ChargingOrderDAO orderDAO;

    @Override
    public void run(String... args) {
        if (operatorDAO.selectCount(null) > 0) {
            System.out.println("========== 已有数据，跳过初始化 ==========");
            return;
        }
        System.out.println("========== 开始插入测试数据 ==========");

        // ---- 1. 运营商 ----
        Operator op = new Operator();
        op.setUsername("admin");
        op.setPasswordHash(BCryptUtil.encode("123456"));
        op.setName("星星充电运营商");
        op.setPhone("13800001111");
        op.setEmail("admin@starcharge.com");
        op.setStatus(1);
        operatorDAO.insert(op);
        System.out.println("√ 运营商: admin / 123456");

        // ---- 2. 车主 ----
        CarOwner owner1 = new CarOwner();
        owner1.setUsername("zhangsan");
        owner1.setPasswordHash(BCryptUtil.encode("123456"));
        owner1.setName("张三");
        owner1.setPhone("13900001111");
        owner1.setPlateNumber("京A12345");
        owner1.setStatus(1);
        carOwnerDAO.insert(owner1);

        CarOwner owner2 = new CarOwner();
        owner2.setUsername("lisi");
        owner2.setPasswordHash(BCryptUtil.encode("123456"));
        owner2.setName("李四");
        owner2.setPhone("13900002222");
        owner2.setPlateNumber("沪B67890");
        owner2.setStatus(1);
        carOwnerDAO.insert(owner2);
        System.out.println("√ 车主: zhangsan / 123456, lisi / 123456");

        // ---- 3. 充电站 ----
        ChargingStation station1 = new ChargingStation();
        station1.setOperatorId(op.getId());
        station1.setStationName("朝阳区星星充电站");
        station1.setAddress("北京市朝阳区望京SOHO地下B1层");
        station1.setLongitude(new BigDecimal("116.481488"));
        station1.setLatitude(new BigDecimal("39.990464"));
        station1.setStatus(1);
        stationDAO.insert(station1);

        ChargingStation station2 = new ChargingStation();
        station2.setOperatorId(op.getId());
        station2.setStationName("海淀区星星充电站");
        station2.setAddress("北京市海淀区中关村科技园A区");
        station2.setLongitude(new BigDecimal("116.310316"));
        station2.setLatitude(new BigDecimal("39.983424"));
        station2.setStatus(1);
        stationDAO.insert(station2);
        System.out.println("√ 充电站: 2个");

        // ---- 4. 充电桩 ----
        // 朝阳站：2个快充 + 1个慢充
        ChargingPile pile1 = new ChargingPile();
        pile1.setStationId(station1.getId());
        pile1.setPileCode("CY-DC-001");
        pile1.setType(1); // 快充
        pile1.setPower(new BigDecimal("120.00"));
        pile1.setPricePerKwh(new BigDecimal("1.2000"));
        pile1.setStatus(1); // 空闲
        pileDAO.insert(pile1);

        ChargingPile pile2 = new ChargingPile();
        pile2.setStationId(station1.getId());
        pile2.setPileCode("CY-DC-002");
        pile2.setType(1); // 快充
        pile2.setPower(new BigDecimal("120.00"));
        pile2.setPricePerKwh(new BigDecimal("1.2000"));
        pile2.setStatus(1);
        pileDAO.insert(pile2);

        ChargingPile pile3 = new ChargingPile();
        pile3.setStationId(station1.getId());
        pile3.setPileCode("CY-AC-001");
        pile3.setType(2); // 慢充
        pile3.setPower(new BigDecimal("7.00"));
        pile3.setPricePerKwh(new BigDecimal("0.8000"));
        pile3.setStatus(1);
        pileDAO.insert(pile3);

        // 海淀站：1个快充 + 1个慢充
        ChargingPile pile4 = new ChargingPile();
        pile4.setStationId(station2.getId());
        pile4.setPileCode("HD-DC-001");
        pile4.setType(1);
        pile4.setPower(new BigDecimal("60.00"));
        pile4.setPricePerKwh(new BigDecimal("1.1000"));
        pile4.setStatus(1);
        pileDAO.insert(pile4);

        ChargingPile pile5 = new ChargingPile();
        pile5.setStationId(station2.getId());
        pile5.setPileCode("HD-AC-001");
        pile5.setType(2);
        pile5.setPower(new BigDecimal("7.00"));
        pile5.setPricePerKwh(new BigDecimal("0.7500"));
        pile5.setStatus(1);
        pileDAO.insert(pile5);

        // 故障桩（朝阳站）
        ChargingPile pile6 = new ChargingPile();
        pile6.setStationId(station1.getId());
        pile6.setPileCode("CY-DC-003");
        pile6.setType(1); // 快充
        pile6.setPower(new BigDecimal("120.00"));
        pile6.setPricePerKwh(new BigDecimal("1.2000"));
        pile6.setStatus(3); // 故障
        pileDAO.insert(pile6);

        // 维护中的桩（海淀站）
        ChargingPile pile7 = new ChargingPile();
        pile7.setStationId(station2.getId());
        pile7.setPileCode("HD-AC-002");
        pile7.setType(2); // 慢充
        pile7.setPower(new BigDecimal("7.00"));
        pile7.setPricePerKwh(new BigDecimal("0.7500"));
        pile7.setStatus(4); // 维护中
        pileDAO.insert(pile7);
        System.out.println("√ 充电桩: 7个 (4快充 + 3慢充，含1故障 + 1维护中)");

        // ---- 5. 示例订单 ----
        ChargingOrder order1 = new ChargingOrder();
        order1.setOrderNo("ORD20260701001");
        order1.setCarOwnerId(owner1.getId());
        order1.setPileId(pile1.getId());
        order1.setStartTime(LocalDateTime.of(2026, 7, 1, 10, 0, 0));
        order1.setEndTime(LocalDateTime.of(2026, 7, 1, 11, 30, 0));
        order1.setDuration(5400); // 1.5小时
        order1.setPowerConsumed(new BigDecimal("45.50"));
        order1.setTotalAmount(new BigDecimal("54.60"));
        order1.setStatus(2); // 已完成
        orderDAO.insert(order1);

        ChargingOrder order2 = new ChargingOrder();
        order2.setOrderNo("ORD20260702001");
        order2.setCarOwnerId(owner2.getId());
        order2.setPileId(pile4.getId());
        order2.setStartTime(LocalDateTime.of(2026, 7, 2, 14, 0, 0));
        order2.setEndTime(LocalDateTime.of(2026, 7, 2, 15, 0, 0));
        order2.setDuration(3600);
        order2.setPowerConsumed(new BigDecimal("32.00"));
        order2.setTotalAmount(new BigDecimal("35.20"));
        order2.setStatus(2); // 已完成
        orderDAO.insert(order2);

        ChargingOrder order3 = new ChargingOrder();
        order3.setOrderNo("ORD20260703001");
        order3.setCarOwnerId(owner1.getId());
        order3.setPileId(pile5.getId());
        order3.setStartTime(LocalDateTime.of(2026, 7, 3, 9, 0, 0));
        order3.setStatus(1); // 充电中
        orderDAO.insert(order3);
        // 更新桩状态为使用中
        pile5.setStatus(2);
        pileDAO.updateById(pile5);
        System.out.println("√ 示例订单: 3条 (2已完成 + 1充电中)");

        System.out.println("========== 测试数据初始化完成 ==========");
        System.out.println();
        System.out.println("  运营商登录: admin / 123456    → POST /api/operator/login");
        System.out.println("  车主登录:   zhangsan / 123456 → POST /api/car-owner/login");
        System.out.println("  车主登录:   lisi / 123456     → POST /api/car-owner/login");
        System.out.println();
    }
}
