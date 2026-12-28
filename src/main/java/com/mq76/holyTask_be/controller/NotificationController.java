package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Notification;
import com.mq76.holyTask_be.service.NotificationService;
import com.mq76.holyTask_be.service.ScheduleAckRegistry;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController extends BaseController {

    private final NotificationService notificationService;
    private final ScheduleAckRegistry ackRegistry;

    @PostMapping("/add")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> addNotification(@RequestBody Notification notification) {
        return respond(notificationService.sendNotification(notification));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("@access.isSelfUser(#userId)")
    public ResponseEntity<ResponseObject> getNotificationsByUserId(@PathVariable Integer userId) {
        return respond(notificationService.getNotificationsByUserId(userId));
    }

    /** Client xác nhận đã nhận thông báo cho lịch => scheduler không nhắc lại nữa. */
    @PostMapping("/ack")
    @PreAuthorize("isAuthenticated()")
        public ResponseEntity<ResponseObject> acknowledge(@RequestBody Map<String, Integer> body) {
        Integer scheduleId = body.get("scheduleId");
        if (scheduleId == null) {
            return ResponseEntity.badRequest().body(null);
        }
        ackRegistry.acknowledge(scheduleId);
        return ResponseEntity.ok(
            new ResponseObject(MessageConstants.OK, "Đã nhận được scheduleId: " + scheduleId, null)
        );
    }
}
