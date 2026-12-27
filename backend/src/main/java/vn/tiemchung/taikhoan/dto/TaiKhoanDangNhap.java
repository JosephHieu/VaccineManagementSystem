package vn.tiemchung.taikhoan.dto;

import java.util.Set;
import java.util.UUID;
import vn.tiemchung.common.security.VaiTro;

/** Tài khoản đang hoạt động, dành cho tính năng auth. */
public record TaiKhoanDangNhap(
        UUID maTaiKhoan, String tenDangNhap, String hoTen, String email, Set<VaiTro> vaiTro,
        boolean phaiDoiMatKhau, int phienBanPhien) {
}
