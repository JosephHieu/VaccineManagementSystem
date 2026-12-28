package vn.tiemchung.auth.dto.response;

import java.util.Set;
import java.util.UUID;
import vn.tiemchung.common.security.VaiTro;

public record NguoiDungResponse(
        UUID maTaiKhoan, String tenDangNhap, String hoTen, String email, Set<VaiTro> vaiTro, boolean phaiDoiMatKhau) {
}
