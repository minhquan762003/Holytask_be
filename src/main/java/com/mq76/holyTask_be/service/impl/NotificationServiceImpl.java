package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Notification;
import com.mq76.holyTask_be.repository.NotificationRepository;
import com.mq76.holyTask_be.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    @Override
    public ResponseObject sendNotification(Notification notification) {
        try {
            return ResponseObject.success(repository.save(notification));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getNotificationsByUserId(Integer userId) {
        try {
            return ResponseObject.success(repository.findByUser_Id(userId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
