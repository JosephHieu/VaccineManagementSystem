package vn.tiemchung.vacxin.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * Dùng cho cả thêm và sửa. Không có mã hiển thị vì hệ thống tự sinh.
 *
 * @param doTuoiTiemChung chữ để hiển thị; để trống thì giao diện ghi từ hai số tháng
 * @param tuoiToiDaThang để trống là không giới hạn
 * @param donGia số đồng nguyên, 0 là miễn phí
 */
public record LuuVacXinRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String tenVacXin,
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maLoaiVacXin,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String phongNguaBenh,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String hamLuong,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = LOI_TUOI)
        @Max(value = TUOI_LON_NHAT, message = LOI_TUOI) Integer tuoiToiThieuThang,
        @PositiveOrZero(message = LOI_TUOI) @Max(value = TUOI_LON_NHAT, message = LOI_TUOI) Integer tuoiToiDaThang,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String doTuoiTiemChung,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String dieuKienBaoQuan,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = LOI_GIA)
        @Digits(integer = 13, fraction = 0, message = LOI_GIA) BigDecimal donGia) {

    /** 150 năm: chỉ để chặn gõ nhầm, không phải giới hạn y tế. */
    private static final int TUOI_LON_NHAT = 1800;
    private static final String LOI_TUOI = "Nhập số tháng từ 0 đến 1800";
    private static final String LOI_GIA = "Nhập số đồng nguyên, từ 0 trở lên";
}
