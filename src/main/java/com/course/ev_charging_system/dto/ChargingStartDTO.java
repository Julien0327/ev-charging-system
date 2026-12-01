package com.course.ev_charging_system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 开始充电请求参数
 */
@Data
public class ChargingStartDTO {

    @NotNull(message = "充电桩ID不能为空")
    private Long pileId;
}
