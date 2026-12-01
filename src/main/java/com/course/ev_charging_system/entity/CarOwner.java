package com.course.ev_charging_system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 车主实体
 */
@Data
@TableName("car_owner")
public class CarOwner {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名 */
    private String username;

    /** 密码哈希值(BCrypt) */
    private String passwordHash;

    /** 车主姓名 */
    private String name;

    /** 手机号 */
    private String phone;

    /** 车牌号(如: 京A12345) */
    private String plateNumber;

    /** 状态: 1=正常, 0=禁用 */
    private Integer status;

    /** 注册时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 逻辑删除: 0=正常, 1=已删除 */
    @TableLogic
    private Integer deleted;
}
