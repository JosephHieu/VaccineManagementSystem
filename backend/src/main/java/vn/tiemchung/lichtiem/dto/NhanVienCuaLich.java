package vn.tiemchung.lichtiem.dto;

import java.util.UUID;

/** Kết quả truy vấn, chỉ dùng trong service. */
public record NhanVienCuaLich(UUID maLichTiem, UUID maNhanVien, String tenNhanVien, boolean dangHoatDong) {
}
