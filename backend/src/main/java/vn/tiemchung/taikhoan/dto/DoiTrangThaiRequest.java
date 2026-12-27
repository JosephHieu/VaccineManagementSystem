package vn.tiemchung.taikhoan.dto;

import jakarta.validation.constraints.NotNull;

/** @param trangThai true: hoạt động, false: khóa */
public record DoiTrangThaiRequest(@NotNull(message = QuyTac.BAT_BUOC) Boolean trangThai) {
}
