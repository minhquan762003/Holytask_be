package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.MassIntentionRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassSchedule;
import java.time.LocalDateTime;

public interface MassScheduleService {
    ResponseObject createOrUpdateMass(MassSchedule mass);

    ResponseObject getByPriestId(Integer priestId);

    ResponseObject findByDatetimeBetween(LocalDateTime from, LocalDateTime to);

    /** Thánh lễ của giáo xứ trong khoảng thời gian, kèm số ý lễ của mỗi lễ. */
    ResponseObject getByParishInRange(Integer parishId, LocalDateTime from, LocalDateTime to);

    /** Xóa Thánh lễ cùng toàn bộ ý lễ. */
    ResponseObject deleteMass(Integer massId);

    ResponseObject getIntentions(Integer massId);

    ResponseObject saveIntention(MassIntentionRequest request, String username);

    ResponseObject deleteIntention(Integer intentionId);

    ResponseObject setIntentionStatus(Integer intentionId, Integer status);
}
