package com.mq76.holyTask_be.dto;

import lombok.Data;

@Data
public class SendEmailRequest {

    private String email;
    private Integer idVisit;
}
