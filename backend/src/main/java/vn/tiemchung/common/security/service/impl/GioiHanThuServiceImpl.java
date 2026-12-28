package vn.tiemchung.common.security.service.impl;

import java.time.Duration;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.security.OpaqueToken;
import vn.tiemchung.common.security.service.GioiHanThuService;

/** Bị từ chối không làm rollback, nếu không số đã đếm sẽ mất. */
@Service
@Transactional(noRollbackFor = AppException.class)
@RequiredArgsConstructor
class GioiHanThuServiceImpl implements GioiHanThuService {

    private static final int SO_LAN_DANG_NHAP = 5;
    private static final Duration CHAN_DANG_NHAP = Duration.ofMinutes(15);
    private static final int SO_LAN_DAT_LAI = 3;
    private static final Duration KY_DAT_LAI = Duration.ofHours(1);

    private final JdbcClient jdbc;

    @Override
    public void demDangNhap(String tenDangNhap) {
        if (dem(khoaDangNhap(tenDangNhap), SO_LAN_DANG_NHAP, CHAN_DANG_NHAP, true) > SO_LAN_DANG_NHAP) {
            throw new AppException(ErrorCode.DANG_NHAP_SAI_QUA_NHIEU);
        }
    }

    @Override
    public void xoaDangNhap(String tenDangNhap) {
        jdbc.sql("DELETE FROM gioi_han_thu WHERE khoa = ?").param(khoaDangNhap(tenDangNhap)).update();
    }

    @Override
    public void demYeuCauDatLai(String email) {
        if (dem(khoa("DAT_LAI", email), SO_LAN_DAT_LAI, KY_DAT_LAI, false) > SO_LAN_DAT_LAI) {
            throw new AppException(ErrorCode.YEU_CAU_DAT_LAI_QUA_NHIEU);
        }
    }

    @Scheduled(fixedDelayString = "PT1H")
    public void xoaHetHan() {
        jdbc.sql("DELETE FROM gioi_han_thu WHERE het_han <= now()").update();
    }

    /** @param giaHan lần chạm giới hạn thì tính lại thời hạn từ lúc đó */
    private int dem(String khoa, int toiDa, Duration han, boolean giaHan) {
        return jdbc.sql("""
                INSERT INTO gioi_han_thu AS g (khoa, so_lan, het_han)
                VALUES (:khoa, 1, now() + :giay * interval '1 second')
                ON CONFLICT (khoa) DO UPDATE SET
                    so_lan = CASE WHEN g.het_han <= now() THEN 1 ELSE least(g.so_lan, :toiDa) + 1 END,
                    het_han = CASE WHEN g.het_han <= now() OR (:giaHan AND g.so_lan + 1 = :toiDa)
                        THEN excluded.het_han ELSE g.het_han END
                RETURNING so_lan""")
                .param("khoa", khoa).param("giay", han.toSeconds()).param("toiDa", toiDa).param("giaHan", giaHan)
                .query(Integer.class).single();
    }

    private static String khoaDangNhap(String tenDangNhap) {
        return khoa("DANG_NHAP", tenDangNhap);
    }

    /** Chuẩn hóa giống lúc tra tài khoản, để đổi chữ hoa hay thêm khoảng trắng không lách được. */
    private static String khoa(String loai, String giaTri) {
        return OpaqueToken.hash(loai + ":" + giaTri.strip().toLowerCase(Locale.ROOT));
    }
}
