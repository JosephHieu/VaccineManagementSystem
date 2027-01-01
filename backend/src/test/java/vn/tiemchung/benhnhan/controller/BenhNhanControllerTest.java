package vn.tiemchung.benhnhan.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

/** Mọi bệnh nhân ở đây là bịa. */
@ExtendWith(OutputCaptureExtension.class)
class BenhNhanControllerTest extends KiemThuApi {

    private static final String GOC = "/api/v1/benh-nhan";

    private static LocalDate homNay() {
        return LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    }

    private static Map<String, Object> benhNhan(String ten) {
        Map<String, Object> m = new HashMap<>();
        m.put("tenBenhNhan", ten);
        m.put("ngaySinh", "1990-02-03");
        m.put("gioiTinh", "NU");
        m.put("diaChi", "Địa chỉ thử");
        m.put("sdt", "0900 000 000");
        return m;
    }

    /** @return đường dẫn hồ sơ vừa tạo */
    private static String tao(TrinhDuyet t, Map<String, Object> yeuCau) {
        var kq = t.post(GOC, yeuCau);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(201);
        return GOC + "/" + kq.data().get("maBenhNhan").asString();
    }

    private static List<String> tim(TrinhDuyet t, String tuKhoa) {
        var kq = t.get(GOC + "?size=100&tuKhoa=" + URLEncoder.encode(tuKhoa, StandardCharsets.UTF_8));
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        return kq.data().get("items").valueStream().map(b -> b.get("tenBenhNhan").asString()).toList();
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"KHO", "TAI_CHINH", "HO_TRO", "KHACH_HANG"})
    void YT01_vaiTroKhacKhongXemHaySuaDuocHoSo(VaiTro vaiTro) {
        String hoSo = tao(dangNhapMoi(VaiTro.Y_TE), benhNhan(tenMoi()));
        var t = dangNhapMoi(vaiTro);
        var yeuCau = benhNhan(tenMoi());
        yeuCau.put("phienBan", 0);
        assertThat(List.of(
                t.get(GOC).ma(),
                t.get(hoSo).ma(),
                t.post(GOC, yeuCau).ma(),
                t.put(hoSo, yeuCau).ma(),
                t.put(hoSo + "/tai-khoan", Map.of("phienBan", 0)).ma(),
                t.get(GOC + "/trung?tenBenhNhan=a&ngaySinh=1990-02-03").ma(),
                t.get(GOC + "/tai-khoan-khach?dinhDanh=a").ma())).containsOnly(403);
    }

    @Test
    void YT01_chuaDangNhapBiTuChoi() {
        var t = new TrinhDuyet(cong);
        assertThat(t.get(GOC).ma()).isEqualTo(401);
        assertThat(t.get(GOC + "/" + UUID.randomUUID()).ma()).isEqualTo(401);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"Y_TE", "ADMIN"})
    void YT02_taoXemSuaHoSo(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String ten = "Trần " + tenMoi();
        var yeuCau = benhNhan("  " + ten.replace(" ", "   ") + " ");
        yeuCau.put("sdt", "+84 912-345.678");
        String hoSo = tao(t, yeuCau);
        var b = t.get(hoSo).data();
        String ma = b.get("maHienThi").asString();
        assertThat(ma).matches("BN\\d{6}");
        assertThat(b.get("tenBenhNhan").asString()).isEqualTo(ten);
        assertThat(b.get("ngaySinh").asString()).isEqualTo("1990-02-03");
        assertThat(b.get("sdt").asString()).isEqualTo("0912345678");
        assertThat(b.path("taiKhoan").isObject()).isFalse();

        yeuCau = benhNhan(ten + " mới");
        yeuCau.put("ngaySinh", homNay().minusMonths(7).withDayOfMonth(1).toString());
        yeuCau.put("gioiTinh", "NAM");
        yeuCau.put("nguoiGiamHo", " Người Giám Hộ ");
        yeuCau.put("diaChi", "Nơi khác");
        assertThat(sua(t, hoSo, yeuCau).ma()).isEqualTo(200);
        b = t.get(hoSo).data();
        assertThat(b.get("maHienThi").asString()).isEqualTo(ma);
        assertThat(b.get("tenBenhNhan").asString()).isEqualTo(ten + " mới");
        assertThat(b.get("tuoiThang").asInt()).isEqualTo(7);
        assertThat(b.get("gioiTinh").asString()).isEqualTo("NAM");
        assertThat(b.get("nguoiGiamHo").asString()).isEqualTo("Người Giám Hộ");
        assertThat(b.get("diaChi").asString()).isEqualTo("Nơi khác");
    }

    @Test
    void YT01_timTheoMaHoTenVaDienThoai() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        String rieng = tenMoi();
        String ten = "Đỗ Ánh " + rieng;
        var yeuCau = benhNhan(ten);
        String so = "09" + "%08d".formatted(Math.floorMod(rieng.hashCode(), 100_000_000));
        yeuCau.put("sdt", so);
        String ma = t.get(tao(t, yeuCau)).data().get("maHienThi").asString();
        tao(t, benhNhan(tenMoi()));

        assertThat(tim(t, "do anh  " + rieng.toUpperCase())).containsExactly(ten);
        assertThat(tim(t, ma)).containsExactly(ten);
        assertThat(tim(t, ma.toLowerCase())).containsExactly(ten);
        int soThuTu = Integer.parseInt(ma.substring(2));
        assertThat(tim(t, "bn " + soThuTu)).contains(ten);
        assertThat(tim(t, "BN" + soThuTu)).contains(ten);
        assertThat(tim(t, so)).containsExactly(ten);
        assertThat(tim(t, so.substring(0, 4) + " " + so.substring(4, 7) + "." + so.substring(7))).containsExactly(ten);
        assertThat(tim(t, "+84 " + so.substring(1))).containsExactly(ten);
        assertThat(tim(t, "%")).isEmpty();
        assertThat(tim(t, "_")).isEmpty();
        assertThat(tim(t, "khong co ai " + rieng)).isEmpty();
    }

    @Test
    void YT01_sapXepTheoCotDuocPhep() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        String rieng = tenMoi();
        tao(t, benhNhan(rieng + " a"));
        tao(t, benhNhan(rieng + " b"));
        assertThat(t.get(GOC + "?sort=tenBenhNhan,desc&tuKhoa=" + rieng).data().get("items").valueStream()
                .map(b -> b.get("tenBenhNhan").asString())).containsExactly(rieng + " b", rieng + " a");
        assertThat(t.get(GOC + "?sort=diaChi").oLoi()).containsExactly("sort");
    }

    @ParameterizedTest
    @ValueSource(strings = {"tenBenhNhan", "ngaySinh", "gioiTinh", "diaChi", "sdt"})
    void YT02_thieuOBatBuocBiTuChoi(String o) {
        var t = dangNhapMoi(VaiTro.Y_TE);
        var yeuCau = benhNhan(tenMoi());
        String hoSo = tao(t, yeuCau);
        yeuCau.remove(o);
        assertThat(t.post(GOC, yeuCau).oLoi()).containsExactly(o);
        var kq = sua(t, hoSo, yeuCau);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly(o);
    }

    @ParameterizedTest
    @CsvSource({"sdt,abc", "sdt,1234567", "sdt,--------", "sdt,' '", "tenBenhNhan,' '", "diaChi,' '",
            "ngaySinh,1800-01-01"})
    void YT02_duLieuSaiBiTuChoi(String o, String sai) {
        var yeuCau = benhNhan(tenMoi());
        yeuCau.put(o, sai);
        var kq = dangNhapMoi(VaiTro.Y_TE).post(GOC, yeuCau);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly(o);
    }

    @Test
    void YT02_ngaySinhTuongLaiVaGioiTinhLaBiTuChoi() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        var yeuCau = benhNhan(tenMoi());
        yeuCau.put("nguoiGiamHo", "Người Giám Hộ");
        yeuCau.put("ngaySinh", homNay().plusDays(1).toString());
        assertThat(t.post(GOC, yeuCau).code()).isEqualTo("NGAY_SINH_CHUA_DUNG");
        yeuCau.put("ngaySinh", homNay().toString());
        tao(t, yeuCau);
        yeuCau.put("gioiTinh", "LA");
        assertThat(t.post(GOC, yeuCau).ma()).isEqualTo(400);
    }

    @Test
    void YT02_duoi18TuoiPhaiCoNguoiGiamHo() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        var yeuCau = benhNhan(tenMoi());
        yeuCau.put("nguoiGiamHo", " ");
        yeuCau.put("ngaySinh", homNay().minusYears(18).plusDays(1).toString());
        var kq = t.post(GOC, yeuCau);
        assertThat(kq.code()).isEqualTo("THIEU_NGUOI_GIAM_HO");
        assertThat(kq.oLoi()).containsExactly("nguoiGiamHo");

        yeuCau.put("ngaySinh", homNay().minusYears(18).toString());
        String hoSo = tao(t, yeuCau);
        yeuCau.put("ngaySinh", homNay().minusYears(5).toString());
        assertThat(sua(t, hoSo, yeuCau).code()).isEqualTo("THIEU_NGUOI_GIAM_HO");
    }

    @Test
    void YT02_trungHoTenVaNgaySinhThiCanhBaoXacNhanThiTaoDuoc() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        String rieng = tenMoi();
        tao(t, benhNhan("Đỗ Ánh " + rieng));
        var giong = benhNhan("do  ANH " + rieng);
        assertThat(t.post(GOC, giong).ma()).isEqualTo(409);
        assertThat(t.post(GOC, giong).code()).isEqualTo("HO_SO_CO_THE_TRUNG");
        // Tên dài hơn, cùng ngày sinh: là người khác, không được hiện trong danh sách trùng
        tao(t, benhNhan("Đỗ Ánh " + rieng + "h"));
        assertThat(t.get(GOC + "/trung?ngaySinh=1990-02-03&tenBenhNhan=do%20%20ANH%20" + rieng).data().get("items")
                .valueStream().map(b -> b.get("tenBenhNhan").asString())).containsExactly("Đỗ Ánh " + rieng);
        assertThat(t.get(GOC + "/trung?ngaySinh=sai&tenBenhNhan=a").ma()).isEqualTo(400);

        giong.put("xacNhanKhongTrung", true);
        tao(t, giong);
        var khacNgay = benhNhan("Đỗ Ánh " + rieng);
        khacNgay.put("ngaySinh", "1990-02-04");
        tao(t, khacNgay);
    }

    @RepeatedTest(5)
    void YT02_haiNguoiTaoCungBenhNhanCungLucThiMotNguoiDuocCanhBao() throws Exception {
        var a = dangNhapMoi(VaiTro.Y_TE);
        var b = dangNhapMoi(VaiTro.ADMIN);
        String rieng = tenMoi();
        assertThat(dongThoi(() -> a.post(GOC, benhNhan("Đỗ Ánh " + rieng)).ma(),
                () -> b.post(GOC, benhNhan("do anh " + rieng)).ma())).containsExactlyInAnyOrder(201, 409);
    }

    @Test
    void YT02_tenDanTuNoiKhacVanTimDuocVaVanBaoTrung() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        String rieng = tenMoi();
        String ten = "Đỗ Ánh " + rieng;
        // Dấu cách không ngắt dòng, và dấu thanh tách rời chữ cái
        String dan = java.text.Normalizer.normalize(ten, java.text.Normalizer.Form.NFD).replace(" ", "\u00a0");
        tao(t, benhNhan(dan + "\u00a0"));
        assertThat(tim(t, "do anh " + rieng)).containsExactly(ten);
        assertThat(tim(t, dan)).containsExactly(ten);
        assertThat(t.post(GOC, benhNhan(ten)).code()).isEqualTo("HO_SO_CO_THE_TRUNG");
        for (String o : List.of("tenBenhNhan", "diaChi")) {
            var trong = benhNhan(tenMoi());
            trong.put(o, "\u00a0");
            assertThat(t.post(GOC, trong).oLoi()).containsExactly(o);
        }
    }

    @Test
    void D7_motTaiKhoanCoNhieuBenhNhanGanVaGo() {
        var khach = taoNguoi(VaiTro.KHACH_HANG);
        var t = dangNhapMoi(VaiTro.Y_TE);
        for (String dinhDanh : List.of(khach.ten().toUpperCase(), "%20" + khach.email())) {
            var k = t.get(GOC + "/tai-khoan-khach?dinhDanh=" + dinhDanh).data();
            assertThat(k.get("maTaiKhoan").asString()).isEqualTo(khach.ma().toString());
            assertThat(k.propertyNames()).containsExactlyInAnyOrder("maTaiKhoan", "tenDangNhap", "hoTen");
        }
        var yeuCau = benhNhan(tenMoi());
        yeuCau.put("maTaiKhoan", khach.ma());
        String con1 = tao(t, yeuCau);
        String con2 = tao(t, benhNhan(tenMoi()));
        assertThat(sua(t, con2, "/tai-khoan", khach.ma()).ma()).isEqualTo(200);
        for (String con : List.of(con1, con2)) {
            assertThat(t.get(con).data().get("taiKhoan").get("tenDangNhap").asString()).isEqualTo(khach.ten());
        }
        // Sửa thông tin không làm mất tài khoản đã gắn
        assertThat(sua(t, con1, benhNhan(tenMoi())).data().get("taiKhoan").isObject()).isTrue();

        assertThat(sua(t, con1, "/tai-khoan", null).ma()).isEqualTo(200);
        assertThat(t.get(con1).data().path("taiKhoan").isObject()).isFalse();
        assertThat(t.get(con2).data().path("taiKhoan").isObject()).isTrue();
    }

    private static TrinhDuyet.PhanHoi sua(TrinhDuyet t, String hoSo, String duoi, UUID maTaiKhoan) {
        Map<String, Object> m = new HashMap<>();
        m.put("maTaiKhoan", maTaiKhoan);
        m.put("phienBan", t.get(hoSo).data().get("phienBan").asInt());
        return t.put(hoSo + duoi, m);
    }

    @Test
    void YT02_khongGanDuocTaiKhoanKhongPhaiKhachDangHoatDong() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        var nhanVien = taoNguoi(VaiTro.KHO);
        var biKhoa = taoNguoi(VaiTro.KHACH_HANG);
        taiKhoanService.khoa(biKhoa.ma());
        String hoSo = tao(t, benhNhan(tenMoi()));
        for (UUID ma : List.of(nhanVien.ma(), biKhoa.ma(), UUID.randomUUID())) {
            assertThat(sua(t, hoSo, "/tai-khoan", ma).oLoi()).containsExactly("maTaiKhoan");
            var yeuCau = benhNhan(tenMoi());
            yeuCau.put("maTaiKhoan", ma);
            assertThat(t.post(GOC, yeuCau).code()).isEqualTo("TAI_KHOAN_KHACH_CHUA_DUNG");
        }
        for (String ten : List.of(nhanVien.ten(), biKhoa.email(), biKhoa.ten().substring(0, 5), "")) {
            assertThat(t.get(GOC + "/tai-khoan-khach?dinhDanh=" + ten).code()).isEqualTo("TAI_KHOAN_KHACH_CHUA_DUNG");
        }
    }

    @Test
    void YT02_suaTuFormCuBiTuChoi() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        var yeuCau = benhNhan(tenMoi());
        String hoSo = tao(t, yeuCau);
        yeuCau.put("phienBan", t.get(hoSo).data().get("phienBan").asInt());
        assertThat(t.put(hoSo, yeuCau).ma()).isEqualTo(200);
        assertThat(t.put(hoSo, yeuCau).code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        assertThat(t.put(hoSo + "/tai-khoan", Map.of("phienBan", yeuCau.get("phienBan"))).code())
                .isEqualTo("DU_LIEU_DA_THAY_DOI");
    }

    @RepeatedTest(3)
    void YT02_haiNguoiLuuCungLucThiChiMotNguoiDuoc() throws Exception {
        var a = dangNhapMoi(VaiTro.Y_TE);
        var b = dangNhapMoi(VaiTro.ADMIN);
        var yeuCau = benhNhan(tenMoi());
        String hoSo = tao(a, yeuCau);
        yeuCau.put("phienBan", a.get(hoSo).data().get("phienBan").asInt());
        assertThat(dongThoi(() -> a.put(hoSo, yeuCau).ma(), () -> b.put(hoSo, yeuCau).ma()))
                .containsExactlyInAnyOrder(200, 409);
    }

    @Test
    void YT01_khongTimThay() {
        var t = dangNhapMoi(VaiTro.Y_TE);
        String la = GOC + "/" + UUID.randomUUID();
        var yeuCau = benhNhan(tenMoi());
        yeuCau.put("phienBan", 0);
        assertThat(t.get(la).code()).isEqualTo("BENH_NHAN_KHONG_TON_TAI");
        assertThat(t.put(la, yeuCau).ma()).isEqualTo(404);
        assertThat(t.get(GOC + "/khong-phai-uuid").ma()).isEqualTo(400);
    }

    @Test
    void YT02_logKhongCoThongTinBenhNhan(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.Y_TE);
        var t = dangNhap(nguoi);
        String ten = tenMoi();
        var yeuCau = benhNhan(ten);
        yeuCau.put("ngaySinh", homNay().minusYears(3).toString());
        yeuCau.put("nguoiGiamHo", "GiamHo" + ten);
        yeuCau.put("diaChi", "DiaChi" + ten);
        yeuCau.put("sdt", "0987654321");
        var taoXong = t.post(GOC, yeuCau);
        String hoSo = GOC + "/" + taoXong.data().get("maBenhNhan").asString();
        String maBn = taoXong.data().get("maHienThi").asString();
        var suaXong = sua(t, hoSo, yeuCau);
        var qua = new HashMap<>(yeuCau);
        qua.put("nguoiGiamHo", "x".repeat(300));
        var hong = new HashMap<>(yeuCau);
        hong.put("gioiTinh", ten);

        var cacLan = List.of(taoXong, suaXong, t.get(hoSo), t.get(GOC + "?tuKhoa=" + ten),
                t.get(GOC + "?tuKhoa=0987654321"), t.post(GOC, yeuCau), t.post(GOC, qua), t.post(GOC, hong));
        assertThat(cacLan).extracting(TrinhDuyet.PhanHoi::ma)
                .containsExactly(201, 200, 200, 200, 200, 409, 400, 400);
        for (var lan : cacLan) {
            assertThat(NhatKy.cua(output, lan)).allSatisfy(d -> assertThat(d)
                    .doesNotContain(ten, "0987654321", yeuCau.get("ngaySinh").toString(), maBn));
        }
        assertThat(NhatKy.cua(output, suaXong)).anySatisfy(d -> assertThat(d)
                .contains("Cập nhật hồ sơ", hoSo.substring(GOC.length() + 1), nguoi.ma().toString()));
        assertThat(output.getAll()).doesNotContain(ten, "0987654321");
    }
}
