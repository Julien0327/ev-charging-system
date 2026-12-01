package com.course.ev_charging_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 充电桩新增/修改请求参数
 */
@Data
public class ChargingPileSaveDTO {

    @NotNull(message = "所属充电站不能为空")
    private Long stationId;

    @NotBlank(message = "充电桩编号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{2}-[A-Za-z0-9]{2}-[A-Za-z0-9]{3}$",
             message = "充电桩编号格式需为 XX-XX-XXX（字母或数字，如 CY-DC-001）")
    @Size(min = 9, max = 9, message = "充电桩编号长度必须为 9 位")
    private String pileCode;

    @NotNull(message = "充电桩类型不能为空")
    private Integer type;

    @NotNull(message = "额定功率不能为空")
    private BigDecimal power;

    @NotNull(message = "每度电价格不能为空")
    private BigDecimal pricePerKwh;

    /** 状态: 1=空闲, 2=使用中, 3=故障, 4=维护中（新增时默认空闲，编辑时可改） */
    private Integer status;
}
