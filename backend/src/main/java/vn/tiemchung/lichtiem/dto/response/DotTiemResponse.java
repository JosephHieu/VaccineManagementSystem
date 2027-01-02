package vn.tiemchung.lichtiem.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import vn.tiemchung.lichtiem.dto.TinhTrangDot;

/** KH-02, cho khách hàng: không có ghi chú, nhân viên và số liều trong kho, vì đó là thông tin nội bộ. */
public record DotTiemResponse(
        UUID maLichTiem, UUID maVacXin, String tenVacXin, String phongNguaBenh, BigDecimal donGia, LocalDate ngayTiem,
        @JsonFormat(pattern = "HH:mm") LocalTime gioBatDau, @JsonFormat(pattern = "HH:mm") LocalTime gioKetThuc,
        String diaDiem, int tuoiToiThieuThang, Integer tuoiToiDaThang, long soChoConLai, TinhTrangDot tinhTrang,
        int phienBan) {
}
