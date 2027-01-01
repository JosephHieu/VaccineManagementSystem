package vn.tiemchung.benhnhan.dto.request;

/** Mẫu kiểm tra dùng chung cho các request bệnh nhân. */
final class QuyTac {

    /** Bắt buộc có 8-15 chữ số; cho phép dấu cách, chấm, gạch ở giữa. */
    static final String MAU_SDT = "\\s*\\+?[0-9]([ .-]?[0-9]){7,14}\\s*";

    private QuyTac() {
    }
}
