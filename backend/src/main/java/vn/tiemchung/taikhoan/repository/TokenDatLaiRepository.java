package vn.tiemchung.taikhoan.repository;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Chỉ nhận token đã băm. Dùng đồng hồ của database cho cả lúc tạo lẫn lúc kiểm tra hạn. */
@Repository
@RequiredArgsConstructor
public class TokenDatLaiRepository {

    private final JdbcClient jdbc;

    public void them(UUID maTaiKhoan, String tokenBam, Duration han) {
        jdbc.sql("""
                INSERT INTO password_reset_tokens (token, ma_tai_khoan, expiry_date)
                VALUES (?, ?, now() + ? * interval '1 second')""")
                .params(tokenBam, maTaiKhoan, han.toSeconds()).update();
    }

    public void xoaCua(UUID maTaiKhoan) {
        jdbc.sql("DELETE FROM password_reset_tokens WHERE ma_tai_khoan = ?").param(maTaiKhoan).update();
    }

    public Optional<UUID> timTaiKhoan(String tokenBam) {
        return jdbc.sql("SELECT ma_tai_khoan FROM password_reset_tokens WHERE token = ?")
                .param(tokenBam).query(UUID.class).optional();
    }

    /** @return false nếu token đã dùng, hết hạn hoặc đã bị thay thế */
    public boolean suDung(String tokenBam) {
        return jdbc.sql("""
                UPDATE password_reset_tokens SET ngay_su_dung = now()
                WHERE token = ? AND ngay_su_dung IS NULL AND expiry_date > now()""")
                .param(tokenBam).update() == 1;
    }
}
