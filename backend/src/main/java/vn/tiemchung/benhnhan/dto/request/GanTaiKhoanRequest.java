package vn.tiemchung.benhnhan.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import vn.tiemchung.common.dto.QuyTacChung;

/**
 * @param maTaiKhoan null là gỡ tài khoản đang gắn
 * @param phienBan số nhận được lúc mở hồ sơ
 */
public record GanTaiKhoanRequest(UUID maTaiKhoan, @NotNull(message = QuyTacChung.BAT_BUOC) Integer phienBan) {
}
