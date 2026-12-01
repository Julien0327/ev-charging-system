package com.course.ev_charging_system.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 充电桩状态枚举
 */
@Getter
@AllArgsConstructor
public enum PileStatus {

    IDLE(1, "空闲"),
    IN_USE(2, "使用中"),
    FAULT(3, "故障"),
    MAINTENANCE(4, "维护中");

    private final Integer code;
    private final String desc;

    public static PileStatus of(Integer code) {
        for (PileStatus s : values()) {
            if (s.code.equals(code)) return s;
        }
        return null;
    }
}
