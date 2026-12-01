package com.course.ev_charging_system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.ev_charging_system.dao.CarOwnerDAO;
import com.course.ev_charging_system.dao.OperatorDAO;
import com.course.ev_charging_system.dto.RegisterDTO;
import com.course.ev_charging_system.entity.CarOwner;
import com.course.ev_charging_system.entity.Operator;
import com.course.ev_charging_system.exception.BusinessException;
import com.course.ev_charging_system.service.RegisterService;
import com.course.ev_charging_system.utils.BCryptUtil;
import org.springframework.stereotype.Service;

/**
 * 注册服务
 */
@Service
public class RegisterServiceImpl implements RegisterService {

    private final OperatorDAO operatorDAO;
    private final CarOwnerDAO carOwnerDAO;

    public RegisterServiceImpl(OperatorDAO operatorDAO, CarOwnerDAO carOwnerDAO) {
        this.operatorDAO = operatorDAO;
        this.carOwnerDAO = carOwnerDAO;
    }

    @Override
    public void registerOperator(RegisterDTO dto) {
        // 校验用户名唯一
        Long count = operatorDAO.selectCount(
                new LambdaQueryWrapper<Operator>()
                        .eq(Operator::getUsername, dto.getUsername())
        );
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }

        Operator operator = new Operator();
        operator.setUsername(dto.getUsername());
        operator.setPasswordHash(BCryptUtil.encode(dto.getPassword())); // ← 哈希密码！
        operator.setName(dto.getName());
        operator.setPhone(dto.getPhone());
        operator.setEmail(dto.getEmail());
        operator.setStatus(1);

        operatorDAO.insert(operator);
    }

    @Override
    public void registerCarOwner(RegisterDTO dto) {
        // 校验用户名唯一
        Long count = carOwnerDAO.selectCount(
                new LambdaQueryWrapper<CarOwner>()
                        .eq(CarOwner::getUsername, dto.getUsername())
        );
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }

        CarOwner owner = new CarOwner();
        owner.setUsername(dto.getUsername());
        owner.setPasswordHash(BCryptUtil.encode(dto.getPassword())); // ← 哈希密码！
        owner.setName(dto.getName());
        owner.setPhone(dto.getPhone());
        owner.setPlateNumber(dto.getPlateNumber());
        owner.setStatus(1);

        carOwnerDAO.insert(owner);
    }
}
