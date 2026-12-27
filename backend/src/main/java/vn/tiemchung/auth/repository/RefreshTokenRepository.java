package vn.tiemchung.auth.repository;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Chỉ nhận token đã băm. Dùng đồng hồ của database cho cả lúc tạo lẫn lúc kiểm tra hạn. */
@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

    public record ChuPhien(UUID maTaiKhoan, int phienBanPhien) {
    }

    private final JdbcClient jdbc;

    public void them(String tokenBam, UUID maTaiKhoan, int phienBanPhien, Duration han) {
        jdbc.sql("""
                INSERT INTO refresh_token (token, ma_tai_khoan, phien_ban_phien, ngay_het_han)
                VALUES (?, ?, ?, now() + ? * interval '1 second')""")
                .params(tokenBam, maTaiKhoan, phienBanPhien, han.toSeconds()).update();
    }

    /** Rỗng nếu token không có hoặc đã hết hạn. */
    public Optional<ChuPhien> giaHan(String tokenBam, Duration han) {
        return jdbc.sql("""
                UPDATE refresh_token SET ngay_het_han = now() + ? * interval '1 second'
                WHERE token = ? AND ngay_het_han > now()
                RETURNING ma_tai_khoan, phien_ban_phien""")
                .params(han.toSeconds(), tokenBam).query(ChuPhien.class).optional();
    }

    public void xoa(String tokenBam) {
        jdbc.sql("DELETE FROM refresh_token WHERE token = ?").param(tokenBam).update();
    }

    public void xoaCua(UUID maTaiKhoan) {
        jdbc.sql("DELETE FROM refresh_token WHERE ma_tai_khoan = ?").param(maTaiKhoan).update();
    }

    public void xoaHetHan(UUID maTaiKhoan) {
        jdbc.sql("DELETE FROM refresh_token WHERE ma_tai_khoan = ? AND ngay_het_han <= now()")
                .param(maTaiKhoan).update();
    }
}
