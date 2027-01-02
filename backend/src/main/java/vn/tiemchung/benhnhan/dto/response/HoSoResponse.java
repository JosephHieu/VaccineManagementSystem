package vn.tiemchung.benhnhan.dto.response;

import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.benhnhan.dto.GioiTinh;

/**
 * Hồ sơ trả cho khách hàng.
 *
 * @param tuoiThang số tháng tròn tính đến hôm nay
 * @param phienBan gửi lại khi sửa
 */
public record HoSoResponse(
        UUID maBenhNhan, String maHienThi, String tenBenhNhan, LocalDate ngaySinh, int tuoiThang, GioiTinh gioiTinh,
        String nguoiGiamHo, String diaChi, String sdt, int phienBan) {
}
