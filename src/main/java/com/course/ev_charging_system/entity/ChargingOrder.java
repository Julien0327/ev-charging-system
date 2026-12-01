package com.course.ev_charging_system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充电订单实体
 */
@Data
@TableName("charging_order")
public class ChargingOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单编号(唯一) */
    private String orderNo;

    /** 车主ID */
    private Long carOwnerId;

    /** 充电桩ID */
    private Long pileId;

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

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 逻辑删除: 0=正常, 1=已删除 */
    @TableLogic
    private Integer deleted;
}
