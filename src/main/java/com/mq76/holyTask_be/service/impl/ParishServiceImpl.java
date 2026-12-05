package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.ParishService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParishServiceImpl implements ParishService {

    private final ParishRepository repository;

    @Override
    public ResponseObject createParish(Parish parish, UserPrincipal user) {
        try {
            parish.setCreatedAt(new Date());
            parish.setCreatedUser(user.getUsername());
            parish.setIsSelected(0);
            repository.save(parish);
            return ResponseObject.success(parish);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByNameContainingIgnoreCase(String name) {
        try {
            return ResponseObject.success(repository.findByNameContainingIgnoreCase(name));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByParishId(Integer parishId) {
        try {
            return ResponseObject.success(repository.findById(parishId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getAllParish() {
        try {
            return ResponseObject.success(repository.findAll());
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject updateParish(Parish parish, UserPrincipal user) {
        try {
            Parish foundParish = repository.findById(parish.getId()).orElseThrow();
            foundParish.setName(parish.getName());
            foundParish.setLocation(parish.getLocation());
            foundParish.setUpdatedUser(user.getUsername());
            foundParish.setUpdatedAt(new Date());
            repository.save(foundParish);
            return ResponseObject.success(foundParish);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findUnselectedParishes() {
        try {
            return ResponseObject.success(repository.findUnselected());
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject deleteParish(Integer parishId) {
        try {
            Parish parish = repository.findById(parishId).orElseThrow();
            repository.delete(parish);
            return ResponseObject.success(parish);
        } catch (Exception e) {
            return ResponseObject.failure(MessageConstants.PARISH_USED, null);
        }
    }
}
