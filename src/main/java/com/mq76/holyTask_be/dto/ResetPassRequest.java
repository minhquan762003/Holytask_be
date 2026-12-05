package com.mq76.holyTask_be.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPassRequest {

    private String newPassword;
    private String oldPassword;
}
