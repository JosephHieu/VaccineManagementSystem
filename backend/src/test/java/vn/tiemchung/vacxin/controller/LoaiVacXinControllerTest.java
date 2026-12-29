package vn.tiemchung.vacxin.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

class LoaiVacXinControllerTest extends KiemThuVacXin {

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = {"ADMIN", "TAI_CHINH"})
    void TC01_vaiTroKhacChiXemDuocLoai(VaiTro vaiTro) {
        String goc = LOAI + "/" + taoLoai(dangNhapMoi(VaiTro.TAI_CHINH));
        var t = dangNhapMoi(vaiTro);
        var ten = Map.of("tenLoaiVacXin", "Loại " + tenMoi());
        assertThat(t.get(LOAI).ma()).isEqualTo(200);
        assertThat(t.post(LOAI, ten).ma()).isEqualTo(403);
        assertThat(t.put(goc, ten).ma()).isEqualTo(403);
        assertThat(t.delete(goc).ma()).isEqualTo(403);
    }

    @Test
    void TC01_chuaDangNhapKhongXemDuocLoai() {
        assertThat(new TrinhDuyet(cong).get(LOAI).ma()).isEqualTo(401);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"ADMIN", "TAI_CHINH"})
    void TC01_themDoiTenVaXoaLoai(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String ten = "Loại " + tenMoi();
        var tao = t.post(LOAI, Map.of("tenLoaiVacXin", "  " + ten + " "));
        assertThat(tao.ma()).isEqualTo(201);
        assertThat(tao.data().get("tenLoaiVacXin").asString()).isEqualTo(ten);
        String goc = LOAI + "/" + tao.data().get("maLoaiVacXin").asString();

        var doi = t.put(goc, Map.of("tenLoaiVacXin", ten + " mới"));
        assertThat(doi.ma()).isEqualTo(200);
        assertThat(doi.data().get("tenLoaiVacXin").asString()).isEqualTo(ten + " mới");

        assertThat(t.delete(goc).ma()).isEqualTo(204);
        assertThat(t.delete(goc).ma()).isEqualTo(404);
        assertThat(t.put(goc, Map.of("tenLoaiVacXin", ten)).ma()).isEqualTo(404);
    }

    @Test
    void TC01_tenLoaiTrongHoacTrungBiTuChoi() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        for (String sai : new String[] {" ", "a".repeat(256)}) {
            var kq = t.post(LOAI, Map.of("tenLoaiVacXin", sai));
            assertThat(kq.ma()).isEqualTo(400);
            assertThat(kq.oLoi()).containsExactly("tenLoaiVacXin");
        }
        String ten = "Loại " + tenMoi();
        t.post(LOAI, Map.of("tenLoaiVacXin", ten));
        var trung = t.post(LOAI, Map.of("tenLoaiVacXin", ten.toUpperCase()));
        assertThat(trung.ma()).isEqualTo(409);
        assertThat(trung.code()).isEqualTo("TEN_LOAI_VAC_XIN_DA_DUNG");
        assertThat(trung.oLoi()).containsExactly("tenLoaiVacXin");
        assertThat(t.put(LOAI + "/" + taoLoai(t), Map.of("tenLoaiVacXin", ten)).ma()).isEqualTo(409);
    }

    @Test
    void TC01_loaiConVacXinThiKhongXoaDuocKeCaDaNgungDung() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        String loai = taoLoai(t);
        String vacXin = tao(t, vacXin(tenMoi(), loai));
        t.put(vacXin + "/trang-thai", Map.of("trangThai", false));
        var kq = t.delete(LOAI + "/" + loai);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("LOAI_VAC_XIN_DANG_DUNG");
        assertThat(t.get(vacXin).ma()).isEqualTo(200);
    }

    @RepeatedTest(5)
    void TC01_xoaLoaiCungLucThemVacXinThiChiMotViecDuoc() throws Exception {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        var t2 = dangNhapMoi(VaiTro.TAI_CHINH);
        String loai = taoLoai(t);
        var kq = dongThoi(() -> t.delete(LOAI + "/" + loai).ma(),
                () -> t2.post(QUAN_LY, vacXin(tenMoi(), loai)).ma());
        assertThat(kq).isIn(java.util.List.of(204, 400), java.util.List.of(409, 201));
    }

    @RepeatedTest(5)
    void TC01_haiNguoiCungXoaHoacDoiTenMotLoaiThiKhongLoiHeThong() throws Exception {
        var a = dangNhapMoi(VaiTro.TAI_CHINH);
        var b = dangNhapMoi(VaiTro.TAI_CHINH);
        String xoa = LOAI + "/" + taoLoai(a);
        assertThat(dongThoi(() -> a.delete(xoa).ma(), () -> b.delete(xoa).ma())).containsExactlyInAnyOrder(204, 404);
        String doi = LOAI + "/" + taoLoai(a);
        var ten = Map.of("tenLoaiVacXin", "Loại " + tenMoi());
        var kq = dongThoi(() -> a.delete(doi).ma(), () -> b.put(doi, ten).ma());
        assertThat(kq.get(0)).isEqualTo(204);
        assertThat(kq.get(1)).isIn(200, 404);
    }

    @Test
    void TC01_danhSachLoaiPhanTrangVaChiSapXepTheoTen() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        taoLoai(t);
        assertThat(t.get(LOAI + "?size=1").data().get("items").size()).isEqualTo(1);
        assertThat(t.get(LOAI + "?size=1000").data().get("size").asInt()).isEqualTo(100);
        assertThat(t.get(LOAI + "?sort=maLoaiVacXin").oLoi()).containsExactly("sort");
        assertThat(t.delete(LOAI + "/" + UUID.randomUUID()).ma()).isEqualTo(404);
    }
}
