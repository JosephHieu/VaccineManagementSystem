package vn.tiemchung.lichtiem.dto.request;

import jakarta.validation.constraints.NotNull;
import vn.tiemchung.common.dto.QuyTacChung;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;

/** @param trangThai khách chỉ đổi được sang DA_HUY */
public record DoiTrangThaiDangKyRequest(@NotNull(message = QuyTacChung.BAT_BUOC) TrangThaiDangKy trangThai) {
}
