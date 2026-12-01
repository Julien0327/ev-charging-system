package com.course.ev_charging_system.service;

import com.course.ev_charging_system.dto.RegisterDTO;

public interface RegisterService {

    void registerOperator(RegisterDTO dto);

    void registerCarOwner(RegisterDTO dto);
}
