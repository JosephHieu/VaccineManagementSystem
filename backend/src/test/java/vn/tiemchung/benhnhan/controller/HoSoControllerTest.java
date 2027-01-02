package vn.tiemchung.benhnhan.controller;

import static org.assertj.core.api.Assertions.assertThat;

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

/** KH-03 và QT-09. Mọi bệnh nhân ở đây là bịa. */
@ExtendWith(OutputCaptureExtension.class)
class HoSoControllerTest extends KiemThuApi {

    private static final String GOC = "/api/v1/ho-so";
    private static final String NHAN_VIEN = "/api/v1/benh-nhan";

    private static LocalDate homNay() {
        return LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    }

    private static Map<String, Object> hoSo(String ten) {
        Map<String, Object> m = new HashMap<>();
        m.put("tenBenhNhan", ten);
        m.put("ngaySinh", "1990-02-03");
        m.put("gioiTinh", "NU");
        m.put("diaChi", "Địa chỉ thử");
        m.put("sdt", "0900 000 000");
        return m;
    }

    private static Map<String, Object> lienHe(int phienBan) {
        Map<String, Object> m = new HashMap<>();
        m.put("diaChi", "Nơi mới");
        m.put("sdt", "0911111111");
        m.put("phienBan", phienBan);
        return m;
    }

    /** @return mã của hồ sơ vừa thêm */
    private static String them(TrinhDuyet t, Map<String, Object> yeuCau) {
        var kq = t.post(GOC, yeuCau);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(201);
        return kq.data().get("maBenhNhan").asString();
    }

    private static int phienBan(TrinhDuyet t, String ma) {
        return t.get(GOC + "/" + ma).data().get("phienBan").asInt();
    }

    private static List<String> cacTen(TrinhDuyet t) {
        return t.get(GOC).data().get("items").valueStream().map(b -> b.get("tenBenhNhan").asString()).toList();
    }

    // ---- QT-09 ----

    @Test
    void QT09_khachAKhongXemDuocHoSoCuaB() {
        var a = dangNhapMoi(VaiTro.KHACH_HANG);
        var b = dangNhapMoi(VaiTro.KHACH_HANG);
        String cuaA = tenMoi();
        String cuaB = tenMoi();
        them(a, hoSo(cuaA));
        String maB = them(b, hoSo(cuaB));

        var kq = a.get(GOC + "/" + maB);
        assertThat(kq.ma()).isEqualTo(404);
        assertThat(kq.code()).isEqualTo("HO_SO_KHONG_TON_TAI");
        // Giống hệt mã không có thật, để không dò được mã nào tồn tại
        assertThat(kq.phanCoDinh()).isEqualTo(a.get(GOC + "/" + UUID.randomUUID()).phanCoDinh());
        assertThat(cacTen(a)).containsExactly(cuaA);
        assertThat(cacTen(b)).containsExactly(cuaB);
    }

    @Test
    void QT09_khachAKhongSuaDuocHoSoCuaB() {
        var a = dangNhapMoi(VaiTro.KHACH_HANG);
        var b = dangNhapMoi(VaiTro.KHACH_HANG);
        String maB = them(b, hoSo(tenMoi()));
        String truoc = b.get(GOC + "/" + maB).phanCoDinh();
        int phienBan = phienBan(b, maB);

        var kq = a.put(GOC + "/" + maB + "/lien-he", lienHe(phienBan));
        assertThat(kq.ma()).isEqualTo(404);
        assertThat(kq.code()).isEqualTo("HO_SO_KHONG_TON_TAI");
        // Sai phiên bản cũng trả lời như vậy, không lộ ra là hồ sơ có thật
        for (String ma : List.of(maB, UUID.randomUUID().toString())) {
            assertThat(a.put(GOC + "/" + ma + "/lien-he", lienHe(phienBan + 9)).phanCoDinh())
                    .isEqualTo(kq.phanCoDinh());
        }
        assertThat(b.get(GOC + "/" + maB).phanCoDinh()).isEqualTo(truoc);
    }

