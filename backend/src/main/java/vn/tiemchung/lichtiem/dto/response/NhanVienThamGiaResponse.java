package vn.tiemchung.lichtiem.dto.response;

import java.util.UUID;

/** @param dangHoatDong false: đã bị khóa hoặc mất quyền sau khi được phân công */
public record NhanVienThamGiaResponse(UUID maNhanVien, String tenNhanVien, boolean dangHoatDong) {
}
