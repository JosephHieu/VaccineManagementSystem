package vn.tiemchung.taikhoan.dto.response;

import java.util.UUID;

/** Vừa đủ để chọn đúng người; tên đăng nhập để phân biệt hai người trùng tên. */
public record NhanVienResponse(UUID maNhanVien, String tenNhanVien, String tenDangNhap) {
}
