package vn.tiemchung.kho.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.tiemchung.common.dto.QuyTacChung;

/** @param soLuongHienTai số người dùng đang thấy; khác số thật thì bị từ chối, để không ghi đè lần xuất hay tiêm vừa xong */
public record DieuChinhTonRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) Integer soLuongHienTai,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Min(value = 0, message = QuyTac.LOI_SO_LUONG)
        @Max(value = QuyTac.SO_LIEU_LON_NHAT, message = QuyTac.LOI_SO_LUONG) Integer soLuongMoi,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String lyDo) {
}
