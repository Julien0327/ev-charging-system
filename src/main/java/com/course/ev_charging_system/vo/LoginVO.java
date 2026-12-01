package com.course.ev_charging_system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录返回结果
 */
@Data
@AllArgsConstructor
public class LoginVO {

    private Long userId;

    private String username;

    private String name;
}
