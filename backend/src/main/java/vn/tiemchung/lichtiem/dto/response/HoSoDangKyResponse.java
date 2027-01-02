package vn.tiemchung.lichtiem.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import vn.tiemchung.lichtiem.dto.LyDoKhongChon;

/**
 * Một hồ sơ của khách, xét theo đợt tiêm đang xem.
 *
 * @param maHienThi mã của bệnh nhân
 * @param tuoiThang tuổi vào ngày tiêm
 * @param lyDoKhongChon null là đăng ký được
 * @param ngayCungVacXin ngày của các lịch khác cùng vắc xin, để cảnh báo (Q42)
 */
public record HoSoDangKyResponse(
        UUID maBenhNhan, String maHienThi, String tenBenhNhan, int tuoiThang, LyDoKhongChon lyDoKhongChon,
        List<LocalDate> ngayCungVacXin) {
}
