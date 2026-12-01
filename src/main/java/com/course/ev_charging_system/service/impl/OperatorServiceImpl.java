package com.course.ev_charging_system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.ev_charging_system.constant.OrderStatus;
import com.course.ev_charging_system.dao.*;
import com.course.ev_charging_system.dto.*;
import com.course.ev_charging_system.entity.*;
import com.course.ev_charging_system.exception.BusinessException;
import com.course.ev_charging_system.service.OperatorService;
import com.course.ev_charging_system.utils.BCryptUtil;
import com.course.ev_charging_system.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 运营商服务实现
 */
@Service
public class OperatorServiceImpl implements OperatorService {

    @Autowired
    private OperatorDAO operatorDAO;
    @Autowired
    private ChargingStationDAO stationDAO;
    @Autowired
    private ChargingPileDAO pileDAO;
    @Autowired
    private ChargingOrderDAO orderDAO;
    @Autowired
    private CarOwnerDAO carOwnerDAO;

    // ==================== 登录 ====================

    @Override
    public LoginVO login(LoginDTO dto) {
        Operator operator = operatorDAO.selectOne(
                new LambdaQueryWrapper<Operator>()
                        .eq(Operator::getUsername, dto.getUsername())
        );
        if (operator == null || !BCryptUtil.matches(dto.getPassword(), operator.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (operator.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        return new LoginVO(operator.getId(), operator.getUsername(), operator.getName());
    }

    // ==================== 充电站管理 ====================

    @Override
    public void saveStation(Long operatorId, ChargingStationSaveDTO dto) {
        ChargingStation station = new ChargingStation();
        station.setOperatorId(operatorId);
        BeanUtils.copyProperties(dto, station);
        station.setStatus(1); // 默认运营中
        stationDAO.insert(station);
    }

    @Override
    public List<ChargingStationVO> listStations(Long operatorId) {
        List<ChargingStation> stations = stationDAO.selectList(
                new LambdaQueryWrapper<ChargingStation>()
                        .eq(ChargingStation::getOperatorId, operatorId)
                        .orderByDesc(ChargingStation::getCreatedAt)
        );
        return stations.stream().map(s -> {
            ChargingStationVO vo = new ChargingStationVO();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    // ==================== 充电桩管理 ====================

    @Override
    public void savePile(Long operatorId, ChargingPileSaveDTO dto) {
        // 校验充电站属于当前运营商
        ChargingStation station = stationDAO.selectById(dto.getStationId());
        if (station == null || !station.getOperatorId().equals(operatorId)) {
            throw new BusinessException(403, "无权操作该充电站");
        }
        // 校验编号唯一
        Long count = pileDAO.selectCount(
                new LambdaQueryWrapper<ChargingPile>()
                        .eq(ChargingPile::getPileCode, dto.getPileCode())
        );
        if (count > 0) {
            throw new BusinessException(400, "充电桩编号已存在");
        }
        ChargingPile pile = new ChargingPile();
        BeanUtils.copyProperties(dto, pile);
        // 状态：不允许手动设为"使用中"
        if (dto.getStatus() != null && dto.getStatus() == 2) {
            throw new BusinessException(400, "不能手动将状态设置为'使用中'");
        }
        pile.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        pileDAO.insert(pile);
    }

    @Override
    public void updatePile(Long pileId, ChargingPileSaveDTO dto) {
        ChargingPile pile = pileDAO.selectById(pileId);
        if (pile == null) {
            throw new BusinessException(404, "充电桩不存在");
        }
        if (pile.getStatus() == 2) {
            throw new BusinessException(400, "充电桩正在使用中，无法编辑");
        }
        // 编号唯一性校验（排除自身）
        Long count = pileDAO.selectCount(
                new LambdaQueryWrapper<ChargingPile>()
                        .eq(ChargingPile::getPileCode, dto.getPileCode())
                        .ne(ChargingPile::getId, pileId)
        );
        if (count > 0) {
            throw new BusinessException(400, "充电桩编号已存在");
        }
        // 不允许手动设为"使用中"
        if (dto.getStatus() != null && dto.getStatus() == 2) {
            throw new BusinessException(400, "不能手动将状态设置为'使用中'");
        }
        // 保存原始状态，防止 copyProperties 覆盖
        Integer originalStatus = pile.getStatus();
        BeanUtils.copyProperties(dto, pile);
        // DTO 传了状态就用传的，没传保持原状态
        pile.setStatus(dto.getStatus() != null ? dto.getStatus() : originalStatus);
        pile.setId(pileId);
        pileDAO.updateById(pile);
    }

    @Override
    public void deletePile(Long pileId) {
        ChargingPile pile = pileDAO.selectById(pileId);
        if (pile == null) {
            throw new BusinessException(404, "充电桩不存在");
        }
        if (pile.getStatus() == 2) {
            throw new BusinessException(400, "充电桩正在使用中，无法删除");
        }
        pileDAO.deleteById(pileId);
    }

    @Override
    public List<ChargingPileVO> listPiles(Long operatorId, PileQueryDTO dto) {
        // 先获取该运营商的所有充电站ID
        List<ChargingStation> stations = stationDAO.selectList(
                new LambdaQueryWrapper<ChargingStation>()
                        .eq(ChargingStation::getOperatorId, operatorId)
        );
        List<Long> stationIds = stations.stream().map(ChargingStation::getId).collect(Collectors.toList());
        if (stationIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 站ID→站名 映射
        Map<Long, String> stationNameMap = stations.stream()
                .collect(Collectors.toMap(ChargingStation::getId, ChargingStation::getStationName));

        // 查询充电桩
        LambdaQueryWrapper<ChargingPile> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ChargingPile::getStationId, stationIds);
        if (dto.getStatus() != null) {
            wrapper.eq(ChargingPile::getStatus, dto.getStatus());
        }
        if (dto.getType() != null) {
            wrapper.eq(ChargingPile::getType, dto.getType());
        }
        wrapper.orderByDesc(ChargingPile::getCreatedAt);

        return pileDAO.selectList(wrapper).stream().map(p -> {
            ChargingPileVO vo = new ChargingPileVO();
            BeanUtils.copyProperties(p, vo);
            vo.setStationName(stationNameMap.get(p.getStationId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public ChargingPileVO getPileById(Long pileId) {
        ChargingPile pile = pileDAO.selectById(pileId);
        if (pile == null) {
            throw new BusinessException(404, "充电桩不存在");
        }
        ChargingStation station = stationDAO.selectById(pile.getStationId());
        ChargingPileVO vo = new ChargingPileVO();
        BeanUtils.copyProperties(pile, vo);
        vo.setStationName(station != null ? station.getStationName() : null);
        return vo;
    }

    // ==================== 订单管理 ====================

    @Override
    public Page<ChargingOrderVO> listOrders(Long operatorId, OrderQueryDTO dto) {
        // 获取该运营商的所有充电站ID
        List<ChargingStation> stations = stationDAO.selectList(
                new LambdaQueryWrapper<ChargingStation>()
                        .eq(ChargingStation::getOperatorId, operatorId)
        );
        List<Long> stationIds = stations.stream().map(ChargingStation::getId).collect(Collectors.toList());
        if (stationIds.isEmpty()) {
            return new Page<>(dto.getPage(), dto.getSize());
        }
        // 站点筛选
        if (dto.getStationId() != null) {
            if (!stationIds.contains(dto.getStationId())) {
                throw new BusinessException(403, "无权查看该充电站订单");
            }
            stationIds = Collections.singletonList(dto.getStationId());
        }
        // 获取这些站下的所有充电桩ID
        List<ChargingPile> piles = pileDAO.selectList(
                new LambdaQueryWrapper<ChargingPile>().in(ChargingPile::getStationId, stationIds)
        );
        List<Long> pileIds = piles.stream().map(ChargingPile::getId).collect(Collectors.toList());
        if (pileIds.isEmpty()) {
            return new Page<>(dto.getPage(), dto.getSize());
        }

        // 分页查询订单
        Page<ChargingOrder> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<ChargingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ChargingOrder::getPileId, pileIds);
        if (dto.getStatus() != null) {
            wrapper.eq(ChargingOrder::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(ChargingOrder::getCreatedAt);
        Page<ChargingOrder> orderPage = orderDAO.selectPage(page, wrapper);

        // 构建 VO — 补充车主、充电桩、充电站信息
        Map<Long, String> pileCodeMap = piles.stream()
                .collect(Collectors.toMap(ChargingPile::getId, ChargingPile::getPileCode));
        Map<Long, String> stationNameMap = new HashMap<>();
        for (ChargingPile p : piles) {
            ChargingStation s = stationDAO.selectById(p.getStationId());
            if (s != null) stationNameMap.put(p.getId(), s.getStationName());
        }

        Page<ChargingOrderVO> voPage = new Page<>(dto.getPage(), dto.getSize(), orderPage.getTotal());
        voPage.setRecords(orderPage.getRecords().stream().map(order -> {
            ChargingOrderVO vo = new ChargingOrderVO();
            BeanUtils.copyProperties(order, vo);
            vo.setPileCode(pileCodeMap.get(order.getPileId()));
            vo.setStationName(stationNameMap.get(order.getPileId()));
            CarOwner owner = carOwnerDAO.selectById(order.getCarOwnerId());
            if (owner != null) {
                vo.setCarOwnerName(owner.getName());
                vo.setPlateNumber(owner.getPlateNumber());
            }
            return vo;
        }).collect(Collectors.toList()));

        return voPage;
    }

    // ==================== 收益统计 ====================

    @Override
    public List<RevenueVO> getRevenue(Long operatorId) {
        // 获取该运营商的所有充电站
        List<ChargingStation> stations = stationDAO.selectList(
                new LambdaQueryWrapper<ChargingStation>()
                        .eq(ChargingStation::getOperatorId, operatorId)
        );

        List<RevenueVO> result = new ArrayList<>();
        for (ChargingStation station : stations) {
            // 获取该站下的所有充电桩ID
            List<ChargingPile> piles = pileDAO.selectList(
                    new LambdaQueryWrapper<ChargingPile>()
                            .eq(ChargingPile::getStationId, station.getId())
            );
            List<Long> pileIds = piles.stream().map(ChargingPile::getId).collect(Collectors.toList());
            if (pileIds.isEmpty()) {
                result.add(new RevenueVO(station.getId(), station.getStationName(), 0L,
                        BigDecimal.ZERO, BigDecimal.ZERO));
                continue;
            }

            // 统计已完成订单
            List<ChargingOrder> orders = orderDAO.selectList(
                    new LambdaQueryWrapper<ChargingOrder>()
                            .in(ChargingOrder::getPileId, pileIds)
                            .eq(ChargingOrder::getStatus, OrderStatus.COMPLETED.getCode())
            );

            long orderCount = orders.size();
            BigDecimal totalPower = orders.stream()
                    .map(o -> o.getPowerConsumed() != null ? o.getPowerConsumed() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalRevenue = orders.stream()
                    .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.add(new RevenueVO(station.getId(), station.getStationName(),
                    orderCount, totalPower, totalRevenue));
        }

        return result;
    }

    // ==================== 桩级别使用率分析 ====================

    @Override
    public List<PileUsageVO> getPileUsage(Long operatorId) {
        // 获取该运营商的所有充电站
        List<ChargingStation> stations = stationDAO.selectList(
                new LambdaQueryWrapper<ChargingStation>()
                        .eq(ChargingStation::getOperatorId, operatorId)
        );
        if (stations.isEmpty()) {
            return Collections.emptyList();
        }

        // 站ID → 站名
        Map<Long, String> stationNameMap = stations.stream()
                .collect(Collectors.toMap(ChargingStation::getId, ChargingStation::getStationName));

        // 获取所有站下的充电桩
        List<Long> stationIds = stations.stream().map(ChargingStation::getId).collect(Collectors.toList());
        List<ChargingPile> piles = pileDAO.selectList(
                new LambdaQueryWrapper<ChargingPile>().in(ChargingPile::getStationId, stationIds)
        );
        if (piles.isEmpty()) {
            return Collections.emptyList();
        }

        List<PileUsageVO> result = new ArrayList<>();

        for (ChargingPile pile : piles) {
            // 统计该桩的已完成订单
            List<ChargingOrder> orders = orderDAO.selectList(
                    new LambdaQueryWrapper<ChargingOrder>()
                            .eq(ChargingOrder::getPileId, pile.getId())
                            .eq(ChargingOrder::getStatus, OrderStatus.COMPLETED.getCode())
            );

            long orderCount = orders.size();
            // 累计充电时长(秒 → 小时)
            long totalSeconds = orders.stream()
                    .mapToInt(o -> o.getDuration() != null ? o.getDuration() : 0)
                    .sum();
            BigDecimal totalHours = BigDecimal.valueOf(totalSeconds)
                    .divide(BigDecimal.valueOf(3600), 2, java.math.RoundingMode.HALF_UP);

            // 累计电量
            BigDecimal totalPower = orders.stream()
                    .map(o -> o.getPowerConsumed() != null ? o.getPowerConsumed() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 累计收益
            BigDecimal totalRevenue = orders.stream()
                    .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            String stationName = stationNameMap.getOrDefault(pile.getStationId(), "-");

            result.add(new PileUsageVO(
                    pile.getId(),
                    pile.getPileCode(),
                    stationName,
                    pile.getType(),
                    orderCount,
                    totalHours,
                    totalPower,
                    totalRevenue
            ));
        }

        // 按收益降序排列
        result.sort((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()));

        return result;
    }
}
