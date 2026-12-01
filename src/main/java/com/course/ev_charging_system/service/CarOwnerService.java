package com.course.ev_charging_system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.ev_charging_system.dto.*;
import com.course.ev_charging_system.vo.*;

import java.util.List;

/**
 * 车主服务接口
 */
public interface CarOwnerService {

    /** 登录 */
    LoginVO login(LoginDTO dto);

    /** 查询充电桩（支持筛选） */
    List<ChargingPileVO> listPiles(PileQueryDTO dto);

    /** 开始充电 */
    Long startCharging(Long carOwnerId, ChargingStartDTO dto);

    /** 结束充电 */
    void endCharging(Long carOwnerId, Long orderId, ChargingEndDTO dto);

    /** 查看历史订单（分页） */
    Page<ChargingOrderVO> listOrders(Long carOwnerId, OrderQueryDTO dto);
}
