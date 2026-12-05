package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ParishionerRequest;
import com.mq76.holyTask_be.dto.ResponseObject;

public interface ParishionerProfileService {
    ResponseObject createParishioner(ParishionerRequest parishionerRequest);

    ResponseObject updateParishioner(ParishionerRequest parishionerRequest);

    ResponseObject getBySubParishId(Integer subParishId);

    ResponseObject getByParishId(Integer parishId);

    ResponseObject findParishioners(Integer parishId, Integer groupId, String name);

    ResponseObject deleteParishioner(Integer parishionerId);

    ResponseObject getAllParishionersOrderByViewDate(Integer parishId);

    ResponseObject setParishionerViewDate(Integer parishionerId);
}
