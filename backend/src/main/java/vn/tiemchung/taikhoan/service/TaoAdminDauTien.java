package vn.tiemchung.taikhoan.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.taikhoan.repository.TaiKhoanRepository;

/** Tạo Admin từ cấu hình khi hệ thống chưa có Admin nào. */
@Component
@RequiredArgsConstructor
@Slf4j
public class TaoAdminDauTien implements ApplicationRunner {

    private final TaiKhoanService service;
    private final TaiKhoanRepository taiKhoan;
    private final AppProperties properties;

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
        if (service.taoAdminDauTien(admin.tenDangNhap(), admin.email(), admin.matKhau())) {
            log.info("Đã tạo quản trị viên đầu tiên; phải đổi mật khẩu khi đăng nhập");
        }
    }
}
