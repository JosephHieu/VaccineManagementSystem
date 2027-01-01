package vn.tiemchung.benhnhan.service.impl;

/** Lưu và tìm theo một dạng duy nhất, để "+84 912..." và "0912..." là cùng một số. */
final class SoDienThoai {

    private SoDienThoai() {
    }

    /**
     * Mã nước viết +84 hoặc 0084 thì đổi cả khi mới gõ một phần. Viết 84 trơn thì chỉ đổi khi đủ độ dài một số Việt Nam,
     * vì có thể đang tìm theo vài số ở giữa. Số 0 thừa ngay sau mã nước thì bỏ.
     */
    static String chuanHoa(String s) {
        return s.replaceAll("[\\s\\p{Z}.-]", "")
                .replaceFirst("^(?:\\+|00)840?", "0")
                .replaceFirst("^840?(?=[1-9][0-9]{8,9}$)", "0");
    }

    /** @return mẫu LIKE, hoặc chuỗi rỗng (không khớp số nào) khi từ khóa không phải số điện thoại */
    static String mauTim(String tuKhoa) {
        String so = chuanHoa(tuKhoa);
        return so.matches("\\+?[0-9]+") ? "%" + so + "%" : "";
    }
}
