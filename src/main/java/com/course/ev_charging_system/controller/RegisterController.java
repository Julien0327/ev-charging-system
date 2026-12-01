package com.course.ev_charging_system.controller;

import com.course.ev_charging_system.common.Result;
import com.course.ev_charging_system.dto.RegisterDTO;
import com.course.ev_charging_system.service.RegisterService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 注册控制器
 */
@RestController
@RequestMapping("/api")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @PostMapping("/operator/register")
    public Result<Void> registerOperator(@Valid @RequestBody RegisterDTO dto) {
        registerService.registerOperator(dto);
        return Result.success();
    }

    @PostMapping("/car-owner/register")
    public Result<Void> registerCarOwner(@Valid @RequestBody RegisterDTO dto) {
        registerService.registerCarOwner(dto);
        return Result.success();
    }
}
