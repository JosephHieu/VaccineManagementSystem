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
 * Thay toàn bộ thông tin, gồm cả giá.
 *
 * @param doTuoiTiemChung chữ để hiển thị; để trống thì giao diện ghi từ hai số tháng
 * @param tuoiToiDaThang để trống là không giới hạn
 * @param donGia số đồng nguyên, 0 là miễn phí
 * @param phienBan số nhận được lúc mở form
 */
public record SuaVacXinRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String tenVacXin,
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maLoaiVacXin,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String phongNguaBenh,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String hamLuong,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = QuyTacChung.LOI_TUOI)
        @Max(value = QuyTacChung.TUOI_LON_NHAT, message = QuyTacChung.LOI_TUOI) Integer tuoiToiThieuThang,
        @PositiveOrZero(message = QuyTacChung.LOI_TUOI) @Max(value = QuyTacChung.TUOI_LON_NHAT, message = QuyTacChung.LOI_TUOI) Integer tuoiToiDaThang,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String doTuoiTiemChung,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String dieuKienBaoQuan,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = QuyTacChung.LOI_GIA)
        @Digits(integer = 13, fraction = 0, message = QuyTacChung.LOI_GIA) BigDecimal donGia,
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan) {
}
