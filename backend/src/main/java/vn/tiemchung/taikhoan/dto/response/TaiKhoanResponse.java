package vn.tiemchung.taikhoan.dto.response;

import java.util.Set;
import java.util.UUID;
import vn.tiemchung.common.security.VaiTro;

public record TaiKhoanResponse(
        UUID maTaiKhoan, String tenDangNhap, String hoTen, String email, boolean trangThai, Set<VaiTro> vaiTro) {
}
