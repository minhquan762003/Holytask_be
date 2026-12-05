package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Report;
import com.mq76.holyTask_be.enums.ReportType;

public interface ReportService {
    ResponseObject createOrUpdateReport(Report report);

    ResponseObject findByPriestId(Integer priestId);

    ResponseObject findByType(ReportType type);
}
