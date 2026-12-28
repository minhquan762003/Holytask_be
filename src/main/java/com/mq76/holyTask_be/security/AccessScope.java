package com.mq76.holyTask_be.security;

import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import java.util.Set;

/**
 * Quyền và phạm vi dữ liệu của người dùng hiện tại.
 *
 * @param parishIds các giáo xứ được truy cập; {@code null} = mọi giáo xứ (cấp hệ thống)
 * @param parishId giáo xứ được giao (vai trò cấp giáo xứ)
 * @param priestId id hồ sơ linh mục (PriestProfile) của chính người dùng, nếu có
 */
public record AccessScope(
    Integer userId,
    String username,
    Role role,
    ScopeLevel level,
    Set<Permission> permissions,
    Set<Integer> parishIds,
    Integer dioceseId,
    Integer deaneryId,
    Integer parishId,
    Integer priestId
) {
    public static AccessScope none(Integer userId) {
        return new AccessScope(userId, null, null, ScopeLevel.NONE, Set.of(), Set.of(), null, null, null, null);
    }

    public boolean has(Permission permission) {
        return permissions.contains(permission);
    }

    public boolean isSystem() {
        return level == ScopeLevel.SYSTEM;
    }

    /** Giáo xứ có nằm trong phạm vi không (giáo xứ null chỉ hợp lệ với cấp hệ thống). */
    public boolean covers(Integer targetParishId) {
        if (parishIds == null) {
            return true;
        }
        return targetParishId != null && parishIds.contains(targetParishId);
    }

    public boolean can(Permission permission, Integer targetParishId) {
        return has(permission) && covers(targetParishId);
    }
}
