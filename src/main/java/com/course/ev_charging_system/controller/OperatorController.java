package com.course.ev_charging_system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.ev_charging_system.common.Result;
import com.course.ev_charging_system.dto.*;
import com.course.ev_charging_system.service.OperatorService;
import com.course.ev_charging_system.vo.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运营商端控制器
 */
@RestController
@RequestMapping("/api/operator")
public class OperatorController {

    @Autowired
    private OperatorService operatorService;

    // ==================== 登录 ====================

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(operatorService.login(dto));
    }

    // ==================== 充电站管理 ====================

    @GetMapping("/stations")
    public Result<List<ChargingStationVO>> listStations(@RequestParam Long operatorId) {
        return Result.success(operatorService.listStations(operatorId));
    }

    @PostMapping("/stations")
    public Result<Void> saveStation(@RequestParam Long operatorId,
                                     @Valid @RequestBody ChargingStationSaveDTO dto) {
        operatorService.saveStation(operatorId, dto);
        return Result.success();
    }

    // ==================== 充电桩管理 ====================

    @GetMapping("/piles")
    public Result<List<ChargingPileVO>> listPiles(@RequestParam Long operatorId,
                                                   PileQueryDTO dto) {
        return Result.success(operatorService.listPiles(operatorId, dto));
    }

    @GetMapping("/piles/{id}")
    public Result<ChargingPileVO> getPileById(@PathVariable Long id) {
        return Result.success(operatorService.getPileById(id));
    }

    @PostMapping("/piles")
    public Result<Void> savePile(@RequestParam Long operatorId,
                                  @Valid @RequestBody ChargingPileSaveDTO dto) {
        operatorService.savePile(operatorId, dto);
        return Result.success();
    }

    @PutMapping("/piles/{id}")
    public Result<Void> updatePile(@PathVariable Long id,
                                    @Valid @RequestBody ChargingPileSaveDTO dto) {
        operatorService.updatePile(id, dto);
        return Result.success();
    }

    @DeleteMapping("/piles/{id}")
    public Result<Void> deletePile(@PathVariable Long id) {
        operatorService.deletePile(id);
        return Result.success();
    }

    // ==================== 订单查看 ====================

    @GetMapping("/orders")
    public Result<Page<ChargingOrderVO>> listOrders(@RequestParam Long operatorId,
                                                     OrderQueryDTO dto) {
        return Result.success(operatorService.listOrders(operatorId, dto));
    }

    // ==================== 收益统计 ====================

    @GetMapping("/revenue")
    public Result<List<RevenueVO>> getRevenue(@RequestParam Long operatorId) {
        return Result.success(operatorService.getRevenue(operatorId));
    }

    // ==================== 桩使用率分析 ====================

    @GetMapping("/piles/usage")
    public Result<List<PileUsageVO>> getPileUsage(@RequestParam Long operatorId) {
        return Result.success(operatorService.getPileUsage(operatorId));
    }
}
