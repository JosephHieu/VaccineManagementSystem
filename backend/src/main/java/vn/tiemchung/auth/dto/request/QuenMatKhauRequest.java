package vn.tiemchung.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuenMatKhauRequest(
        @NotBlank(message = "Không được để trống") @Size(max = 254, message = "Nội dung quá dài") String email) {
}
