package vn.tiemchung.kho.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Phần chung của request nhập và sửa lô, đã được kiểm tra định dạng. Chỉ dùng trong service. */
public record ThongTinLo(
        UUID maNhaCungCap, String soLo, LocalDate hanSuDung, LocalDate ngayNhan, String giayPhep, String nuocSanXuat,
        BigDecimal giaNhap) {
}
