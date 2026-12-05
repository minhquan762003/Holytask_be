package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.repository.MassScheduleRepository;
import com.mq76.holyTask_be.service.MassScheduleService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MassScheduleServiceImpl implements MassScheduleService {

    private final MassScheduleRepository repository;

    @Override
    public ResponseObject createOrUpdateMass(MassSchedule mass) {
        try {
            repository.save(mass);
            return ResponseObject.success(mass);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getByPriestId(Integer priestId) {
        try {
            return ResponseObject.success(repository.findByPriest_Id(priestId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByDatetimeBetween(LocalDateTime from, LocalDateTime to) {
        try {
            return ResponseObject.success(repository.findByDatetimeBetween(from, to));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
