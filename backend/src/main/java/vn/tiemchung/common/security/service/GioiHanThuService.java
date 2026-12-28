package vn.tiemchung.common.security.service;

/**
 * Giới hạn số lần thử của TK-01 và TK-02 (Q10). Đếm cả tên và email không tồn tại, để việc bị chặn không
 * tiết lộ tài khoản nào có thật.
 */
public interface GioiHanThuService {

    /**
     * Gọi trước khi so mật khẩu: lần thử được tính ngay, đúng thì {@link #xoaDangNhap} xóa đi. Nhờ vậy nhiều
     * request cùng lúc không vượt được giới hạn. Lần thứ 5 bắt đầu tính lại 15 phút chặn.
     */
    void demDangNhap(String tenDangNhap);

    /** Khi đăng nhập đúng, hoặc khi mật khẩu vừa được đặt lại. */
    void xoaDangNhap(String tenDangNhap);

    void demYeuCauDatLai(String email);
}
