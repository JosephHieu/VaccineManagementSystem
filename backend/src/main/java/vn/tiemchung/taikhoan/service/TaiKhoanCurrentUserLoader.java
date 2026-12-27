package vn.tiemchung.taikhoan.service;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.tiemchung.common.security.CurrentUser;
import vn.tiemchung.common.security.CurrentUserLoader;

@Component
@RequiredArgsConstructor
class TaiKhoanCurrentUserLoader implements CurrentUserLoader {

    private final MatKhauService service;

    @Override
    public Optional<CurrentUser> load(UUID maTaiKhoan, int phienBanPhien) {
        return service.tim(maTaiKhoan, phienBanPhien)
                .map(t -> new CurrentUser(t.maTaiKhoan(), t.vaiTro(), t.phaiDoiMatKhau()));
    }
}
