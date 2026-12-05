package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByUser_Id(Integer userId);
    List<Notification> findByUser_IdAndIsReadFalse(Integer userId);
}
