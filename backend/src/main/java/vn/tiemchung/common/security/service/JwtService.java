package vn.tiemchung.common.security.service;

import java.util.UUID;

public interface JwtService {

    /** Tên claim chứa phiên bản phiên của tài khoản. */
    String PHIEN_BAN = "phienBanPhien";

    String issue(UUID maTaiKhoan, int phienBanPhien);
}