    @Test
    void QT09_khachKhongDungDuocApiNhanVien() {
        var a = taoNguoi(VaiTro.KHACH_HANG);
        var t = dangNhap(a);
        var b = dangNhapMoi(VaiTro.KHACH_HANG);
        for (String ma : List.of(them(t, hoSo(tenMoi())), them(b, hoSo(tenMoi())))) {
            String duongDan = NHAN_VIEN + "/" + ma;
            var yeuCau = hoSo(tenMoi());
            yeuCau.put("phienBan", 2);
            assertThat(List.of(
                    t.get(NHAN_VIEN).ma(),
                    t.get(duongDan).ma(),
                    t.post(NHAN_VIEN, yeuCau).ma(),
                    t.put(duongDan, yeuCau).ma(),
                    t.put(duongDan + "/tai-khoan", Map.of("maTaiKhoan", a.ma(), "phienBan", 2)).ma(),
                    t.get(NHAN_VIEN + "/trung?tenBenhNhan=a&ngaySinh=1990-02-03").ma(),
                    t.get(NHAN_VIEN + "/tai-khoan-khach?dinhDanh=a").ma())).containsOnly(403);
        }
    }

    @Test
    void QT09_guiKemMaTaiKhoanCuaBThiVanGanVaoA() {
        var a = dangNhapMoi(VaiTro.KHACH_HANG);
        var nguoiB = taoNguoi(VaiTro.KHACH_HANG);
        var b = dangNhap(nguoiB);
        var yeuCau = hoSo(tenMoi());
        yeuCau.put("maTaiKhoan", nguoiB.ma());
        var kq = a.post(GOC, yeuCau);
        // Được phép bỏ qua hoặc từ chối trường lạ, miễn là không lọt sang B
        assertThat(kq.ma()).isEqualTo(201);
        String ma = kq.data().get("maBenhNhan").asString();
        assertThat(a.get(GOC + "/" + ma).ma()).isEqualTo(200);
        assertThat(cacTen(b)).isEmpty();

        var sua = lienHe(phienBan(a, ma));
        sua.put("maTaiKhoan", nguoiB.ma());
        assertThat(a.put(GOC + "/" + ma + "/lien-he", sua).ma()).isEqualTo(200);
        assertThat(b.get(GOC + "/" + ma).ma()).isEqualTo(404);
    }

    @Test
    void QT09_hoSoChuaGanVaHoSoVuaBiGoThiKhongTruyCapDuoc() {
        var khach = taoNguoi(VaiTro.KHACH_HANG);
        var t = dangNhap(khach);
        var yTe = dangNhapMoi(VaiTro.Y_TE);
        String ma = yTe.post(NHAN_VIEN, hoSo(tenMoi())).data().get("maBenhNhan").asString();
        assertThat(t.get(GOC + "/" + ma).ma()).isEqualTo(404);

        assertThat(gan(yTe, ma, khach.ma()).ma()).isEqualTo(200);
        assertThat(t.get(GOC + "/" + ma).ma()).isEqualTo(200);

        assertThat(gan(yTe, ma, null).ma()).isEqualTo(200);
        int phienBan = yTe.get(NHAN_VIEN + "/" + ma).data().get("phienBan").asInt();
        assertThat(t.get(GOC + "/" + ma).ma()).isEqualTo(404);
        assertThat(t.put(GOC + "/" + ma + "/lien-he", lienHe(phienBan)).ma()).isEqualTo(404);
        assertThat(cacTen(t)).isEmpty();
    }

    private static TrinhDuyet.PhanHoi gan(TrinhDuyet yTe, String ma, UUID maTaiKhoan) {
        Map<String, Object> m = new HashMap<>();
        m.put("maTaiKhoan", maTaiKhoan);
        m.put("phienBan", yTe.get(NHAN_VIEN + "/" + ma).data().get("phienBan").asInt());
        return yTe.put(NHAN_VIEN + "/" + ma + "/tai-khoan", m);
    }

    @Test
    void KH03_chuaDangNhapBiTuChoi() {
        var t = new TrinhDuyet(cong);
        String ma = GOC + "/" + UUID.randomUUID();
        assertThat(List.of(t.get(GOC).ma(), t.get(ma).ma(), t.post(GOC, hoSo("a")).ma(),
                t.put(ma + "/lien-he", lienHe(0)).ma())).containsOnly(401);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = "KHACH_HANG")
    void KH03_vaiTroKhacBiTuChoi(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String ma = GOC + "/" + UUID.randomUUID();
        assertThat(List.of(t.get(GOC).ma(), t.get(ma).ma(), t.post(GOC, hoSo("a")).ma(),
                t.put(ma + "/lien-he", lienHe(0)).ma())).containsOnly(403);
    }

