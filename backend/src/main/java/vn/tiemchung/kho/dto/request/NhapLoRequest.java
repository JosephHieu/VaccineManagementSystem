package vn.tiemchung.kho.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * KHO-02: mọi trường đều bắt buộc.
 *
 * @param soLuong số liều nhận được
 * @param giaNhap giá một liều, số đồng nguyên; 0 là hàng được cấp
 */
public record NhapLoRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maVacXin,
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maNhaCungCap,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 50, message = QuyTacChung.QUA_DAI) String soLo,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Min(value = 1, message = QuyTac.LOI_SO_LUONG_NHAP)
        @Max(value = QuyTac.SO_LIEU_LON_NHAT, message = QuyTac.LOI_SO_LUONG_NHAP) Integer soLuong,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate hanSuDung,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate ngayNhan,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 100, message = QuyTacChung.QUA_DAI) String giayPhep,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 100, message = QuyTacChung.QUA_DAI) String nuocSanXuat,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = QuyTacChung.LOI_GIA)
        @Digits(integer = 13, fraction = 0, message = QuyTacChung.LOI_GIA) BigDecimal giaNhap) {
}
