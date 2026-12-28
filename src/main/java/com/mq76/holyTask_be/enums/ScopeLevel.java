package com.mq76.holyTask_be.enums;

/** Phạm vi dữ liệu một vai trò được truy cập. */
public enum ScopeLevel {
    /** Toàn hệ thống. */
    SYSTEM,
    /** Các giáo xứ thuộc một giáo phận. */
    DIOCESE,
    /** Các giáo xứ thuộc một giáo hạt. */
    DEANERY,
    /** Một giáo xứ. */
    PARISH,
    /** Không có quyền truy cập dữ liệu quản lý. */
    NONE,
}
