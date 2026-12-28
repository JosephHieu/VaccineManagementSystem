package vn.tiemchung.common.security.service.impl;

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
import vn.tiemchung.common.security.service.JwtService;

@Service
@RequiredArgsConstructor
class JwtServiceImpl implements JwtService {

    private final JwtEncoder encoder;
    private final AppProperties properties;

    @Override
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
