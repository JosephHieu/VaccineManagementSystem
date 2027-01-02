package vn.tiemchung.benhnhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import vn.tiemchung.benhnhan.dto.GioiTinh;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * Khách tự thêm hồ sơ. Không có tài khoản: hồ sơ luôn thuộc người đang đăng nhập.
 *
 * @param nguoiGiamHo bắt buộc khi dưới 18 tuổi (Q26)
 * @param xacNhanKhongTrung true khi khách đã biết tài khoản có hồ sơ cùng họ tên và ngày sinh, và đây là người khác (Q30)
 */
public record ThemHoSoRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String tenBenhNhan,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate ngaySinh,
        @NotNull(message = QuyTacChung.BAT_BUOC) GioiTinh gioiTinh,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String nguoiGiamHo,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String diaChi,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Pattern(regexp = QuyTac.MAU_SDT, message = QuyTacChung.LOI_SDT)
        String sdt,
        Boolean xacNhanKhongTrung) {
}
