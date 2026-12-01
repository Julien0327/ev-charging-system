package com.course.ev_charging_system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.ev_charging_system.common.Result;
import com.course.ev_charging_system.dto.*;
import com.course.ev_charging_system.service.CarOwnerService;
import com.course.ev_charging_system.vo.ChargingOrderVO;
import com.course.ev_charging_system.vo.ChargingPileVO;
import com.course.ev_charging_system.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车主端控制器
 */
@RestController
@RequestMapping("/api/car-owner")
public class CarOwnerController {

    @Autowired
    private CarOwnerService carOwnerService;

    // ==================== 登录 ====================

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(carOwnerService.login(dto));
    }

    // ==================== 查询充电桩 ====================

    @GetMapping("/piles")
    public Result<List<ChargingPileVO>> listPiles(PileQueryDTO dto) {
        return Result.success(carOwnerService.listPiles(dto));
    }

    // ==================== 充电操作 ====================

    @PostMapping("/orders/start")
    public Result<Long> startCharging(@RequestParam Long carOwnerId,
                                       @Valid @RequestBody ChargingStartDTO dto) {
        Long orderId = carOwnerService.startCharging(carOwnerId, dto);
        return Result.<Long>success("开始充电成功", orderId);
    }

    @PutMapping("/orders/{id}/end")
    public Result<Void> endCharging(@RequestParam Long carOwnerId,
                                     @PathVariable Long id,
                                     @Valid @RequestBody ChargingEndDTO dto) {
        carOwnerService.endCharging(carOwnerId, id, dto);
        return Result.success();
    }

    // ==================== 历史订单 ====================

    @GetMapping("/orders")
    public Result<Page<ChargingOrderVO>> listOrders(@RequestParam Long carOwnerId,
                                                     OrderQueryDTO dto) {
        return Result.success(carOwnerService.listOrders(carOwnerId, dto));
    }
}