    // ---- KH-03 ----

    @Test
    void KH03_themXemVaSuaLienHe() {
        var t = dangNhapMoi(VaiTro.KHACH_HANG);
        String ten = "Trần " + tenMoi();
        var yeuCau = hoSo("  " + ten + " ");
        yeuCau.put("ngaySinh", homNay().minusMonths(7).withDayOfMonth(1).toString());
        yeuCau.put("nguoiGiamHo", "Mẹ Thử");
        yeuCau.put("sdt", "+84 912-345.678");
        String ma = them(t, yeuCau);
        var b = t.get(GOC + "/" + ma).data();
        assertThat(b.propertyNames()).doesNotContain("taiKhoan", "maTaiKhoan");
        assertThat(b.get("maHienThi").asString()).matches("BN\\d{6}");
        assertThat(b.get("tenBenhNhan").asString()).isEqualTo(ten);
        assertThat(b.get("tuoiThang").asInt()).isEqualTo(7);
        assertThat(b.get("sdt").asString()).isEqualTo("0912345678");

        // Q29: gửi kèm họ tên, ngày sinh, giới tính cũng không đổi được
        var sua = hoSo("Người khác");
        sua.putAll(lienHe(b.get("phienBan").asInt()));
        sua.put("nguoiGiamHo", " Bố Thử ");
        sua.put("sdt", "+84 911 111 111");
        assertThat(t.put(GOC + "/" + ma + "/lien-he", sua).ma()).isEqualTo(200);
        var moi = t.get(GOC + "/" + ma).data();
        assertThat(moi.get("nguoiGiamHo").asString()).isEqualTo("Bố Thử");
        assertThat(moi.get("diaChi").asString()).isEqualTo("Nơi mới");
        assertThat(moi.get("sdt").asString()).isEqualTo("0911111111");
        for (String o : List.of("maHienThi", "tenBenhNhan", "ngaySinh", "gioiTinh")) {
            assertThat(moi.get(o)).isEqualTo(b.get(o));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"tenBenhNhan", "ngaySinh", "gioiTinh", "diaChi", "sdt"})
    void KH03_themThieuOBatBuocBiTuChoi(String o) {
        var yeuCau = hoSo(tenMoi());
        yeuCau.remove(o);
        var kq = dangNhapMoi(VaiTro.KHACH_HANG).post(GOC, yeuCau);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly(o);
    }

    @ParameterizedTest
    @CsvSource({"sdt,abc", "sdt,", "diaChi,' '", "diaChi,\u00a0", "phienBan,"})
    void KH03_suaDuLieuSaiBiTuChoi(String o, String sai) {
        var t = dangNhapMoi(VaiTro.KHACH_HANG);
        String ma = them(t, hoSo(tenMoi()));
        var sua = lienHe(phienBan(t, ma));
        sua.put(o, sai);
        var kq = t.put(GOC + "/" + ma + "/lien-he", sua);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly(o);
    }

    @Test
    void KH03_duoi18TuoiPhaiCoNguoiGiamHo() {
        var t = dangNhapMoi(VaiTro.KHACH_HANG);
        var yeuCau = hoSo(tenMoi());
        yeuCau.put("ngaySinh", homNay().minusYears(5).toString());
        assertThat(t.post(GOC, yeuCau).code()).isEqualTo("THIEU_NGUOI_GIAM_HO");
        yeuCau.put("nguoiGiamHo", "Mẹ Thử");
        String ma = them(t, yeuCau);
        var kq = t.put(GOC + "/" + ma + "/lien-he", lienHe(phienBan(t, ma)));
        assertThat(kq.code()).isEqualTo("THIEU_NGUOI_GIAM_HO");
        assertThat(kq.oLoi()).containsExactly("nguoiGiamHo");
    }

