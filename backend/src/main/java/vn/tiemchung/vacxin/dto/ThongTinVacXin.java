package vn.tiemchung.vacxin.dto;

import java.math.BigDecimal;
import java.util.UUID;

/** Phần chung của request thêm và sửa, đã được kiểm tra. Chỉ dùng trong service. */
public record ThongTinVacXin(
        String tenVacXin, UUID maLoaiVacXin, String phongNguaBenh, String hamLuong, Integer tuoiToiThieuThang,
        Integer tuoiToiDaThang, String doTuoiTiemChung, String dieuKienBaoQuan, BigDecimal donGia) {
}
