package vn.tiemchung.kho.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import vn.tiemchung.common.config.ThoiGianConfig;

class TinhTrangLoTest {

    private static final LocalDate HOM_NAY = LocalDate.of(2026, 3, 1);

    @ParameterizedTest
    @CsvSource({"5,-1,HET_HAN", "5,0,SAP_HET_HAN", "5,90,SAP_HET_HAN", "5,91,CON_HAN", "0,-1,HET_HANG", "0,91,HET_HANG"})
    void KHO01_tinhTrangTheoSoLieuVaSoNgayCon(int soLuong, int soNgayCon, TinhTrangLo mongDoi) {
        LocalDate han = HOM_NAY.plusDays(soNgayCon);
        assertThat(TinhTrangLo.cua(soLuong, han, HOM_NAY)).isEqualTo(mongDoi);

        // Điều kiện truy vấn phải khớp với cách tính trên từng lô
        for (TinhTrangLo t : TinhTrangLo.values()) {
            KhoangLo k = KhoangLo.cua(t, HOM_NAY);
            boolean nam = soLuong >= k.itNhat() && soLuong <= k.nhieuNhat()
                    && !han.isBefore(k.tuNgay()) && !han.isAfter(k.denNgay());
            assertThat(nam).as(t.name()).isEqualTo(t == mongDoi);
        }
    }

    @Test
    void KHO01_homNayTheoGioVietNam() {
        var muiGio = new ThoiGianConfig().clock().getZone();
        assertThat(LocalDate.now(Clock.fixed(Instant.parse("2026-01-01T18:00:00Z"), muiGio)))
                .isEqualTo(LocalDate.of(2026, 1, 2));
    }
}
