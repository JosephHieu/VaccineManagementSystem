package vn.tiemchung.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DangNhapRequest(
        @NotBlank(message = "Không được để trống") @Size(max = 200, message = "Nội dung quá dài") String tenDangNhap,
        @NotBlank(message = "Không được để trống") @Size(max = 200, message = "Nội dung quá dài") String matKhau) {
}
