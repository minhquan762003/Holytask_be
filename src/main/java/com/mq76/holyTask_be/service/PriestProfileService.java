package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.EditProfile;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.PriestProfile;

public interface PriestProfileService {
    ResponseObject createProfile(PriestProfile profile);

    ResponseObject getByUserId(Integer userId);

    ResponseObject getByParishId(Integer parishId);

    /**
     * @param allowParishChange chỉ quản trị hệ thống được đổi giáo xứ qua hồ sơ; các trường hợp khác
     *     giáo xứ do cấp trên bổ nhiệm (API /api/access/users/{id}/assignment).
     */
    ResponseObject updateProfile(EditProfile editProfile, Integer userId, boolean allowParishChange);
}
