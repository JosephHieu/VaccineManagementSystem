package vn.tiemchung.lichtiem.dto;

/** Email báo cho khách về một đăng ký. */
public enum LoaiThu {
    DANG_KY,
    KHACH_HUY,
    /** Trung tâm hủy cả đợt. */
    HUY_DOT,
    /** Đổi giờ hoặc địa điểm (Q44). */
    DOI_LICH
}
