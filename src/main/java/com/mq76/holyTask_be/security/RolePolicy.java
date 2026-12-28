package com.mq76.holyTask_be.security;

import static com.mq76.holyTask_be.enums.Permission.*;

import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Chính sách phân quyền theo phẩm trật (logic thuần, không truy cập DB).
 *
 * <ul>
 *   <li>Giám mục / Tổng đại diện: giám sát toàn giáo phận (chỉ xem dữ liệu mục vụ), bổ nhiệm cấp dưới.</li>
 *   <li>Quản hạt: xem dữ liệu các giáo xứ trong giáo hạt.</li>
 *   <li>Chánh xứ: toàn quyền trong giáo xứ của mình.</li>
 *   <li>Phó xứ: như chánh xứ nhưng không được xoá hồ sơ, không sửa cơ cấu giáo xứ.</li>
 *   <li>Thư ký: xem, nhập giáo dân / sổ bí tích / ý lễ; không xoá, không sửa Thánh lễ.</li>
 * </ul>
 */
public final class RolePolicy {

    private RolePolicy() {}

    private static final Set<Permission> VIEW_ALL = EnumSet.of(
        PARISH_VIEW,
        PARISHIONER_VIEW,
        SACRAMENT_VIEW,
        MASS_VIEW,
        STATISTICS_VIEW
    );

    private static final Map<Role, Set<Permission>> PERMISSIONS = new EnumMap<>(Role.class);
    private static final Map<Role, ScopeLevel> LEVELS = new EnumMap<>(Role.class);
    private static final Map<Role, Integer> RANKS = new EnumMap<>(Role.class);
    private static final Map<Role, String> LABELS = new EnumMap<>(Role.class);

    static {
        define(Role.ADMIN, ScopeLevel.SYSTEM, 100, "Quản trị hệ thống", EnumSet.allOf(Permission.class));
        define(Role.BISHOP, ScopeLevel.DIOCESE, 90, "Giám mục giáo phận", with(STRUCTURE_MANAGE, ASSIGNMENT_MANAGE, PASTORAL_WORK));
        define(Role.VICAR_GENERAL, ScopeLevel.DIOCESE, 80, "Cha Tổng đại diện", with(ASSIGNMENT_MANAGE, PASTORAL_WORK));
        define(Role.DEAN, ScopeLevel.DEANERY, 60, "Linh mục quản hạt", with(PASTORAL_WORK));
        define(
            Role.PRIEST,
            ScopeLevel.PARISH,
            50,
            "Linh mục chánh xứ",
            with(
                PARISH_EDIT,
                PARISHIONER_EDIT,
                PARISHIONER_DELETE,
                SACRAMENT_EDIT,
                SACRAMENT_DELETE,
                MASS_EDIT,
                INTENTION_EDIT,
                PASTORAL_WORK
            )
        );
        define(
            Role.ASSISTANT,
            ScopeLevel.PARISH,
            40,
            "Linh mục phó xứ",
            with(PARISHIONER_EDIT, SACRAMENT_EDIT, MASS_EDIT, INTENTION_EDIT, PASTORAL_WORK)
        );
        define(Role.SECRETARY, ScopeLevel.PARISH, 30, "Thư ký giáo xứ", with(PARISHIONER_EDIT, SACRAMENT_EDIT, INTENTION_EDIT));
        define(Role.PARISHIONER, ScopeLevel.NONE, 10, "Giáo dân", EnumSet.noneOf(Permission.class));
    }

    private static Set<Permission> with(Permission... extra) {
        EnumSet<Permission> set = EnumSet.copyOf(VIEW_ALL);
        Collections.addAll(set, extra);
        return set;
    }

    private static void define(Role role, ScopeLevel level, int rank, String label, Set<Permission> permissions) {
        LEVELS.put(role, level);
        RANKS.put(role, rank);
        LABELS.put(role, label);
        PERMISSIONS.put(role, Collections.unmodifiableSet(permissions));
    }

    public static Set<Permission> permissions(Role role) {
        return role == null ? Set.of() : PERMISSIONS.getOrDefault(role, Set.of());
    }

    public static boolean has(Role role, Permission permission) {
        return permissions(role).contains(permission);
    }

    public static ScopeLevel level(Role role) {
        return role == null ? ScopeLevel.NONE : LEVELS.getOrDefault(role, ScopeLevel.NONE);
    }

    public static int rank(Role role) {
        return role == null ? 0 : RANKS.getOrDefault(role, 0);
    }

    public static String label(Role role) {
        return role == null ? "" : LABELS.getOrDefault(role, role.name());
    }

    /**
     * Người bổ nhiệm chỉ được trao vai trò thấp hơn mình (Quản trị được trao mọi vai trò)
     * và phải có quyền bổ nhiệm.
     */
    public static boolean canAssignRole(Role assigner, Role target) {
        if (!has(assigner, ASSIGNMENT_MANAGE) || target == null) {
            return false;
        }
        return assigner == Role.ADMIN || rank(target) < rank(assigner);
    }

    /** Chỉ được thay đổi người dùng có thứ bậc thấp hơn mình (Quản trị sửa được mọi người). */
    public static boolean canManageUser(Role assigner, Role currentRoleOfTarget) {
        if (!has(assigner, ASSIGNMENT_MANAGE)) {
            return false;
        }
        return assigner == Role.ADMIN || rank(currentRoleOfTarget) < rank(assigner);
    }
}
