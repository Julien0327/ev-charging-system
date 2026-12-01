package com.course.ev_charging_system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.ev_charging_system.constant.OrderStatus;
import com.course.ev_charging_system.constant.PileStatus;
import com.course.ev_charging_system.dao.*;
import com.course.ev_charging_system.dto.*;
import com.course.ev_charging_system.entity.*;
import com.course.ev_charging_system.exception.BusinessException;
import com.course.ev_charging_system.service.CarOwnerService;
import com.course.ev_charging_system.utils.BCryptUtil;
import com.course.ev_charging_system.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 车主服务实现
 */
@Service
public class CarOwnerServiceImpl implements CarOwnerService {

    @Autowired
    private CarOwnerDAO carOwnerDAO;
    @Autowired
    private ChargingPileDAO pileDAO;
    @Autowired
    private ChargingOrderDAO orderDAO;
    @Autowired
    private ChargingStationDAO stationDAO;

    // ==================== 登录 ====================

    @Override
    public LoginVO login(LoginDTO dto) {
        CarOwner owner = carOwnerDAO.selectOne(
                new LambdaQueryWrapper<CarOwner>()
                        .eq(CarOwner::getUsername, dto.getUsername())
        );
        if (owner == null || !BCryptUtil.matches(dto.getPassword(), owner.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (owner.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        return new LoginVO(owner.getId(), owner.getUsername(), owner.getName());
    }

    // ==================== 查询充电桩 ====================

    @Override
    public List<ChargingPileVO> listPiles(PileQueryDTO dto) {
        LambdaQueryWrapper<ChargingPile> wrapper = new LambdaQueryWrapper<>();
        if (dto.getStationId() != null) {
            wrapper.eq(ChargingPile::getStationId, dto.getStationId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(ChargingPile::getStatus, dto.getStatus());
        }
        if (dto.getType() != null) {
            wrapper.eq(ChargingPile::getType, dto.getType());
        }
        wrapper.orderByAsc(ChargingPile::getStatus)  // 空闲优先
               .orderByDesc(ChargingPile::getCreatedAt);

        return pileDAO.selectList(wrapper).stream().map(pile -> {
            ChargingPileVO vo = new ChargingPileVO();
            BeanUtils.copyProperties(pile, vo);
            ChargingStation station = stationDAO.selectById(pile.getStationId());
            if (station != null) {
                vo.setStationName(station.getStationName());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    // ==================== 开始充电 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startCharging(Long carOwnerId, ChargingStartDTO dto) {
        // 校验充电桩
        ChargingPile pile = pileDAO.selectById(dto.getPileId());
        if (pile == null) {
            throw new BusinessException(404, "充电桩不存在");
        }
        if (!pile.getStatus().equals(PileStatus.IDLE.getCode())) {
            throw new BusinessException(400, "充电桩当前不可用（状态: " +
                    PileStatus.of(pile.getStatus()).getDesc() + "）");
        }
        // 校验车主
        CarOwner owner = carOwnerDAO.selectById(carOwnerId);
        if (owner == null) {
            throw new BusinessException(404, "车主不存在");
        }
        // 更新充电桩为"使用中"
        pile.setStatus(PileStatus.IN_USE.getCode());
        pileDAO.updateById(pile);

        // 创建订单
        ChargingOrder order = new ChargingOrder();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        order.setCarOwnerId(carOwnerId);
        order.setPileId(dto.getPileId());
        order.setStartTime(LocalDateTime.now());
        order.setStatus(OrderStatus.CHARGING.getCode());
        orderDAO.insert(order);

        return order.getId();
    }

    // ==================== 结束充电 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endCharging(Long carOwnerId, Long orderId, ChargingEndDTO dto) {
        // 校验订单
        ChargingOrder order = orderDAO.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getCarOwnerId().equals(carOwnerId)) {
            throw new BusinessException(403, "无权操作该订单");
        }
        if (!order.getStatus().equals(OrderStatus.CHARGING.getCode())) {
            throw new BusinessException(400, "订单状态异常，当前状态: " +
                    OrderStatus.of(order.getStatus()).getDesc());
        }

        // 获取充电桩电价
        ChargingPile pile = pileDAO.selectById(order.getPileId());

        // 计算订单数据
        LocalDateTime endTime = LocalDateTime.now();
        long durationSeconds = Duration.between(order.getStartTime(), endTime).getSeconds();
        BigDecimal totalAmount = dto.getPowerConsumed()
                .multiply(pile.getPricePerKwh())
                .setScale(2, java.math.RoundingMode.HALF_UP);

        // 更新订单
        order.setEndTime(endTime);
        order.setDuration((int) durationSeconds);
        order.setPowerConsumed(dto.getPowerConsumed());
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.COMPLETED.getCode());
        orderDAO.updateById(order);

        // 释放充电桩
        pile.setStatus(PileStatus.IDLE.getCode());
        pileDAO.updateById(pile);
    }

    // ==================== 历史订单 ====================

    @Override
    public Page<ChargingOrderVO> listOrders(Long carOwnerId, OrderQueryDTO dto) {
        Page<ChargingOrder> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<ChargingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChargingOrder::getCarOwnerId, carOwnerId);
        if (dto.getStatus() != null) {
            wrapper.eq(ChargingOrder::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(ChargingOrder::getCreatedAt);
        Page<ChargingOrder> orderPage = orderDAO.selectPage(page, wrapper);

        // 补充充电桩和充电站信息
        Page<ChargingOrderVO> voPage = new Page<>(dto.getPage(), dto.getSize(), orderPage.getTotal());
        voPage.setRecords(orderPage.getRecords().stream().map(order -> {
            ChargingOrderVO vo = new ChargingOrderVO();
            BeanUtils.copyProperties(order, vo);

            ChargingPile pile = pileDAO.selectById(order.getPileId());
            if (pile != null) {
                vo.setPileCode(pile.getPileCode());
                ChargingStation station = stationDAO.selectById(pile.getStationId());
                if (station != null) {
                    vo.setStationName(station.getStationName());
                }
            }
            return vo;
        }).collect(Collectors.toList()));

        return voPage;
    }
}
