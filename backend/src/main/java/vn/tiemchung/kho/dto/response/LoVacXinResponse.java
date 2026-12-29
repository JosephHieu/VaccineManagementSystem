package vn.tiemchung.kho.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import vn.tiemchung.kho.dto.TinhTrangLo;

/**
 * Có giá nhập nên chỉ dùng cho API của kho.
 *
 * @param soNgayCon số ngày từ hôm nay đến hạn dùng; âm là đã quá hạn
 * @param phienBan gửi lại khi sửa thông tin
 */
public record LoVacXinResponse(
        UUID maLo, UUID maVacXin, String maHienThi, String tenVacXin, UUID maNhaCungCap, String tenNhaCungCap,
        String soLo, int soLuongNhap, int soLuong, LocalDate hanSuDung, LocalDate ngayNhan, String giayPhep,
        String nuocSanXuat, BigDecimal giaNhap, TinhTrangLo tinhTrang, long soNgayCon, int phienBan) {
}
