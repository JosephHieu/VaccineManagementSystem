package vn.tiemchung.taikhoan.dto;

import java.util.UUID;

/** Người nhận email. Chỉ dùng trong service, không trả ra API. */
public record NguoiNhanThu(UUID maTaiKhoan, String hoTen, String email) {
}
