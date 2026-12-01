package com.course.ev_charging_system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充电订单返回结果
 */
@Data
public class ChargingOrderVO {

    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 车主ID */
    private Long carOwnerId;

    /** 车主姓名 */
    private String carOwnerName;

    /** 车牌号 */
    private String plateNumber;

    /** 充电桩ID */
    private Long pileId;

    /** 充电桩编号 */
    private String pileCode;

    /** 充电站名称 */
    private String stationName;

    /** 开始充电时间 */
    private LocalDateTime startTime;

    /** 结束充电时间 */
    private LocalDateTime endTime;

    /** 充电时长(秒) */
    private Integer duration;

    /** 消耗电量(kWh) */
    private BigDecimal powerConsumed;

    /** 总金额(元) */
    private BigDecimal totalAmount;

    /** 状态: 1=充电中, 2=已完成, 3=已取消 */
    private Integer status;
}
