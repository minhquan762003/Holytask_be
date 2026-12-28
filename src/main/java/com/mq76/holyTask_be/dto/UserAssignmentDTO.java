package com.mq76.holyTask_be.dto;

import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một người dùng cùng vai trò và phạm vi hiện tại (màn hình Phân quyền & bổ nhiệm). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAssignmentDTO {

    private Integer userId;
    private String username;
    private String email;
    private String fullName;
    private String profilePictureUrl;
    private Role role;
    private String roleLabel;
    private ScopeLevel level;
    private Boolean isActive;
    private Integer dioceseId;
    private String dioceseName;
    private Integer deaneryId;
    private String deaneryName;
    private Integer parishId;
    private String parishName;
    /** Người đang đăng nhập có được sửa người này không. */
    private boolean editable;
}
