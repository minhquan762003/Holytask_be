package com.mq76.holyTask_be.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationDTO {

    private String headline;
    private String message;
    private Integer scheduleId;
}
