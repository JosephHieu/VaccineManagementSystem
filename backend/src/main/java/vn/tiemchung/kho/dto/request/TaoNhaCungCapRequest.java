package vn.tiemchung.kho.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.tiemchung.common.dto.QuyTacChung;

public record TaoNhaCungCapRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String tenNhaCungCap,
        @Pattern(regexp = QuyTacChung.MAU_SDT, message = QuyTacChung.LOI_SDT) String sdt,
        @Email(message = QuyTacChung.LOI_EMAIL) @Size(max = 254, message = QuyTacChung.QUA_DAI) String email,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String diaChi) {
}
