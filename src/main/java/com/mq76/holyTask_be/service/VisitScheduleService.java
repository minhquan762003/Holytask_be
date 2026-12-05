package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.VisitSchedule;
import java.util.Date;

public interface VisitScheduleService {
    ResponseObject createScheduleVisit(VisitSchedule visit);

    ResponseObject getVisitsByPriestId(Integer priestId);

    ResponseObject findByDatetimeBetween(Date from, Date to);

    ResponseObject updateScheduleVisit(VisitSchedule visit, Integer id);

    ResponseObject findById(Integer id);

    ResponseObject sendEmailNotification(Integer idVisit, String userEmail);

    ResponseObject deleteScheduleVisit(Integer id);

    ResponseObject findVisitByPriestIdAndDate(String strDate, Integer priestId);

    ResponseObject getVisitByScheduleId(Integer scheduleId);

    ResponseObject setStatusByScheduleId(Integer scheduleId);
}
