package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.EditProfile;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.PriestProfile;

public interface PriestProfileService {
    ResponseObject createProfile(PriestProfile profile);

    ResponseObject getByUserId(Integer userId);

    ResponseObject getByParishId(Integer parishId);

    ResponseObject updateProfile(EditProfile editProfile, Integer userId);
}
