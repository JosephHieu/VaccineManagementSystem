package vn.tiemchung.taikhoan.service;

import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.security.VaiTro;
import vn.tiemchung.taikhoan.dto.request.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.repository.TaiKhoanRepository;

/** Tạo Admin từ cấu hình khi hệ thống chưa có Admin nào. */
@Component
@RequiredArgsConstructor
@Slf4j
public class TaoAdminDauTien implements ApplicationRunner {

    private static final Map<String, String> TEN_BIEN =
            Map.of("tenDangNhap", "ADMIN_TEN_DANG_NHAP", "email", "ADMIN_EMAIL");

    private final TaiKhoanService service;
    private final TaiKhoanRepository taiKhoan;
    private final AppProperties properties;
    private final Validator validator;

    @Override
    public void run(ApplicationArguments args) {
        if (taiKhoan.daCoAdmin()) {
            return;
        }
        var admin = properties.adminDauTien();
        if (!StringUtils.hasText(admin.tenDangNhap()) || !StringUtils.hasText(admin.email())
                || !StringUtils.hasText(admin.matKhau())) {
            log.warn("Chưa có quản trị viên. Đặt ADMIN_TEN_DANG_NHAP, ADMIN_EMAIL, ADMIN_MAT_KHAU rồi khởi động lại");
            return;
        }
        kiemTra(admin.tenDangNhap().strip(), admin.email().strip());
        if (service.taoAdminDauTien(admin.tenDangNhap(), admin.email(), admin.matKhau())) {
            log.info("Đã tạo quản trị viên đầu tiên; phải đổi mật khẩu khi đăng nhập");
        }
    }

    /** Cùng quy tắc với API tạo tài khoản. Báo tên biến, không ghi giá trị ra log. */
    private void kiemTra(String tenDangNhap, String email) {
        var loi = validator.validate(new TaoTaiKhoanRequest(tenDangNhap, "Quản trị viên", email, null, null, null, null,
                null, Set.of(VaiTro.ADMIN)));
        if (!loi.isEmpty()) {
            throw new IllegalStateException("Cấu hình quản trị viên đầu tiên chưa đúng: " + loi.stream()
                    .map(l -> TEN_BIEN.get(l.getPropertyPath().toString()) + ": " + l.getMessage())
                    .sorted().collect(Collectors.joining("; ")));
        }
    }
}
