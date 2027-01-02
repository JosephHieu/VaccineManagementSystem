package vn.tiemchung.lichtiem.dto.request;

/** Giới hạn và thông báo kiểm tra dùng chung cho các request của đợt tiêm. */
final class QuyTac {

    /** Chỉ để chặn gõ nhầm, không phải giới hạn nghiệp vụ. */
    static final int SO_NGUOI_LON_NHAT = 99_999;
    static final String LOI_SO_NGUOI = "Nhập số người từ 1 đến 99.999";
    static final int SO_NHAN_VIEN_LON_NHAT = 100;
    static final String LOI_NHAN_VIEN = "Chọn ít nhất một nhân viên y tế";
    static final String NHIEU_NHAN_VIEN = "Chọn nhiều nhất 100 người";
    static final String GIO_PHUT = "HH:mm";

    private QuyTac() {
    }
}
