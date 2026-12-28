package vn.tiemchung.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DatLaiMatKhauRequest(
        @NotBlank(message = "Không được để trống") @Size(max = 200, message = "Nội dung quá dài") String token,
        @NotBlank(message = "Không được để trống") String matKhauMoi) {
}
