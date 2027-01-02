package vn.tiemchung.lichtiem.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * @param phienBan phiên bản của đợt tiêm khách đang xem, để không đăng ký vào thông tin khác với lúc xác nhận
 * @param xacNhanTrungVacXin true: khách đã thấy cảnh báo có lịch khác cùng vắc xin và vẫn đăng ký (Q42)
 */
public record DangKyTiemRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maLichTiem,
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maBenhNhan,
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan,
        Boolean xacNhanTrungVacXin) {
}
