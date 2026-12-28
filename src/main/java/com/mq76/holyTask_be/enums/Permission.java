package com.mq76.holyTask_be.enums;

/** Quyền thao tác. Gán cho vai trò trong {@link com.mq76.holyTask_be.security.RolePolicy}. */
public enum Permission {
    /** Quản trị kỹ thuật: tạo giáo phận, sửa mọi tài khoản, quản lý tài liệu hệ thống. */
    SYSTEM_ADMIN,
    /** Quản lý cơ cấu: giáo hạt, gán giáo xứ vào giáo hạt. */
    STRUCTURE_MANAGE,
    /** Bổ nhiệm: đổi vai trò, gán phạm vi (giáo phận / giáo hạt / giáo xứ) cho người dùng cấp dưới. */
    ASSIGNMENT_MANAGE,
    /** Xem thông tin giáo xứ, giáo họ, hội đoàn. */
    PARISH_VIEW,
    /** Sửa thông tin giáo xứ, giáo họ. */
    PARISH_EDIT,
    PARISHIONER_VIEW,
    PARISHIONER_EDIT,
    PARISHIONER_DELETE,
    SACRAMENT_VIEW,
    SACRAMENT_EDIT,
    SACRAMENT_DELETE,
    MASS_VIEW,
    MASS_EDIT,
    /** Nhận / sửa ý lễ (thư ký văn phòng giáo xứ cũng được). */
    INTENTION_EDIT,
    /** Lịch thăm viếng, tài liệu, báo cáo, công việc cá nhân của linh mục. */
    PASTORAL_WORK,
    STATISTICS_VIEW,
}
