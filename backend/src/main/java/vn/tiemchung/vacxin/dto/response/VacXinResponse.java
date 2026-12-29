package vn.tiemchung.vacxin.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Cho người quản lý danh mục (TC-01).
 *
 * @param phienBan gửi lại khi sửa
 */
public record VacXinResponse(
        UUID maVacXin, String maHienThi, String tenVacXin, LoaiVacXinResponse loaiVacXin, String phongNguaBenh,
        String hamLuong, int tuoiToiThieuThang, Integer tuoiToiDaThang, String doTuoiTiemChung,
        String dieuKienBaoQuan, BigDecimal donGia, boolean trangThai, int phienBan) {
}
