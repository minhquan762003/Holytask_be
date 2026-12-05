package com.mq76.holyTask_be.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Lưu các lịch (scheduleId) mà client đã xác nhận nhận thông báo, để scheduler không gửi lại.
 */
@Component
public class ScheduleAckRegistry {

    private final Set<Integer> acknowledged = ConcurrentHashMap.newKeySet();

    public void acknowledge(Integer scheduleId) {
        acknowledged.add(scheduleId);
    }

    public boolean isAcknowledged(Integer scheduleId) {
        return acknowledged.contains(scheduleId);
    }
}
