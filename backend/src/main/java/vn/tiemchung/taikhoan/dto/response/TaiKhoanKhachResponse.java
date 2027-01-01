package vn.tiemchung.taikhoan.dto.response;

import java.util.UUID;

/** Vừa đủ để nhận ra đúng người khi gắn hồ sơ bệnh nhân; không có email hay CMND. */
public record TaiKhoanKhachResponse(UUID maTaiKhoan, String tenDangNhap, String hoTen) {
}
