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

    // Sổ bộ bí tích
    public static final String SACRAMENT_REQUIRED_FIELDS = "Vui lòng chọn giáo dân và loại bí tích";
    public static final String SACRAMENT_DUPLICATED = "Giáo dân này đã có hồ sơ cho bí tích này (chỉ lãnh nhận một lần)";
    public static final String SACRAMENT_DATE_INVALID = "Ngày lãnh nhận không hợp lệ (trong tương lai hoặc trước ngày sinh)";
    public static final String SACRAMENT_NOT_FOUND = "Không tìm thấy hồ sơ bí tích";

    // Thánh lễ & ý lễ
    public static final String MASS_REQUIRED_FIELDS = "Vui lòng nhập tiêu đề, thời gian và giáo xứ của Thánh lễ";
    public static final String MASS_DUPLICATED = "Giáo xứ đã có Thánh lễ vào đúng thời điểm này";
    public static final String MASS_NOT_FOUND = "Không tìm thấy Thánh lễ";
    public static final String INTENTION_REQUIRED_FIELDS = "Vui lòng nhập người xin lễ và ý lễ";
    public static final String INTENTION_NOT_FOUND = "Không tìm thấy ý lễ";

    // Công việc
    public static final String TASK_REQUIRED_FIELDS = "Vui lòng nhập tiêu đề công việc";
    public static final String TASK_NOT_FOUND = "Không tìm thấy công việc";

    // Giá trị mặc định
    public static final String IMG_URL_DEFAULT = "https://i.ibb.co/FL5DXK4f/avatar-trang-4.jpg";

    // Phân quyền & bổ nhiệm
    public static final String ACCESS_DENIED = "Bạn không có quyền thực hiện thao tác này";
    public static final String ACCESS_SELF_CHANGE = "Không thể tự thay đổi vai trò hoặc phạm vi của chính mình";
    public static final String ACCESS_TARGET_SUPERIOR = "Không thể thay đổi người dùng có thứ bậc ngang hoặc cao hơn bạn";
    public static final String ACCESS_ROLE_TOO_HIGH = "Bạn không được trao vai trò này";
    public static final String ACCESS_OUT_OF_SCOPE = "Phạm vi được chọn nằm ngoài phạm vi quản lý của bạn";
    public static final String ACCESS_SCOPE_REQUIRED = "Vui lòng chọn phạm vi (giáo phận / giáo hạt / giáo xứ) phù hợp với vai trò";
    public static final String ACCESS_PARISH_HAS_PASTOR = "Giáo xứ này đã có linh mục chánh xứ";
    public static final String DIOCESE_NOT_FOUND = "Không tìm thấy giáo phận";
    public static final String DEANERY_NOT_FOUND = "Không tìm thấy giáo hạt";
    public static final String NAME_REQUIRED = "Vui lòng nhập tên";
    public static final String DIOCESE_IN_USE = "Giáo phận còn giáo hạt hoặc người dùng, không thể xoá";
    public static final String DEANERY_IN_USE = "Giáo hạt còn giáo xứ hoặc người dùng, không thể xoá";
}
