package com.course.ev_charging_system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充电站实体
 */
@Data
@TableName("charging_station")
public class ChargingStation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属运营商ID */
    private Long operatorId;

    /** 充电站名称 */
    private String stationName;

    /** 详细地址 */
    private String address;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 状态: 1=运营中, 0=已关闭 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 逻辑删除: 0=正常, 1=已删除 */
    @TableLogic
    private Integer deleted;
}
