package vn.tiemchung.taikhoan.dto;

import java.util.UUID;

/** Dành cho tính năng auth để gửi email; không trả ra API. */
public record YeuCauDatLai(UUID maTaiKhoan, String email, String hoTen, String token) {
}
