package vn.tiemchung.kho.dto.response;

import java.time.Instant;
import java.util.UUID;

public record DieuChinhTonResponse(
        UUID maDieuChinh, int soLuongCu, int soLuongMoi, String lyDo, String nguoiDieuChinh, Instant ngayTao) {
}
