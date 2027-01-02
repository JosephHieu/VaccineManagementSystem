package vn.tiemchung.lichtiem.dto.response;

import java.util.List;

/**
 * Chỉ để tham khảo, không chặn lưu (Q37, Q38).
 *
 * @param soLieuConHan tổng liều của các lô còn hạn đến ngày tiêm; null khi chưa đủ thông tin
 * @param soChoDotKhac tổng số lượng tối đa của các đợt chưa kết thúc khác cùng vắc xin; null khi chưa chọn vắc xin
 */
public record CanhBaoResponse(Long soLieuConHan, Long soChoDotKhac, List<TrungGioResponse> trungGio) {
}
