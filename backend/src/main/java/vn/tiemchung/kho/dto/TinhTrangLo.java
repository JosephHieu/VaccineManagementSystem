package vn.tiemchung.kho.dto;

import java.time.LocalDate;

/** Tính từ số lượng và hạn dùng mỗi lần đọc, không lưu, vì tự đổi theo ngày. */
public enum TinhTrangLo {
    CON_HAN,
    SAP_HET_HAN,
    HET_HAN,
    /** Còn 0 liều, kể cả khi đã quá hạn: không còn gì để hủy. */
    HET_HANG;

    /** Q8 */
    public static final int NGUONG_SAP_HET_HAN = 90;

    /** @param hanSuDung vẫn dùng được trong ngày này */
    public static TinhTrangLo cua(int soLuong, LocalDate hanSuDung, LocalDate homNay) {
        if (soLuong == 0) {
            return HET_HANG;
        }
        if (hanSuDung.isBefore(homNay)) {
            return HET_HAN;
        }
        return hanSuDung.isAfter(homNay.plusDays(NGUONG_SAP_HET_HAN)) ? CON_HAN : SAP_HET_HAN;
    }
}
