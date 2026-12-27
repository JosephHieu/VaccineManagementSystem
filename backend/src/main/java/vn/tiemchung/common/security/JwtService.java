package vn.tiemchung.common.security;

import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import vn.tiemchung.common.config.AppProperties;

@Service
@RequiredArgsConstructor
public class JwtService {

    static final String PHIEN_BAN = "phienBanPhien";

    private final JwtEncoder encoder;
    private final AppProperties properties;

    public String issue(UUID maTaiKhoan, int phienBanPhien) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(maTaiKhoan.toString())
                .issuedAt(now)
                .expiresAt(now.plus(properties.jwt().hanDung()))
                .claim(PHIEN_BAN, phienBanPhien)
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
