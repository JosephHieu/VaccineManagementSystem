package vn.tiemchung.common.security;

import java.util.Set;
import java.util.UUID;
import org.springframework.security.core.AuthenticatedPrincipal;

/** Người đang đăng nhập; đọc lại từ database ở mỗi request. */
public record CurrentUser(UUID maTaiKhoan, Set<VaiTro> vaiTro, boolean phaiDoiMatKhau)
        implements AuthenticatedPrincipal {

    @Override
    public String getName() {
        return maTaiKhoan.toString();
    }
}
