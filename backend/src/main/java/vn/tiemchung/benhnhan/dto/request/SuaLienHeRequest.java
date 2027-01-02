package vn.tiemchung.benhnhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * Phần khách được tự sửa. Họ tên, ngày sinh, giới tính do nhân viên y tế sửa, vì chúng xác định bệnh nhân là ai (Q29).
 *
 * @param nguoiGiamHo bắt buộc khi dưới 18 tuổi (Q26)
 * @param phienBan số nhận được lúc mở form
 */
public record SuaLienHeRequest(
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String nguoiGiamHo,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String diaChi,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Pattern(regexp = QuyTac.MAU_SDT, message = QuyTacChung.LOI_SDT)
        String sdt,
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan) {
}
