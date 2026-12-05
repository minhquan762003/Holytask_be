package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.SubParish;

public interface SubParishService {
    ResponseObject createOrUpdateSubParish(SubParish subParish);

    ResponseObject findByParishId(Integer parishId);

    ResponseObject findAllSubParishes();

    ResponseObject findAllGroups();

    ResponseObject updateSubParish(SubParish subParish);

    ResponseObject deleteSubParish(Integer subParishId);
}
