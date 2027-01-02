package vn.tiemchung.lichtiem.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * LT-01. Giờ dạng "08:30", theo giờ Việt Nam.
 *
 * @param soLuongNguoiTiem số lượng tối đa
 * @param tuoiToiDaThang tính cả tháng này; để trống là không giới hạn
 */
public record TaoLichTiemRequest(
        @NotNull(message = QuyTacChung.BAT_BUOC) UUID maVacXin,
        @NotNull(message = QuyTacChung.BAT_BUOC) LocalDate ngayTiem,
        @NotNull(message = QuyTacChung.BAT_BUOC) @JsonFormat(pattern = QuyTac.GIO_PHUT) LocalTime gioBatDau,
        @NotNull(message = QuyTacChung.BAT_BUOC) @JsonFormat(pattern = QuyTac.GIO_PHUT) LocalTime gioKetThuc,
        @NotNull(message = QuyTacChung.BAT_BUOC) @Min(value = 1, message = QuyTac.LOI_SO_NGUOI)
        @Max(value = QuyTac.SO_NGUOI_LON_NHAT, message = QuyTac.LOI_SO_NGUOI) Integer soLuongNguoiTiem,
        @NotNull(message = QuyTacChung.BAT_BUOC) @PositiveOrZero(message = QuyTacChung.LOI_TUOI)
        @Max(value = QuyTacChung.TUOI_LON_NHAT, message = QuyTacChung.LOI_TUOI) Integer tuoiToiThieuThang,
        @PositiveOrZero(message = QuyTacChung.LOI_TUOI)
        @Max(value = QuyTacChung.TUOI_LON_NHAT, message = QuyTacChung.LOI_TUOI) Integer tuoiToiDaThang,
        @NotBlank(message = QuyTacChung.BAT_BUOC) @Size(max = 255, message = QuyTacChung.QUA_DAI) String diaDiem,
        @NotEmpty(message = QuyTac.LOI_NHAN_VIEN)
        @Size(max = QuyTac.SO_NHAN_VIEN_LON_NHAT, message = QuyTac.NHIEU_NHAN_VIEN) Set<@NotNull UUID> maNhanVien,
        @Size(max = 500, message = QuyTacChung.QUA_DAI) String ghiChu) {
}
