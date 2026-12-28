package vn.tiemchung.taikhoan.dto.request;

/** Mẫu và thông báo kiểm tra dùng chung cho các request tài khoản. */
final class QuyTac {

    static final String LOI_TEN = "Tên đăng nhập gồm 3-50 chữ không dấu, số hoặc các dấu . _ -";
    static final String MAU_TEN = "[A-Za-z0-9._-]{3,50}";
    static final String LOI_SDT = "Số điện thoại chưa đúng";
    static final String MAU_SDT = "|\\+?[0-9 .-]{8,19}";
    static final String LOI_CMND = "Số CMND/CCCD gồm 9 hoặc 12 chữ số";
    static final String MAU_CMND = "|[0-9]{9}|[0-9]{12}";
    static final String LOI_NAM_SINH = "Năm sinh chưa đúng";
    static final String LOI_EMAIL = "Email chưa đúng";
    static final String LOI_VAI_TRO = "Chọn ít nhất một quyền";
    static final String BAT_BUOC = "Không được để trống";
    static final String QUA_DAI = "Nội dung quá dài";

    private QuyTac() {
    }
}
