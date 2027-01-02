package vn.tiemchung.lichtiem.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalTime;
import java.util.UUID;

/** Một nhân viên và đợt tiêm khác trùng giờ với đợt đang xét (Q38). */
public record TrungGioResponse(
        UUID maNhanVien, String tenNhanVien, UUID maLichTiem, String tenVacXin,
        @JsonFormat(pattern = "HH:mm") LocalTime gioBatDau, @JsonFormat(pattern = "HH:mm") LocalTime gioKetThuc,
        String diaDiem) {
}
