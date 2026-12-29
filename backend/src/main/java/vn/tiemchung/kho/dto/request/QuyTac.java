package vn.tiemchung.kho.dto.request;

/** Giới hạn và thông báo kiểm tra dùng chung cho các request của kho. */
final class QuyTac {

    /** Chỉ để chặn gõ nhầm và tràn số, không phải giới hạn nghiệp vụ. */
    static final int SO_LIEU_LON_NHAT = 9_999_999;
    static final String LOI_SO_LUONG_NHAP = "Nhập số liều từ 1 đến 9.999.999";
    static final String LOI_SO_LUONG = "Nhập số liều từ 0 đến 9.999.999";

    private QuyTac() {
    }
}
