package vn.tiemchung.lichtiem.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import vn.tiemchung.lichtiem.dto.TinhTrangLich;

/**
 * LT-01, cho nhân viên.
 *
 * @param maHienThi mã của vắc xin
 * @param soLuongNguoiTiem số lượng tối đa
 * @param soDangKy số đăng ký đang giữ chỗ
 * @param soLieuConHan tổng liều của các lô còn hạn đến ngày tiêm (Q37)
 * @param phienBan gửi lại khi sửa hoặc hủy
 */
public record LichTiemResponse(
        UUID maLichTiem, UUID maVacXin, String maHienThi, String tenVacXin, boolean vacXinDangDung,
        LocalDate ngayTiem, @JsonFormat(pattern = "HH:mm") LocalTime gioBatDau,
        @JsonFormat(pattern = "HH:mm") LocalTime gioKetThuc, int soLuongNguoiTiem, long soDangKy, long soLieuConHan,
        int tuoiToiThieuThang, Integer tuoiToiDaThang, String diaDiem, String ghiChu, TinhTrangLich tinhTrang,
        String lyDoHuy, List<NhanVienThamGiaResponse> cacNhanVien, int phienBan) {
}
