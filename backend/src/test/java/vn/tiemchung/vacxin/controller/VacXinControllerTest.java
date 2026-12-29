package vn.tiemchung.vacxin.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

class VacXinControllerTest extends KiemThuVacXin {

    @ParameterizedTest
    @EnumSource(VaiTro.class)
    void KH01_moiVaiTroTraCuuDuoc(VaiTro vaiTro) {
        assertThat(dangNhapMoi(vaiTro).get(TRA_CUU).ma()).isEqualTo(200);
    }

    @Test
    void KH01_chuaDangNhapBiTuChoi() {
        assertThat(new TrinhDuyet(cong).get(TRA_CUU).ma()).isEqualTo(401);
    }

    @Test
    void KH01_timTheoMaTenVaBenhKhongCanDau() {
        var taiChinh = dangNhapMoi(VaiTro.TAI_CHINH);
        String duoi = tenMoi();
        String ten = "Vắc xin Đỏ " + duoi;
        var yeuCau = vacXin(ten, taoLoai(taiChinh));
        yeuCau.put("phongNguaBenh", "Sởi " + duoi);
        String ma = taiChinh.get(tao(taiChinh, yeuCau)).data().get("maHienThi").asString();

        var khach = dangNhapMoi(VaiTro.KHACH_HANG);
        assertThat(ten(tim(khach, ma.toLowerCase()))).contains(ten);
        for (String tu : new String[] {"đỏ " + duoi, "do " + duoi, "ĐỎ " + duoi, "sởi " + duoi, "SOI " + duoi,
                " " + duoi + " "}) {
            assertThat(ten(tim(khach, tu))).as(tu).containsExactly(ten);
        }
        assertThat(ten(tim(khach, "xanh " + duoi))).isEmpty();
        assertThat(ten(tim(khach, "%"))).isEmpty();
        assertThat(ten(tim(khach, "_"))).isEmpty();
    }

    @Test
    void KH01_locTheoLoai() {
        var taiChinh = dangNhapMoi(VaiTro.TAI_CHINH);
        String loai = taoLoai(taiChinh);
        String ten = tenMoi();
        tao(taiChinh, vacXin(ten, loai));
        tao(taiChinh, vacXin(tenMoi(), taoLoai(taiChinh)));
        assertThat(ten(dangNhapMoi(VaiTro.KHACH_HANG).get(TRA_CUU + "?maLoai=" + loai))).containsExactly(ten);
    }

    @Test
    void KH01_khongThayVacXinNgungDungVaThongTinNoiBo() {
        var taiChinh = dangNhapMoi(VaiTro.TAI_CHINH);
        String ten = tenMoi();
        var yeuCau = vacXin(ten, taoLoai(taiChinh));
        yeuCau.put("dieuKienBaoQuan", "bảo quản thử");
        String goc = tao(taiChinh, yeuCau);
        var khach = dangNhapMoi(VaiTro.KHACH_HANG);
        var v = tim(khach, ten).data().get("items").get(0);
        assertThat(v.has("dieuKienBaoQuan")).isFalse();
        assertThat(v.has("trangThai")).isFalse();

        taiChinh.put(goc + "/trang-thai", Map.of("trangThai", false));
        assertThat(ten(tim(khach, ten))).isEmpty();
        assertThat(ten(khach.get(TRA_CUU + "?trangThai=false&tuKhoa=" + ten))).isEmpty();
    }

    @Test
    void KH01_thayGiaMoiNgaySauKhiDoi() {
        var taiChinh = dangNhapMoi(VaiTro.TAI_CHINH);
        String ten = tenMoi();
        var yeuCau = vacXin(ten, taoLoai(taiChinh));
        String goc = tao(taiChinh, yeuCau);
        yeuCau.put("donGia", 2500);
        sua(taiChinh, goc, yeuCau);
        assertThat(tim(dangNhapMoi(VaiTro.KHACH_HANG), ten).data().get("items").get(0).get("donGia").asInt())
                .isEqualTo(2500);
    }

    @Test
    void KH01_phanTrangVaSapXepTheoGia() {
        var taiChinh = dangNhapMoi(VaiTro.TAI_CHINH);
        String loai = taoLoai(taiChinh);
        for (int gia : new int[] {300, 100, 200}) {
            var yeuCau = vacXin("gia" + gia + tenMoi(), loai);
            yeuCau.put("donGia", gia);
            tao(taiChinh, yeuCau);
        }
        var kq = dangNhapMoi(VaiTro.KHACH_HANG).get(TRA_CUU + "?sort=donGia,desc&size=2&page=1&maLoai=" + loai);
        assertThat(ten(kq)).singleElement().asString().startsWith("gia100");
        assertThat(kq.data().get("totalItems").asInt()).isEqualTo(3);
    }

    private static TrinhDuyet.PhanHoi tim(TrinhDuyet t, String tuKhoa) {
        return t.get(TRA_CUU + "?tuKhoa=" + URLEncoder.encode(tuKhoa, StandardCharsets.UTF_8));
    }
}
