package vn.tiemchung.lichtiem.dto;

import java.util.UUID;

/** Một email đang chờ gửi; chỉ có mã, nội dung được đọc lúc gửi. */
public record ThuCanGui(UUID maDangKy, UUID maThu) {
}
