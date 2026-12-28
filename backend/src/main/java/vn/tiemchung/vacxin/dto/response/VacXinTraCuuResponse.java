package vn.tiemchung.vacxin.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/** Cho người tra cứu (KH-01): không có thông tin nội bộ như điều kiện bảo quản. */
public record VacXinTraCuuResponse(
        UUID maVacXin, String maHienThi, String tenVacXin, LoaiVacXinResponse loaiVacXin, String phongNguaBenh,
        String hamLuong, int tuoiToiThieuThang, Integer tuoiToiDaThang, String doTuoiTiemChung, BigDecimal donGia) {
}
