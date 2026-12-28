package vn.tiemchung.auth.dto;

import vn.tiemchung.auth.dto.response.PhienResponse;

/** Kết quả nội bộ: refresh token chỉ được đặt vào cookie, không nằm trong nội dung trả về. */
public record PhienMoi(String refreshToken, PhienResponse phien) {
}
