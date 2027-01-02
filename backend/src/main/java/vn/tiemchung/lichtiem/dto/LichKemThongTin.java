package vn.tiemchung.lichtiem.dto;

import vn.tiemchung.lichtiem.entity.LichTiemChung;

/**
 * Kết quả truy vấn, chỉ dùng trong service.
 *
 * @param maHienThi mã của vắc xin
 * @param soDangKy số đăng ký đang giữ chỗ
 * @param soLieuConHan tổng liều của các lô còn hạn đến ngày tiêm (Q37)
 */
public record LichKemThongTin(
        LichTiemChung lich, String maHienThi, String tenVacXin, boolean vacXinDangDung, long soDangKy,
        long soLieuConHan) {
}
