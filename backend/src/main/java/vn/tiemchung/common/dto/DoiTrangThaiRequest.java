package vn.tiemchung.common.dto;

import jakarta.validation.constraints.NotNull;

/** @param trangThai true: hoạt động, false: khóa hoặc ngừng sử dụng */
public record DoiTrangThaiRequest(@NotNull(message = QuyTacChung.BAT_BUOC) Boolean trangThai) {
}
