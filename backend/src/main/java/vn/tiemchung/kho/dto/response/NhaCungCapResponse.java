package vn.tiemchung.kho.dto.response;

import java.util.UUID;

/** @param phienBan gửi lại khi sửa */
public record NhaCungCapResponse(
        UUID maNhaCungCap, String tenNhaCungCap, String sdt, String email, String diaChi, int phienBan) {
}
