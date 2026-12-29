package vn.tiemchung.kho.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * Không có vắc xin và số lượng: vắc xin không đổi được, số lượng chỉ đổi qua điều chỉnh (Q16).
 *
 * @param phienBan số nhận được lúc mở form
 */
public record SuaLoRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maNhaCungCap,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 50, message = QuyTacChung.QUA_DAI) String soLo,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate hanSuDung,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate ngayNhan,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 100, message = QuyTacChung.QUA_DAI) String giayPhep,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 100, message = QuyTacChung.QUA_DAI) String nuocSanXuat,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = QuyTacChung.LOI_GIA)
        @Digits(integer = 13, fraction = 0, message = QuyTacChung.LOI_GIA) BigDecimal giaNhap,
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan) {
}
