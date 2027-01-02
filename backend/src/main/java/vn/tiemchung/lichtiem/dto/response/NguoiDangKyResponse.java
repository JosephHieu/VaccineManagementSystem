package vn.tiemchung.lichtiem.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;

/**
 * LT-02
 *
 * @param maHienThi mã của bệnh nhân
 * @param tuoiThang tuổi vào ngày tiêm
 */
public record NguoiDangKyResponse(
        UUID maChiTietDkTiem, UUID maBenhNhan, String maHienThi, String tenBenhNhan, LocalDate ngaySinh,
        int tuoiThang, String nguoiGiamHo, String sdt, TrangThaiDangKy trangThai, Instant ngayTao) {
}
