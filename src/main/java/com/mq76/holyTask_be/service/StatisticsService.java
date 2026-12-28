package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;

public interface StatisticsService {
    /** priestId có thể null: khi đó không thống kê lịch thăm viếng. */
    ResponseObject getParishStatistics(Integer parishId, Integer priestId, Integer year);
}
