package com.course.ev_charging_system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.ev_charging_system.dto.*;
import com.course.ev_charging_system.vo.*;

import java.util.List;

/**
 * 运营商服务接口
 */
public interface OperatorService {

    /** 登录 */
    LoginVO login(LoginDTO dto);

    /** 新增充电站 */
    void saveStation(Long operatorId, ChargingStationSaveDTO dto);

    /** 我的充电站列表 */
    List<ChargingStationVO> listStations(Long operatorId);

    /** 新增充电桩 */
    void savePile(Long operatorId, ChargingPileSaveDTO dto);

    /** 修改充电桩 */
    void updatePile(Long pileId, ChargingPileSaveDTO dto);

    /** 删除充电桩（逻辑删除） */
    void deletePile(Long pileId);

    /** 我的充电桩列表（支持筛选） */
    List<ChargingPileVO> listPiles(Long operatorId, PileQueryDTO dto);

    /** 充电桩详情 */
    ChargingPileVO getPileById(Long pileId);

    /** 查看订单（分页） */
    Page<ChargingOrderVO> listOrders(Long operatorId, OrderQueryDTO dto);

    /** 收益统计 */
    List<RevenueVO> getRevenue(Long operatorId);

    /** 桩级别使用率分析 */
    List<PileUsageVO> getPileUsage(Long operatorId);
}
