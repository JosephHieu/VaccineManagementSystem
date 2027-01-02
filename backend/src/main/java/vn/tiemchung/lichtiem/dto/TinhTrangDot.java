package vn.tiemchung.lichtiem.dto;

/** Đợt tiêm theo cách nhìn của khách hàng. */
public enum TinhTrangDot {
    CON_CHO,
    HET_CHO,
    /** Hết hạn đăng ký, hoặc vắc xin đã ngừng sử dụng. */
    NGUNG_NHAN,
    DA_HUY
}
