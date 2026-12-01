package com.course.ev_charging_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 充电站新增/修改请求参数
 */
@Data
public class ChargingStationSaveDTO {

    @NotBlank(message = "充电站名称不能为空")
    private String stationName;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;
}
