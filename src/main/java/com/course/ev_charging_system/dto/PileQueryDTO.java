package com.course.ev_charging_system.dto;

import lombok.Data;

/**
 * 充电桩查询请求参数
 */
@Data
public class PileQueryDTO {

    /** 充电站ID筛选 */
    private Long stationId;

    /** 充电桩状态筛选: 1=空闲, 2=使用中, 3=故障, 4=维护中 */
    private Integer status;

    /** 充电桩类型筛选: 1=快充, 2=慢充 */
    private Integer type;
}
