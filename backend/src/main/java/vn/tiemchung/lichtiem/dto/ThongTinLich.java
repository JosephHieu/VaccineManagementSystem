package vn.tiemchung.lichtiem.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

/** Phần chung của request tạo và sửa, đã được kiểm tra định dạng. Chỉ dùng trong service. */
public record ThongTinLich(
        UUID maVacXin, LocalDate ngayTiem, LocalTime gioBatDau, LocalTime gioKetThuc, int soLuongNguoiTiem,
        int tuoiToiThieuThang, Integer tuoiToiDaThang, String diaDiem, Set<UUID> maNhanVien, String ghiChu) {
}
