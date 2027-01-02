package vn.tiemchung.lichtiem.dto;

import java.time.LocalDateTime;
import vn.tiemchung.lichtiem.entity.LichTiemChung;

public enum TinhTrangLich {

    SAP_TOI, DANG_DIEN_RA, DA_KET_THUC, DA_HUY;

    /** @param bayGio theo giờ Việt Nam */
    public static TinhTrangLich cua(LichTiemChung l, LocalDateTime bayGio) {
        if (l.getTrangThai() == TrangThaiLich.DA_HUY) {
            return DA_HUY;
        }
        if (bayGio.isBefore(l.getNgayTiem().atTime(l.getGioBatDau()))) {
            return SAP_TOI;
        }
        return bayGio.isBefore(l.getNgayTiem().atTime(l.getGioKetThuc())) ? DANG_DIEN_RA : DA_KET_THUC;
    }
}
