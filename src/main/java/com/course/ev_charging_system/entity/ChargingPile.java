package com.course.ev_charging_system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充电桩实体
 */
@Data
@TableName("charging_pile")
public class ChargingPile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属充电站ID */
    private Long stationId;

    /** 充电桩编号(唯一) */
    private String pileCode;

    /** 类型: 1=快充(DC), 2=慢充(AC) */
    private Integer type;

    /** 额定功率(kW) */
    private BigDecimal power;

    /** 每度电价格(元) */
    private BigDecimal pricePerKwh;

    /** 状态: 1=空闲, 2=使用中, 3=故障, 4=维护中 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 逻辑删除: 0=正常, 1=已删除 */
    @TableLogic
    private Integer deleted;
}
