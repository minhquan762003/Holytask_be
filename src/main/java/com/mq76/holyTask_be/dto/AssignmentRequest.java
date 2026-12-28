package com.mq76.holyTask_be.dto;

import com.mq76.holyTask_be.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Bổ nhiệm: vai trò mới và phạm vi tương ứng (chỉ dùng trường hợp với cấp của vai trò). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentRequest {

    private Role role;
    private Integer dioceseId;
    private Integer deaneryId;
    private Integer parishId;
    private Boolean isActive;
}
