package vn.tiemchung.benhnhan.dto.response;

import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.benhnhan.dto.GioiTinh;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;

/**
 * @param tuoiThang số tháng tròn tính đến hôm nay
 * @param taiKhoan người được xem hồ sơ, hoặc null khi chưa gắn
 * @param phienBan gửi lại khi sửa
 */
public record BenhNhanChiTietResponse(
        UUID maBenhNhan, String maHienThi, String tenBenhNhan, LocalDate ngaySinh, int tuoiThang, GioiTinh gioiTinh,
        String nguoiGiamHo, String diaChi, String sdt, TaiKhoanKhachResponse taiKhoan, int phienBan) {
}
