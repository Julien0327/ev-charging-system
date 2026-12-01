package com.course.ev_charging_system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充电站返回结果
 */
@Data
public class ChargingStationVO {

    private Long id;

    private Long operatorId;

    private String stationName;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer status;

    private LocalDateTime createdAt;
}
