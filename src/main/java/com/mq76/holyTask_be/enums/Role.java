package com.mq76.holyTask_be.enums;

/**
 * Vai trò người dùng theo phẩm trật / chức vụ trong Giáo hội Công giáo.
 * Lưu dạng chuỗi (EnumType.STRING) nên có thể thêm giá trị mới mà không ảnh hưởng dữ liệu cũ.
 * Cấp phạm vi, thứ bậc và quyền của từng vai trò xem {@link com.mq76.holyTask_be.security.RolePolicy}.
 */
public enum Role {
    /** Quản trị hệ thống (kỹ thuật). */
    ADMIN,
    /** Linh mục chánh xứ. */
    PRIEST,
    /** Linh mục phó xứ. */
    ASSISTANT,
    /** Giáo dân (chưa có quyền quản lý). */
    PARISHIONER,
    /** Giám mục giáo phận. */
    BISHOP,
    /** Cha Tổng đại diện. */
    VICAR_GENERAL,
    /** Linh mục quản hạt (hạt trưởng). */
    DEAN,
    /** Thư ký giáo xứ / Ban hành giáo. */
    SECRETARY,
}
