package vn.tiemchung.benhnhan.dto.response;

import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.benhnhan.dto.GioiTinh;

/**
 * Một dòng trong danh sách.
 *
 * @param tuoiThang số tháng tròn tính đến hôm nay
 * @param daGanTaiKhoan đã có khách xem được hồ sơ này; không nói là ai
 */
public record BenhNhanResponse(
        UUID maBenhNhan, String maHienThi, String tenBenhNhan, LocalDate ngaySinh, int tuoiThang, GioiTinh gioiTinh,
        String nguoiGiamHo, String sdt, boolean daGanTaiKhoan) {
}
