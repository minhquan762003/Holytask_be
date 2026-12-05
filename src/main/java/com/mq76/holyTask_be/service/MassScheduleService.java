package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassSchedule;
import java.time.LocalDateTime;

public interface MassScheduleService {
    ResponseObject createOrUpdateMass(MassSchedule mass);

    ResponseObject getByPriestId(Integer priestId);

    ResponseObject findByDatetimeBetween(LocalDateTime from, LocalDateTime to);
}
