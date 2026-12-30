package vn.tiemchung.kho.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;
import vn.tiemchung.kho.dto.LyDoXuat;

/**
 * KHO-03
 *
 * @param maYeuCau do form sinh ra một lần; gửi lại cùng mã thì bị từ chối, để mất mạng không thành xuất hai lần
 * @param maNhaCungCap bắt buộc khi trả nhà cung cấp: nơi người dùng đang thấy là sẽ nhận. Khác nhà cung cấp hiện tại
 *         của lô thì bị từ chối, vì phiếu ghi nhầm không sửa được
 * @param noiNhan bắt buộc khi chuyển đi; bị bỏ qua khi trả nhà cung cấp
 * @param ghiChu bắt buộc khi hủy
 */
public record XuatKhoRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maYeuCau,
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maLo,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Min(value = 1, message = QuyTac.LOI_SO_LUONG_NHAP)
        @Max(value = QuyTac.SO_LIEU_LON_NHAT, message = QuyTac.LOI_SO_LUONG_NHAP) Integer soLuong,
        @NotNull(message = QuyTacChung.BAT_BUOC) LyDoXuat lyDo,
        UUID maNhaCungCap,
        @Size(max = 255, message = QuyTacChung.QUA_DAI) String noiNhan,
        @Size(max = 500, message = QuyTacChung.QUA_DAI) String ghiChu) {
}
