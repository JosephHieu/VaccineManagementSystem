package vn.tiemchung.lichtiem.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Những gì form đã điền; thiếu thì chỉ bỏ qua phần cảnh báo cần đến nó.
 *
 * @param truLich đợt đang sửa, để không so với chính nó
 */
public record CanhBaoRequest(
        UUID maVacXin,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayTiem,
        @DateTimeFormat(pattern = QuyTac.GIO_PHUT) LocalTime gioBatDau,
        @DateTimeFormat(pattern = QuyTac.GIO_PHUT) LocalTime gioKetThuc,
        Set<UUID> maNhanVien,
        UUID truLich) {
}
