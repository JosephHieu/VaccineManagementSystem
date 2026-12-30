package vn.tiemchung.kho.dto.response;

import java.time.Instant;
import java.util.UUID;
import vn.tiemchung.kho.dto.LyDoXuat;

public record PhieuXuatResponse(
        UUID maPhieuXuat, String soPhieu, UUID maLo, String soLo, String maHienThi, String tenVacXin, int soLuong,
        LyDoXuat lyDo, String noiNhan, String ghiChu, String nguoiXuat, Instant ngayXuat) {
}
