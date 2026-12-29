package vn.tiemchung.vacxin.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

@ExtendWith(OutputCaptureExtension.class)
class QuanLyVacXinControllerTest extends KiemThuVacXin {

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = {"ADMIN", "TAI_CHINH"})
    void TC01_vaiTroKhacKhongQuanLyDuocVacXin(VaiTro vaiTro) {
        var taiChinh = dangNhapMoi(VaiTro.TAI_CHINH);
        var yeuCau = vacXin(tenMoi(), taoLoai(taiChinh));
        String goc = tao(taiChinh, yeuCau);
        var t = dangNhapMoi(vaiTro);
        assertThat(t.get(QUAN_LY).ma()).isEqualTo(403);
        assertThat(t.get(goc).ma()).isEqualTo(403);
        assertThat(t.post(QUAN_LY, yeuCau).ma()).isEqualTo(403);
        yeuCau.put("phienBan", 0);
        assertThat(t.put(goc, yeuCau).ma()).isEqualTo(403);
        assertThat(t.put(goc + "/trang-thai", Map.of("trangThai", false)).ma()).isEqualTo(403);
    }

    @Test
    void TC01_chuaDangNhapBiTuChoi() {
        assertThat(new TrinhDuyet(cong).get(QUAN_LY).ma()).isEqualTo(401);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"ADMIN", "TAI_CHINH"})
    void TC01_themSuaXemVacXin(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String ten = tenMoi();
        var yeuCau = vacXin(" " + ten + " ", taoLoai(t));
        yeuCau.put("hamLuong", " ");
        yeuCau.put("maHienThi", "TU-DAT");
        String goc = tao(t, yeuCau);
        var v = t.get(goc).data();
        String ma = v.get("maHienThi").asString();
        assertThat(ma).matches("VX-\\d{4,}");
        assertThat(v.get("tenVacXin").asString()).isEqualTo(ten);
        assertThat(v.path("hamLuong").asString("")).isEmpty();
        assertThat(v.path("tuoiToiDaThang").asInt(-1)).isEqualTo(-1);
        assertThat(v.get("trangThai").asBoolean()).isTrue();

        String loaiMoi = taoLoai(t);
        yeuCau.putAll(Map.of("tenVacXin", ten + " mới", "maLoaiVacXin", loaiMoi, "hamLuong", "liều thử",
                "tuoiToiThieuThang", 7, "tuoiToiDaThang", 7, "doTuoiTiemChung", "chữ thử",
                "dieuKienBaoQuan", "bảo quản thử", "donGia", 0));
        assertThat(sua(t, goc, yeuCau).ma()).isEqualTo(200);
        v = t.get(goc).data();
        assertThat(v.get("maHienThi").asString()).isEqualTo(ma);
        assertThat(v.get("tenVacXin").asString()).isEqualTo(ten + " mới");
        assertThat(v.get("loaiVacXin").get("maLoaiVacXin").asString()).isEqualTo(loaiMoi);
        assertThat(v.get("hamLuong").asString()).isEqualTo("liều thử");
        assertThat(v.get("tuoiToiThieuThang").asInt()).isEqualTo(7);
        assertThat(v.get("tuoiToiDaThang").asInt()).isEqualTo(7);
        assertThat(v.get("doTuoiTiemChung").asString()).isEqualTo("chữ thử");
        assertThat(v.get("dieuKienBaoQuan").asString()).isEqualTo("bảo quản thử");
        assertThat(v.get("donGia").decimalValue()).isZero();
    }

    @Test
    void TC01_maHienThiTangDanVaKhongBiCatKhiQuaBonChuSo() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        String loai = taoLoai(t);
        assertThat(so(t, loai)).isLessThan(so(t, loai));
        assertThat(new vn.tiemchung.vacxin.entity.VacXin(12345).getMaHienThi()).isEqualTo("VX-12345");
    }

    private static int so(TrinhDuyet t, String loai) {
        return Integer.parseInt(t.get(tao(t, vacXin(tenMoi(), loai))).data().get("maHienThi").asString().substring(3));
    }

    @Test
    void TC01_thieuTruongBatBuocBiTuChoi() {
        var kq = dangNhapMoi(VaiTro.TAI_CHINH).post(QUAN_LY, Map.of());
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactlyInAnyOrder(
                "tenVacXin", "maLoaiVacXin", "phongNguaBenh", "tuoiToiThieuThang", "donGia");
    }

    @ParameterizedTest
    @CsvSource({"donGia,-1", "donGia,1000.5", "donGia,10000000000000", "tuoiToiThieuThang,-1",
            "tuoiToiThieuThang,1801", "tuoiToiDaThang,0", "tuoiToiDaThang,1801"})
    void TC01_soKhongHopLeBiTuChoi(String o, java.math.BigDecimal sai) {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        var yeuCau = vacXin(tenMoi(), taoLoai(t));
        String goc = tao(t, yeuCau);
        yeuCau.put(o, sai);
        for (var kq : new TrinhDuyet.PhanHoi[] {t.post(QUAN_LY, yeuCau), sua(t, goc, yeuCau)}) {
            assertThat(kq.ma()).isEqualTo(400);
            assertThat(kq.oLoi()).containsExactly(o);
        }
    }

    @Test
    void TC01_loaiKhongTonTaiBiTuChoi() {
        var kq = dangNhapMoi(VaiTro.TAI_CHINH).post(QUAN_LY, vacXin(tenMoi(), UUID.randomUUID().toString()));
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly("maLoaiVacXin");
    }

    @Test
    void TC01_trungTenVaHamLuongBiTuChoiConKhacHamLuongThiDuoc() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        String ten = tenMoi();
        var yeuCau = vacXin(ten, taoLoai(t));
        tao(t, yeuCau);
        yeuCau.put("tenVacXin", ten.toUpperCase());
        var kq = t.post(QUAN_LY, yeuCau);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("VAC_XIN_DA_CO");
        assertThat(kq.oLoi()).containsExactly("tenVacXin");

        yeuCau.put("hamLuong", "loại nhỏ");
        String khac = tao(t, yeuCau);
        yeuCau.remove("hamLuong");
        assertThat(sua(t, khac, yeuCau).ma()).isEqualTo(409);
    }

    @RepeatedTest(5)
    void TC01_haiNguoiThemCungTenCungLucThiMotNguoiBiTuChoi() throws Exception {
        var a = dangNhapMoi(VaiTro.TAI_CHINH);
        var b = dangNhapMoi(VaiTro.ADMIN);
        var yeuCau = vacXin(tenMoi(), taoLoai(a));
        assertThat(dongThoi(() -> a.post(QUAN_LY, yeuCau).ma(), () -> b.post(QUAN_LY, yeuCau).ma()))
                .containsExactlyInAnyOrder(201, 409);
    }

    @Test
    void TC01_suaTuFormCuBiTuChoiDeKhongMatGiaMoi() {
        var a = dangNhapMoi(VaiTro.TAI_CHINH);
        var b = dangNhapMoi(VaiTro.TAI_CHINH);
        var formCu = vacXin(tenMoi(), taoLoai(a));
        String goc = tao(a, formCu);
        assertThat(a.put(goc, formCu).oLoi()).containsExactly("phienBan");
        formCu.put("phienBan", a.get(goc).data().get("phienBan").asInt());

        var cuaB = new HashMap<>(formCu);
        cuaB.put("donGia", 2500);
        assertThat(b.put(goc, cuaB).ma()).isEqualTo(200);
        var kq = a.put(goc, formCu);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        assertThat(a.get(goc).data().get("donGia").asInt()).isEqualTo(2500);
    }

    @RepeatedTest(5)
    void TC01_haiNguoiLuuCungLucThiChiMotNguoiDuoc() throws Exception {
        var a = dangNhapMoi(VaiTro.TAI_CHINH);
        var b = dangNhapMoi(VaiTro.TAI_CHINH);
        var yeuCau = vacXin(tenMoi(), taoLoai(a));
        String goc = tao(a, yeuCau);
        yeuCau.put("phienBan", a.get(goc).data().get("phienBan").asInt());
        assertThat(dongThoi(() -> a.put(goc, yeuCau).ma(), () -> b.put(goc, yeuCau).ma()))
                .containsExactlyInAnyOrder(200, 409);
    }

    @Test
    void TC01_ngungRoiSuDungLai() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        String ten = tenMoi();
        String goc = tao(t, vacXin(ten, taoLoai(t)));
        assertThat(t.put(goc + "/trang-thai", Map.of()).oLoi()).containsExactly("trangThai");

        var ngung = t.put(goc + "/trang-thai", Map.of("trangThai", false));
        assertThat(ngung.ma()).isEqualTo(200);
        assertThat(ngung.data().get("trangThai").asBoolean()).isFalse();
        assertThat(ngung.data().get("loaiVacXin").get("tenLoaiVacXin").asString()).startsWith("Loại");
        assertThat(ten(t.get(QUAN_LY + "?tuKhoa=" + ten))).containsExactly(ten);
        assertThat(ten(t.get(QUAN_LY + "?trangThai=false&tuKhoa=" + ten))).containsExactly(ten);
        assertThat(ten(t.get(QUAN_LY + "?trangThai=true&tuKhoa=" + ten))).isEmpty();

        assertThat(t.put(goc + "/trang-thai", Map.of("trangThai", true)).data().get("trangThai").asBoolean()).isTrue();
    }

    @Test
    void TC01_khongTimThayVaSaiDinhDang() {
        var t = dangNhapMoi(VaiTro.TAI_CHINH);
        String la = QUAN_LY + "/" + UUID.randomUUID();
        var yeuCau = new HashMap<>(vacXin(tenMoi(), taoLoai(t)));
        assertThat(t.get(la).ma()).isEqualTo(404);
        yeuCau.put("phienBan", 0);
        assertThat(t.put(la, yeuCau).ma()).isEqualTo(404);
        assertThat(t.put(la + "/trang-thai", Map.of("trangThai", false)).ma()).isEqualTo(404);
        assertThat(t.get(QUAN_LY + "/khong-phai-uuid").ma()).isEqualTo(400);
        assertThat(t.get(QUAN_LY + "?maLoai=khong-phai-uuid").ma()).isEqualTo(400);
        assertThat(t.get(QUAN_LY + "?sort=dieuKienBaoQuan").oLoi()).containsExactly("sort");
        assertThat(t.delete(QUAN_LY + "/" + UUID.randomUUID()).ma()).isEqualTo(405);
    }

    @Test
    void TC01_doiGiaGhiGiaCuGiaMoiVaNguoiSua(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.TAI_CHINH);
        var t = dangNhap(nguoi);
        var yeuCau = vacXin(tenMoi(), taoLoai(t));
        String goc = tao(t, yeuCau);
        yeuCau.put("donGia", 2500);
        var kq = sua(t, goc, yeuCau);
        assertThat(NhatKy.cua(output, kq)).anySatisfy(d -> assertThat(d)
                .contains("giaCu=1000", "giaMoi=2500", nguoi.ma().toString()));
    }
}
