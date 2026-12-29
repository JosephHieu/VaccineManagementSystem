package vn.tiemchung.taikhoan.dto.response;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import vn.tiemchung.common.security.VaiTro;

/** @param phienBan gửi lại khi sửa */
public record TaiKhoanChiTietResponse(
        UUID maTaiKhoan, String tenDangNhap, String hoTen, String email, String cmnd, String noiO, String moTa,
        Integer namSinh, String sdt, boolean trangThai, Set<VaiTro> vaiTro, Instant ngayTao, int phienBan) {
}
