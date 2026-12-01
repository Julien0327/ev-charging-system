package com.course.ev_charging_system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 结束充电请求参数
 */
@Data
public class ChargingEndDTO {

    @NotNull(message = "消耗电量不能为空")
    private BigDecimal powerConsumed;
}
