package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Notification;

public interface NotificationService {
    ResponseObject sendNotification(Notification notification);

    ResponseObject getNotificationsByUserId(Integer userId);
}
