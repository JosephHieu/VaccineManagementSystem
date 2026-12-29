package vn.tiemchung.taikhoan.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.tiemchung.common.dto.QuyTacChung;

/** TK-04: không có ô quyền, vì tài khoản tạo ra luôn là khách hàng. */
public record TaoKhachHangRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) @Pattern(regexp = QuyTac.MAU_TEN, message = QuyTac.LOI_TEN)
        String tenDangNhap,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String hoTen,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Email(message = QuyTacChung.LOI_EMAIL)
        @Size(max = 254, message = QuyTacChung.QUA_DAI) String email,
        @Pattern(regexp = QuyTac.MAU_CMND, message = QuyTac.LOI_CMND) String cmnd,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String noiO) {
}
