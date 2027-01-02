package vn.tiemchung.lichtiem.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;

/**
 * KH-02: một lịch hẹn của khách.
 *
 * @param trungTamHuy true: trung tâm hủy cả đợt, không phải khách tự hủy
 * @param lyDoHuy chỉ có khi trung tâm hủy (Q47)
 * @param huyDuoc còn hạn để khách tự hủy (Q41)
 */
public record LichHenResponse(
        UUID maChiTietDkTiem, UUID maLichTiem, UUID maVacXin, String tenVacXin, String tenBenhNhan, LocalDate ngayTiem,
        @JsonFormat(pattern = "HH:mm") LocalTime gioBatDau, @JsonFormat(pattern = "HH:mm") LocalTime gioKetThuc,
        String diaDiem, TrangThaiDangKy trangThai, boolean trungTamHuy, String lyDoHuy, boolean huyDuoc) {
}
