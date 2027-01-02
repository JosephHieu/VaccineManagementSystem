package vn.tiemchung.lichtiem.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Kết quả truy vấn, chỉ dùng trong service. */
public record LichCungVacXin(UUID maBenhNhan, UUID maLichTiem, LocalDate ngayTiem) {
}
