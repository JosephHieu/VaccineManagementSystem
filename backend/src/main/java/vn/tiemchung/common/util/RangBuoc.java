package vn.tiemchung.common.util;

import org.springframework.dao.DataIntegrityViolationException;

/** Nhận ra ràng buộc nào của database đã từ chối, để đổi thành lỗi người dùng hiểu được. */
public final class RangBuoc {

    private RangBuoc() {
    }

    public static boolean biViPham(DataIntegrityViolationException e, String tenRangBuoc) {
        return String.valueOf(e.getMostSpecificCause().getMessage()).contains(tenRangBuoc);
    }
}
