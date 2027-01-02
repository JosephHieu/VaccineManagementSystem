package vn.tiemchung.common.email.service;

import java.util.UUID;

public interface GuiThuService {

    /**
     * Gửi ngay trong luồng đang gọi, nên phải gọi ngoài transaction. Lỗi gửi được ghi log, không ném ra.
     *
     * @param maTaiKhoan người nhận, để ghi log thay cho địa chỉ email
     * @param tieuDe được ghi log khi lỗi, nên không chứa thông tin cá nhân
     * @return true nếu máy chủ email đã nhận thư; không chắc người nhận đã nhận được
     */
    boolean gui(UUID maTaiKhoan, String email, String tieuDe, String noiDung);
}
