package vn.tiemchung.common.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("tiem-chung")
public record AppProperties(
        @NotBlank(message = "Chưa đặt DIA_CHI_WEB") String diaChiWeb,
        @NotBlank(message = "Chưa đặt EMAIL_GUI") String emailGui,
        @NotNull Duration hanDatLaiMatKhau, @Valid @NotNull Jwt jwt,
        @Valid @NotNull RefreshToken refreshToken, AdminDauTien adminDauTien) {

    /** HS256 cần khóa ít nhất 256 bit. */
    public record Jwt(
            @NotNull @Size(min = 32, message = "JWT_SECRET phải có ít nhất 32 ký tự") String secret,
            @NotNull Duration hanDung) {
    }

    /** @param hanDung thời gian không hoạt động tối đa; mỗi lần làm mới được tính lại */
    public record RefreshToken(@NotNull Duration hanDung, boolean cookieSecure) {
    }

    public record AdminDauTien(String tenDangNhap, String email, String matKhau) {
    }
}
