package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.security.UserPrincipal;

public interface ParishService {
    ResponseObject createParish(Parish parish, UserPrincipal user);

    ResponseObject findByNameContainingIgnoreCase(String name);

    ResponseObject findByParishId(Integer parishId);

    ResponseObject getAllParish();

    ResponseObject updateParish(Parish parish, UserPrincipal user);

    ResponseObject findUnselectedParishes();

    ResponseObject deleteParish(Integer parishId);
}
