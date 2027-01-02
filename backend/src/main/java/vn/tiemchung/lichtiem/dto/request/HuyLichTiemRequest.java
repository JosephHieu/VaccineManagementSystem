package vn.tiemchung.lichtiem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * Hủy đợt tiêm (Q36).
 *
 * @param soDangKy số người đăng ký mà người dùng đang thấy; khác số thật thì bị từ chối
 */
public record HuyLichTiemRequest(
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String lyDoHuy,
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan,
        @NotNull(message = QuyTacChung.BAT_BUOC) Long soDangKy) {
}
