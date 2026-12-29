package vn.tiemchung.common.dto;

/** Thông báo kiểm tra dữ liệu dùng ở mọi request. */
public final class QuyTacChung {

    public static final String BAT_BUOC = "Không được để trống";
    public static final String QUA_DAI = "Nội dung quá dài";
    public static final String LOI_EMAIL = "Email chưa đúng";
    public static final String LOI_SDT = "Số điện thoại chưa đúng";
    /** Cho phép để trống. */
    public static final String MAU_SDT = "|\\+?[0-9 .-]{8,19}";
    public static final String LOI_GIA = "Nhập số đồng nguyên, từ 0 trở lên";

    private QuyTacChung() {
    }
}
