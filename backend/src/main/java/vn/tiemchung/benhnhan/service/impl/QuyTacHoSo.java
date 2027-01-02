package vn.tiemchung.benhnhan.service.impl;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.tiemchung.benhnhan.dto.ThongTinBenhNhan;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.Chuoi;

/** Quy tắc của dữ liệu hồ sơ (Q26, Q28), giống nhau dù nhân viên hay khách hàng nhập. */
@Component
@RequiredArgsConstructor
class QuyTacHoSo {

    /** Q26 */
    private static final int THANG_DU_18_TUOI = 18 * 12;
    /** Chỉ để chặn gõ nhầm năm, không phải giới hạn y tế. */
    private static final int TUOI_LON_NHAT = 150;

    private final Clock clock;

    /** @return thông tin đã chuẩn hóa, sẵn sàng để lưu */
    ThongTinBenhNhan kiemTra(ThongTinBenhNhan tho) {
        ThongTinBenhNhan r = chuanHoa(tho);
        // @NotBlank không coi dấu cách không ngắt dòng là trống
        if (r.tenBenhNhan().isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "tenBenhNhan");
        }
        if (r.diaChi().isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "diaChi");
        }
        LocalDate homNay = LocalDate.now(clock);
        if (r.ngaySinh().isAfter(homNay) || r.ngaySinh().isBefore(homNay.minusYears(TUOI_LON_NHAT))) {
            throw new AppException(ErrorCode.NGAY_SINH_CHUA_DUNG, "ngaySinh");
        }
        if (r.nguoiGiamHo() == null && tuoiThang(r.ngaySinh()) < THANG_DU_18_TUOI) {
            throw new AppException(ErrorCode.THIEU_NGUOI_GIAM_HO, "nguoiGiamHo");
        }
        return r;
    }

    int tuoiThang(LocalDate ngaySinh) {
        return (int) Period.between(ngaySinh, LocalDate.now(clock)).toTotalMonths();
    }

    private static ThongTinBenhNhan chuanHoa(ThongTinBenhNhan r) {
        return new ThongTinBenhNhan(chuanHoa(r.tenBenhNhan()), r.ngaySinh(), r.gioiTinh(),
                r.nguoiGiamHo() == null ? null : Chuoi.boTrong(chuanHoa(r.nguoiGiamHo())), chuanHoa(r.diaChi()),
                SoDienThoai.chuanHoa(r.sdt()));
    }

    /**
     * Dùng khi lưu, khi tìm và khi dò trùng, để chữ dán từ Word hay trang web vẫn khớp với chữ gõ tay: gộp mọi loại
     * dấu cách (kể cả không ngắt dòng), và ghép dấu rời vào chữ cái.
     */
    static String chuanHoa(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFC).replaceAll("[\\s\\p{Z}]+", " ").strip();
    }
}
