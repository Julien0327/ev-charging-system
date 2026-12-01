package com.course.ev_charging_system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 收益统计返回结果
 */
@Data
@AllArgsConstructor
public class RevenueVO {

    /** 充电站ID */
    private Long stationId;

    /** 充电站名称 */
    private String stationName;

    /** 订单数量 */
    private Long orderCount;

    /** 总耗电量(kWh) */
    private BigDecimal totalPower;

    /** 总收益(元) */
    private BigDecimal totalRevenue;
}
