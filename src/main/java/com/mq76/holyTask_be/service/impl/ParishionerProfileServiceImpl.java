package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ParishionerRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.ParishGroup;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.repository.ParishGroupRepository;
import com.mq76.holyTask_be.repository.ParishionerProfileRepository;
import com.mq76.holyTask_be.repository.SubParishRepository;
import com.mq76.holyTask_be.service.ParishionerProfileService;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParishionerProfileServiceImpl implements ParishionerProfileService {

    /** Giá trị client gửi lên khi không lọc theo hội đoàn / tên. */
    private static final int NO_GROUP_FILTER = -1;
    private static final String NO_NAME_FILTER = "null";

    private final ParishionerProfileRepository repository;
    private final ParishGroupRepository parishGroupRepository;
    private final SubParishRepository subParishRepository;

    @Override
    public ResponseObject createParishioner(ParishionerRequest request) {
        try {
            if (repository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
                return ResponseObject.failure(MessageConstants.NUMBER_EXISTED, null);
            }

            ParishionerProfile profile = new ParishionerProfile();
            profile.setPhoneNumber(request.getPhoneNumber().trim());
            profile.setFullName(request.getFullName().trim());
            profile.setAddress(request.getAddress().trim());
            profile.setDateOfBirth(request.getBirthDate());
            profile.setParishGroup(parishGroupRepository.getReferenceById(request.getParishGroupId()));
            profile.setSubParish(subParishRepository.getReferenceById(request.getSubParishId()));
            profile.setImgUrl(request.getImgUrl().isEmpty() ? MessageConstants.IMG_URL_DEFAULT : request.getImgUrl());
            profile.setCreatedUser(request.getCreatedUser());
            profile.setCreatedAt(new Date());

            repository.save(profile);
            return ResponseObject.success(profile);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject updateParishioner(ParishionerRequest request) {
        Optional<ParishionerProfile> existingOpt = repository.findById(request.getId());
        if (existingOpt.isEmpty()) {
            return ResponseObject.failure(MessageConstants.PARISHIONER_NOT_FOUND, null);
        }

        ParishionerProfile existing = existingOpt.get();
        boolean phoneChanged = !existing.getPhoneNumber().equals(request.getPhoneNumber());
        if (phoneChanged && repository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            return ResponseObject.failure(MessageConstants.NUMBER_EXISTED, null);
        }

        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setFullName(request.getFullName());
        existing.setDateOfBirth(request.getBirthDate());
        existing.setAddress(request.getAddress());

        if (request.getSubParishId() != null) {
            SubParish subParish = subParishRepository.getReferenceById(request.getSubParishId());
            existing.setSubParish(subParish);
        }
        if (request.getParishGroupId() != null) {
            ParishGroup parishGroup = parishGroupRepository.getReferenceById(request.getParishGroupId());
            existing.setParishGroup(parishGroup);
        }

        existing.setImgUrl(request.getImgUrl());
        existing.setUpdatedAt(new Date());

        return ResponseObject.success(repository.save(existing));
    }

    @Override
    public ResponseObject getBySubParishId(Integer subParishId) {
        try {
            return ResponseObject.success(repository.findBySubParish_Id(subParishId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getByParishId(Integer parishId) {
        try {
            return ResponseObject.success(repository.findByParishId(parishId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findParishioners(Integer parishId, Integer groupId, String name) {
        try {
            boolean hasGroup = groupId != NO_GROUP_FILTER;
            boolean hasName = !Objects.equals(name, NO_NAME_FILTER);

            List<ParishionerProfile> result;
            if (hasGroup && hasName) {
                result = repository.searchByParishIdAndGroupIdAndName(parishId, groupId, name);
            } else if (hasGroup) {
                result = repository.findByParishIdAndGroupId(parishId, groupId);
            } else if (hasName) {
                result = repository.findByNameAndParishId(parishId, name);
            } else {
                result = repository.findByParishId(parishId);
            }
            return ResponseObject.success(result);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject deleteParishioner(Integer parishionerId) {
        try {
            repository.deleteById(parishionerId);
            return ResponseObject.success(null);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getAllParishionersOrderByViewDate(Integer parishId) {
        try {
            return ResponseObject.success(repository.findByParishIdOrderByViewDateDesc(parishId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject setParishionerViewDate(Integer parishionerId) {
        try {
            ParishionerProfile found = repository.findById(parishionerId).orElseThrow();
            found.setViewDate(new Date());
            repository.save(found);
            return ResponseObject.success(found);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
