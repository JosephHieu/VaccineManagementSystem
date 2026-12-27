package vn.tiemchung.common.security;

import java.util.Optional;
import java.util.UUID;

/** Là interface để common không phụ thuộc vào tính năng tài khoản. */
public interface CurrentUserLoader {

    /** Rỗng khi tài khoản bị khóa, hoặc đã đổi quyền hay mật khẩu sau khi token được cấp. */
    Optional<CurrentUser> load(UUID maTaiKhoan, int phienBanPhien);
}
