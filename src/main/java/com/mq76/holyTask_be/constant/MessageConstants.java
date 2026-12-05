package com.mq76.holyTask_be.constant;

public final class MessageConstants {

    private MessageConstants() {}

    // Trạng thái response
    public static final String OK = "ok";
    public static final String FAILED = "failed";

    // Thông điệp chung
    public static final String THANH_CONG = "Thành công";
    public static final String THAT_BAI = "Thất bại";
    public static final String TOKEN_FAILED = "SIGN_IN_FAILED";
    public static final String TIME_ERROR = "TIME_ERROR";

    // Thông điệp nghiệp vụ
    public static final String NUMBER_EXISTED = "Số điện thoại của giáo dân này đã được sử dụng";
    public static final String PARISHIONER_NOT_FOUND = "Không tìm thấy giáo dân để cập nhật";
    public static final String OLD_PASSWORD_FAILED = "Mật khẩu cũ không chính xác";
    public static final String NOT_FOUND_PARISH = "Không tìm thấy giáo xứ";
    public static final String NOT_FOUND_USER = "Không tìm thấy người dùng";
    public static final String NOT_FOUND_VISIT = "Không tìm thấy lịch viếng";
    public static final String SUB_PARISH_USED = "Giáo họ đang được sử dụng, không thể xóa";
    public static final String PARISH_USED = "Giáo xứ đang sử dụng, không thể xóa";

    // Giá trị mặc định
    public static final String IMG_URL_DEFAULT = "https://i.ibb.co/FL5DXK4f/avatar-trang-4.jpg";
}
