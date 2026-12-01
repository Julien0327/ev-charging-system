package com.course.ev_charging_system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充电桩返回结果
 */
@Data
public class ChargingPileVO {

    private Long id;

    private Long stationId;

    /** 所属充电站名称 */
    private String stationName;

    /** 充电桩编号 */
    private String pileCode;

    /** 类型: 1=快充, 2=慢充 */
    private Integer type;

    /** 额定功率(kW) */
    private BigDecimal power;

    /** 每度电价格(元) */
    private BigDecimal pricePerKwh;

    /** 状态: 1=空闲, 2=使用中, 3=故障, 4=维护中 */
    private Integer status;

    private LocalDateTime createdAt;
}
