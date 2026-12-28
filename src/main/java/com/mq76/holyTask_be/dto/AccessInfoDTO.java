package com.mq76.holyTask_be.dto;

import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Quyền của người đang đăng nhập, frontend dùng để dựng menu và ẩn / hiện nút. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessInfoDTO {

    private Integer userId;
    private Role role;
    private String roleLabel;
    private ScopeLevel level;
    private Set<Permission> permissions;
    /** Vai trò mà người này được phép trao cho người khác. */
    private List<Role> assignableRoles;
    private Integer dioceseId;
    private String dioceseName;
    private Integer deaneryId;
    private String deaneryName;
    private Integer parishId;
    private String parishName;
    private Integer priestId;
    /** Các giáo xứ trong phạm vi (để chọn khi giám sát). */
    private List<ParishRef> parishes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParishRef {

        private Integer id;
        private String name;
        private String deaneryName;
    }
}
