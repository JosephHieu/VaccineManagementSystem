package vn.tiemchung.vacxin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import vn.tiemchung.common.dto.QuyTacChung;

/** Dùng cho cả thêm và đổi tên. */
public record LuuLoaiVacXinRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI)
        String tenLoaiVacXin) {
}
