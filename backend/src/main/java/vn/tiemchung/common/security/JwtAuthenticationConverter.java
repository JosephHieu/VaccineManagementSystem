package vn.tiemchung.common.security;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;
import vn.tiemchung.common.security.service.JwtService;

/**
 * Token chỉ cho biết mã tài khoản và phiên bản. Mỗi request đối chiếu với database, nên khóa tài khoản,
 * đổi quyền hay đổi mật khẩu có hiệu lực ngay chứ không chờ token hết hạn.
 */
@Component
@RequiredArgsConstructor
class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    /** Có khi người dùng không còn phải đổi mật khẩu tạm. */
    static final String DUOC_SU_DUNG = "DUOC_SU_DUNG";

    private final CurrentUserLoader loader;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Number phienBan = jwt.getClaim(JwtService.PHIEN_BAN);
        CurrentUser user = loader.load(UUID.fromString(jwt.getSubject()), phienBan.intValue())
                .orElseThrow(() -> new InvalidBearerTokenException("Phiên không còn hiệu lực"));
        List<GrantedAuthority> quyen = new ArrayList<>();
        if (!user.phaiDoiMatKhau()) {
            quyen.add(new SimpleGrantedAuthority(DUOC_SU_DUNG));
            user.vaiTro().forEach(v -> quyen.add(new SimpleGrantedAuthority("ROLE_" + v)));
        }
        return UsernamePasswordAuthenticationToken.authenticated(user, null, quyen);
    }
}