    @Test
    void KH03_suaTuFormCuBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHACH_HANG);
        String ma = them(t, hoSo(tenMoi()));
        var sua = lienHe(phienBan(t, ma));
        assertThat(t.put(GOC + "/" + ma + "/lien-he", sua).ma()).isEqualTo(200);
        var kq = t.put(GOC + "/" + ma + "/lien-he", sua);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
    }

    @Test
    void KH03_trungTrongTaiKhoanThiCanhBaoXacNhanThiThemDuoc() {
        var t = dangNhapMoi(VaiTro.KHACH_HANG);
        String rieng = tenMoi();
        them(t, hoSo("Đỗ Ánh " + rieng));
        var giong = hoSo("do  ANH " + rieng);
        var kq = t.post(GOC, giong);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("HO_SO_CO_THE_TRUNG");
        giong.put("xacNhanKhongTrung", true);
        them(t, giong);
    }

    @Test
    void KH03_trungVoiTaiKhoanKhacThiVanThemVaChiNhanVienThay() {
        var a = dangNhapMoi(VaiTro.KHACH_HANG);
        var b = dangNhapMoi(VaiTro.KHACH_HANG);
        String ten = tenMoi();
        String maA = them(a, hoSo(ten));
        String maB = them(b, hoSo(ten));
        assertThat(cacTen(b)).hasSize(1);
        var yTe = dangNhapMoi(VaiTro.Y_TE);
        assertThat(gan(yTe, maA, null).ma()).isEqualTo(200);
        // Nhân viên cần biết hồ sơ nào đã có khách xem được, trước khi gắn tài khoản
        assertThat(yTe.get(NHAN_VIEN + "/trung?ngaySinh=1990-02-03&tenBenhNhan=" + ten).data().get("items")
                .valueStream().map(h -> h.get("maBenhNhan").asString() + " " + h.get("daGanTaiKhoan").asBoolean()))
                .containsExactlyInAnyOrder(maA + " false", maB + " true");
    }

    @RepeatedTest(3)
    void KH03_toiDa10HoSoKeCaKhiThemCungLuc() throws Exception {
        var khach = taoNguoi(VaiTro.KHACH_HANG);
        var t = dangNhap(khach);
        var mayKhac = dangNhap(khach);
        for (int i = 0; i < 9; i++) {
            them(t, hoSo(tenMoi()));
        }
        assertThat(dongThoi(() -> t.post(GOC, hoSo(tenMoi())).ma(), () -> mayKhac.post(GOC, hoSo(tenMoi())).ma()))
                .containsExactlyInAnyOrder(201, 409);
        assertThat(t.post(GOC, hoSo(tenMoi())).code()).isEqualTo("DA_DU_HO_SO");

        // Nhân viên gắn thêm thì không bị giới hạn
        var yeuCau = hoSo(tenMoi());
        yeuCau.put("maTaiKhoan", khach.ma());
        assertThat(dangNhapMoi(VaiTro.Y_TE).post(NHAN_VIEN, yeuCau).ma()).isEqualTo(201);
        assertThat(cacTen(t)).hasSize(11);
    }

    @Test
    void KH03_logKhongCoThongTinBenhNhan(CapturedOutput output) {
        var t = dangNhapMoi(VaiTro.KHACH_HANG);
        String ten = tenMoi();
        var yeuCau = hoSo(ten);
        yeuCau.put("nguoiGiamHo", "GiamHo" + ten);
        yeuCau.put("diaChi", "DiaChi" + ten);
        yeuCau.put("sdt", "0987654321");
        var themXong = t.post(GOC, yeuCau);
        String ma = themXong.data().get("maBenhNhan").asString();
        yeuCau.put("phienBan", phienBan(t, ma));
        var suaXong = t.put(GOC + "/" + ma + "/lien-he", yeuCau);
        var trung = t.post(GOC, yeuCau);
        assertThat(List.of(themXong.ma(), suaXong.ma(), trung.ma())).containsExactly(201, 200, 409);
        assertThat(NhatKy.cua(output, suaXong)).anySatisfy(d -> assertThat(d).contains("Khách sửa", ma));
        assertThat(output.getAll()).doesNotContain(ten, "0987654321", themXong.data().get("maHienThi").asString());
    }
}
