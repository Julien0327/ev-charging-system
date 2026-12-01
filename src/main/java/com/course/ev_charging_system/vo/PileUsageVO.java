package com.course.ev_charging_system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 充电桩使用率分析
 */
@Data
@AllArgsConstructor
public class PileUsageVO {

    /** 充电桩ID */
    private Long pileId;

    /** 充电桩编号 */
    private String pileCode;

    /** 所属充电站名称 */
    private String stationName;

    /** 类型: 1=快充, 2=慢充 */
    private Integer type;

    /** 已完成订单数 */
    private Long orderCount;

    /** 累计充电时长(小时) */
    private BigDecimal totalHours;

    /** 累计电量(kWh) */
    private BigDecimal totalPower;

    /** 累计收益(元) */
    private BigDecimal totalRevenue;
}
