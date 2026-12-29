package vn.tiemchung.kho.dto.response;

import java.util.List;
import java.util.UUID;
import vn.tiemchung.vacxin.dto.response.LoaiVacXinResponse;

/**
 * KHO-01: một vắc xin và mọi lô của nó.
 *
 * @param trangThai false là vắc xin đã ngừng sử dụng nhưng còn liều trong kho
 * @param tongConHan tổng liều của các lô còn hạn, gồm cả lô sắp hết hạn (Q9)
 * @param cacLo hết hạn sớm nhất đứng trước, lô hết hàng ở cuối
 */
public record TonKhoResponse(
        UUID maVacXin, String maHienThi, String tenVacXin, LoaiVacXinResponse loaiVacXin, String phongNguaBenh,
        String hamLuong, int tuoiToiThieuThang, Integer tuoiToiDaThang, String doTuoiTiemChung, boolean trangThai,
        long tongConHan, List<LoVacXinResponse> cacLo) {
}
