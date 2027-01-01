package vn.tiemchung.benhnhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import vn.tiemchung.benhnhan.dto.GioiTinh;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * Không có tài khoản: gắn hay gỡ là thao tác riêng, vì làm thay đổi người xem được hồ sơ.
 *
 * @param nguoiGiamHo bắt buộc khi dưới 18 tuổi (Q26)
 * @param phienBan số nhận được lúc mở form
 */
public record SuaBenhNhanRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String tenBenhNhan,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate ngaySinh,
        @NotNull(message = QuyTacChung.BAT_BUOC) GioiTinh gioiTinh,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String nguoiGiamHo,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String diaChi,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Pattern(regexp = QuyTac.MAU_SDT, message = QuyTacChung.LOI_SDT)
        String sdt,
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan) {
}
