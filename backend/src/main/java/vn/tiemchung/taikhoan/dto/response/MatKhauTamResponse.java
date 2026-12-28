package vn.tiemchung.taikhoan.dto.response;

import java.util.UUID;

/** Mật khẩu tạm chỉ xuất hiện ở đây một lần, không xem lại được. */
public record MatKhauTamResponse(UUID maTaiKhoan, String tenDangNhap, String matKhauTam) {
}
