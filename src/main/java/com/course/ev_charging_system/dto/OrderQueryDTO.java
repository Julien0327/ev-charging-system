package com.course.ev_charging_system.dto;

import lombok.Data;

/**
 * 订单查询请求参数
 */
@Data
public class OrderQueryDTO {

    /** 页码(从1开始) */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;

    /** 订单状态筛选: 1=充电中, 2=已完成, 3=已取消 */
    private Integer status;

    /** 充电站ID筛选(运营商用) */
    private Long stationId;
}
