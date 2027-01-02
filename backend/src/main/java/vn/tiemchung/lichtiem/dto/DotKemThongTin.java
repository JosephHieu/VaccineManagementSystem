package vn.tiemchung.lichtiem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import vn.tiemchung.lichtiem.entity.LichTiemChung;

/**
 * Kết quả truy vấn, chỉ dùng trong service.
 *
 * @param soDangKy số đăng ký đang giữ chỗ
 */
public record DotKemThongTin(
        LichTiemChung lich, String tenVacXin, String phongNguaBenh, BigDecimal donGia, boolean vacXinDangDung,
        long soDangKy) {

    public long soChoConLai() {
        return Math.max(0, lich.getSoLuongNguoiTiem() - soDangKy);
    }

    public TinhTrangDot tinhTrang(LocalDate homNay) {
        if (lich.getTrangThai() == TrangThaiLich.DA_HUY) {
            return TinhTrangDot.DA_HUY;
        }
        if (!vacXinDangDung || !lich.conHanDangKy(homNay)) {
            return TinhTrangDot.NGUNG_NHAN;
        }
        return soChoConLai() > 0 ? TinhTrangDot.CON_CHO : TinhTrangDot.HET_CHO;
    }
}
