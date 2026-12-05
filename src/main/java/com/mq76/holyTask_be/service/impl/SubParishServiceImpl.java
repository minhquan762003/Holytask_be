package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.repository.ParishGroupRepository;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.repository.SubParishRepository;
import com.mq76.holyTask_be.service.SubParishService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubParishServiceImpl implements SubParishService {

    /** Client gửi id = -1 khi tạo mới. */
    private static final int NEW_ID = -1;

    private final SubParishRepository subParishRepository;
    private final ParishRepository parishRepository;
    private final ParishGroupRepository parishGroupRepository;

    @Override
    public ResponseObject createOrUpdateSubParish(SubParish subParish) {
        try {
            subParish.setCreatedAt(new Date());
            if (subParish.getId() == NEW_ID) {
                subParish.setId(null);
            }
            Parish parish = parishRepository.findById(subParish.getParish().getId()).orElse(null);
            subParish.setParish(parish);
            subParishRepository.save(subParish);
            return ResponseObject.success(subParish);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByParishId(Integer parishId) {
        try {
            return ResponseObject.success(subParishRepository.findByParish_Id(parishId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findAllSubParishes() {
        try {
            return ResponseObject.success(subParishRepository.findAllOrderByParishId());
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findAllGroups() {
        try {
            return ResponseObject.success(parishGroupRepository.findAll());
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject updateSubParish(SubParish subParish) {
        try {
            if (subParish.getId() == null) {
                return ResponseObject.failure(null);
            }
            SubParish oldSubParish = subParishRepository.findById(subParish.getId()).orElseThrow();
            oldSubParish.setUpdatedAt(new Date());
            oldSubParish.setName(subParish.getName());
            oldSubParish.setParish(subParish.getParish());
            subParishRepository.save(oldSubParish);
            return ResponseObject.success(subParish);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject deleteSubParish(Integer subParishId) {
        try {
            SubParish subParish = subParishRepository.findById(subParishId).orElse(null);
            if (subParish == null) {
                return ResponseObject.failure(null);
            }
            subParishRepository.delete(subParish);
            return ResponseObject.success(subParish);
        } catch (Exception e) {
            return ResponseObject.failure(MessageConstants.SUB_PARISH_USED, null);
        }
    }
}
