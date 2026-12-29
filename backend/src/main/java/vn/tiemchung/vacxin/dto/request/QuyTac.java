package vn.tiemchung.vacxin.dto.request;

/** Giới hạn và thông báo kiểm tra dùng chung cho các request vắc xin. */
final class QuyTac {

    /** 150 năm: chỉ để chặn gõ nhầm, không phải giới hạn y tế. */
    static final int TUOI_LON_NHAT = 1800;
    static final String LOI_TUOI = "Nhập số tháng từ 0 đến 1800";
    static final String LOI_GIA = "Nhập số đồng nguyên, từ 0 trở lên";

    private QuyTac() {
    }
}
