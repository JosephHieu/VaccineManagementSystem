package vn.tiemchung.benhnhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.benhnhan.dto.GioiTinh;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * @param nguoiGiamHo bắt buộc khi dưới 18 tuổi (Q26)
 * @param maTaiKhoan tài khoản khách được xem hồ sơ; để trống là chưa gắn
 * @param xacNhanKhongTrung true khi người dùng đã xem các hồ sơ cùng họ tên và ngày sinh, và đây là người khác (Q27)
 */
public record TaoBenhNhanRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String tenBenhNhan,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate ngaySinh,
        @NotNull(message = QuyTacChung.BAT_BUOC) GioiTinh gioiTinh,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String nguoiGiamHo,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String diaChi,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Pattern(regexp = QuyTac.MAU_SDT, message = QuyTacChung.LOI_SDT)
        String sdt,
        UUID maTaiKhoan,
        Boolean xacNhanKhongTrung) {
}
