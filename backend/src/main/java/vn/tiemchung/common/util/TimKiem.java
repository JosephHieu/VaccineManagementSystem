package vn.tiemchung.common.util;

import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;

/** Phần chung của mọi API danh sách có tìm kiếm. */
public final class TimKiem {

    private TimKiem() {
    }

    /** Mẫu LIKE viết thường, dùng kèm {@code escape '!'}; ký tự đại diện người dùng gõ được coi là chữ thường. */
    public static String mauChua(String tuKhoa) {
        return "%" + tuKhoa.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    /**
     * Chỉ cho sắp xếp theo các cột được phép.
     *
     * @param khoaChinh thêm vào cuối để thứ tự luôn cố định, không lặp hay sót dòng giữa các trang
     */
    public static Pageable trang(Pageable trang, Set<String> cotDuocPhep, String khoaChinh) {
        if (!trang.getSort().stream().allMatch(o -> cotDuocPhep.contains(o.getProperty()))) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "sort");
        }
        return PageRequest.of(trang.getPageNumber(), trang.getPageSize(), trang.getSort().and(Sort.by(khoaChinh)));
    }

    /** Khi thứ tự đã cố định trong truy vấn: bỏ qua cách sắp xếp người gọi gửi lên. */
    public static Pageable trangKhongSapXep(Pageable trang) {
        return PageRequest.of(trang.getPageNumber(), trang.getPageSize());
    }
}
