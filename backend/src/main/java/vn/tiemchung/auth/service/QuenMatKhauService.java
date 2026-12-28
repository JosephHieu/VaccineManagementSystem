package vn.tiemchung.auth.service;

/** TK-02 */
public interface QuenMatKhauService {

    /** Tạo liên kết đặt lại và gửi email ở luồng riêng. Không làm gì nếu email không thuộc tài khoản đang hoạt động. */
    void guiLienKet(String email);
}
