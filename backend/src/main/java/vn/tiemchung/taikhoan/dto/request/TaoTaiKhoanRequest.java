package vn.tiemchung.taikhoan.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;
import vn.tiemchung.common.security.VaiTro;

public record TaoTaiKhoanRequest(
        @NotNull(message = QuyTac.BAT_BUOC) @Pattern(regexp = QuyTac.MAU_TEN, message = QuyTac.LOI_TEN)
        String tenDangNhap,
        @NotBlank(message = QuyTac.BAT_BUOC) @Size(max = 255, message = QuyTac.QUA_DAI) String hoTen,
        @NotBlank(message = QuyTac.BAT_BUOC) @Email(message = QuyTac.LOI_EMAIL)
        @Size(max = 254, message = QuyTac.QUA_DAI) String email,
        @Pattern(regexp = QuyTac.MAU_CMND, message = QuyTac.LOI_CMND) String cmnd,
        @Size(max = 255, message = QuyTac.QUA_DAI) String noiO,
        @Size(max = 2000, message = QuyTac.QUA_DAI) String moTa,
        @NamSinh Integer namSinh,
        @Pattern(regexp = QuyTac.MAU_SDT, message = QuyTac.LOI_SDT) String sdt,
        @NotEmpty(message = QuyTac.LOI_VAI_TRO) Set<@NotNull VaiTro> vaiTro) {
}
