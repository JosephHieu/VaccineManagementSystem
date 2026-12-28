package vn.tiemchung.common.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import vn.tiemchung.common.exception.AppException;

class TimKiemTest {

    @Test
    void mauVietThuongBoKhoangTrangVaThoatKyTuDaiDien() {
        assertThat(TimKiem.mauChua("  Sởi ")).isEqualTo("%sởi%");
        assertThat(TimKiem.mauChua("5%_!")).isEqualTo("%5!%!_!!%");
        assertThat(TimKiem.mauChua("")).isEqualTo("%%");
    }

    @Test
    void trangThemKhoaChinhVaoCuoiThuTu() {
        var trang = TimKiem.trang(PageRequest.of(2, 5, Sort.by("ten").descending()), Set.of("ten"), "ma");
        assertThat(trang).isEqualTo(PageRequest.of(2, 5, Sort.by("ten").descending().and(Sort.by("ma"))));
    }

    @Test
    void cotNgoaiDanhSachBiTuChoi() {
        assertThatThrownBy(() -> TimKiem.trang(PageRequest.of(0, 5, Sort.by("matKhau")), Set.of("ten"), "ma"))
                .isInstanceOfSatisfying(AppException.class, e -> assertThat(e.getField()).isEqualTo("sort"));
    }
}
