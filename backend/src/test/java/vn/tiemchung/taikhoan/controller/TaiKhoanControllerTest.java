package vn.tiemchung.taikhoan.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Year;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.security.VaiTro;

@ExtendWith(OutputCaptureExtension.class)
class TaiKhoanControllerTest extends KiemThuApi {

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = "ADMIN")
    void TK03_vaiTroKhacKhongQuanLyDuocTaiKhoan(VaiTro vaiTro) {
        var nanNhan = taoNguoi(VaiTro.KHACH_HANG);
        var t = dangNhapMoi(vaiTro);
        String goc = "/api/v1/tai-khoan/" + nanNhan.ma();
        assertThat(t.get("/api/v1/tai-khoan").ma()).isEqualTo(403);
        assertThat(t.get(goc).ma()).isEqualTo(403);
        assertThat(t.post("/api/v1/tai-khoan", thongTin(tenMoi(), VaiTro.ADMIN)).ma()).isEqualTo(403);
        var sua = thongTin(nanNhan.ten(), VaiTro.ADMIN);
        sua.put("phienBan", 0);
        assertThat(t.put(goc, sua).ma()).isEqualTo(403);
        assertThat(t.put(goc + "/trang-thai", Map.of("trangThai", false)).ma()).isEqualTo(403);
        assertThat(t.post(goc + "/mat-khau-tam", null).ma()).isEqualTo(403);
    }

    @Test
    void TK03_taoSuaXemTaiKhoanNhanVien() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        String ten = tenMoi();
        var yeuCau = thongTin(ten, VaiTro.KHO);
        yeuCau.put("namSinh", 1990);
        yeuCau.put("sdt", "0900000000");
        var tao = admin.post("/api/v1/tai-khoan", yeuCau);
        assertThat(tao.ma()).isEqualTo(201);
        String goc = "/api/v1/tai-khoan/" + tao.data().get("maTaiKhoan").asString();

        yeuCau.put("hoTen", "Tên Mới");
        yeuCau.put("vaiTro", new VaiTro[] {VaiTro.KHO, VaiTro.Y_TE});
        assertThat(sua(admin, goc, yeuCau).ma()).isEqualTo(200);
        var xem = admin.get(goc).data();
        assertThat(xem.get("hoTen").asString()).isEqualTo("Tên Mới");
        assertThat(xem.get("sdt").asString()).isEqualTo("0900000000");
        assertThat(xem.get("vaiTro").size()).isEqualTo(2);
        assertThat(jdbc.sql("SELECT ten_nhan_vien FROM nhan_vien WHERE ma_tai_khoan = ?::uuid")
                .param(xem.get("maTaiKhoan").asString()).query(String.class).list()).containsExactly("Tên Mới");
    }

    @Test
    void TK03_trungTenHoacEmailBiTuChoiKhongPhanBietHoaThuong() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var co = taoNguoi(VaiTro.KHO);
        var trungTen = thongTin(tenMoi(), VaiTro.KHO);
        trungTen.put("tenDangNhap", co.ten().toUpperCase());
        var kq = admin.post("/api/v1/tai-khoan", trungTen);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.oLoi()).contains("tenDangNhap");

        var trungEmail = thongTin(tenMoi(), VaiTro.KHO);
        trungEmail.put("email", co.email().toUpperCase());
        kq = admin.post("/api/v1/tai-khoan", trungEmail);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.oLoi()).contains("email");

        var khac = taoNguoi(VaiTro.KHO);
        assertThat(sua(admin, "/api/v1/tai-khoan/" + khac.ma(), trungEmail).ma()).isEqualTo(409);
    }

    @Test
    void TK03_trungEmailChiGhiMotCanhBaoVaKhongLoEmail(CapturedOutput output) {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var co = taoNguoi(VaiTro.KHO);
        var yeuCau = thongTin(tenMoi(), VaiTro.KHO);
        yeuCau.put("email", co.email());
        var kq = admin.post("/api/v1/tai-khoan", yeuCau);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(NhatKy.cua(output, kq)).hasSize(2)
                .filteredOn(d -> d.contains("WARN")).singleElement().asString().contains("code=EMAIL_DA_DUNG");
        assertThat(output.getAll()).doesNotContain(co.email());
    }

    @Test
    void TK03_duLieuSaiBiTuChoi() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var sai = thongTin("tên có dấu", new VaiTro[0]);
        sai.put("email", "khong-phai-email");
        sai.put("hoTen", " ");
        var kq = admin.post("/api/v1/tai-khoan", sai);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi())
                .containsExactlyInAnyOrder("tenDangNhap", "email", "hoTen", "vaiTro");
        assertThat(admin.get("/api/v1/tai-khoan/khong-phai-uuid").ma()).isEqualTo(400);
        assertThat(admin.get("/api/v1/tai-khoan/" + UUID.randomUUID()).ma()).isEqualTo(404);
    }

    @Test
    void TK03_namSinhTu1900DenNamNay() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var nguoi = taoNguoi(VaiTro.KHO);
        String goc = "/api/v1/tai-khoan/" + nguoi.ma();
        int namNay = Year.now().getValue();
        var yeuCau = thongTin(nguoi.ten(), VaiTro.KHO);
        for (int dung : new int[] {1900, namNay}) {
            yeuCau.put("namSinh", dung);
            assertThat(sua(admin, goc, yeuCau).ma()).isEqualTo(200);
        }
        for (int sai : new int[] {1899, namNay + 1}) {
            yeuCau.put("namSinh", sai);
            assertThat(sua(admin, goc, yeuCau).oLoi()).containsExactly("namSinh");
            var tao = thongTin(tenMoi(), VaiTro.KHO);
            tao.put("namSinh", sai);
            var kq = admin.post("/api/v1/tai-khoan", tao);
            assertThat(kq.ma()).isEqualTo(400);
            assertThat(kq.oLoi()).containsExactly("namSinh");
        }
    }

    @Test
    void TK03_suaTuFormCuBiTuChoiDeKhongMatThayDoiCuaNguoiKhac() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var nguoi = taoNguoi(VaiTro.KHO);
        String goc = "/api/v1/tai-khoan/" + nguoi.ma();
        var formCu = thongTin(nguoi.ten(), VaiTro.KHO);
        assertThat(admin.put(goc, formCu).oLoi()).containsExactly("phienBan");
        formCu.put("phienBan", admin.get(goc).data().get("phienBan").asInt());
        // Đổi mật khẩu không phải là sửa thông tin nên không làm form hết hiệu lực
        admin.post(goc + "/mat-khau-tam", null);
        assertThat(admin.get(goc).data().get("phienBan").asInt()).isEqualTo(formCu.get("phienBan"));

        assertThat(sua(admin, goc, thongTin(nguoi.ten(), VaiTro.KHO, VaiTro.Y_TE)).ma()).isEqualTo(200);
        var kq = admin.put(goc, formCu);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        assertThat(admin.get(goc).data().get("vaiTro").size()).isEqualTo(2);
    }

    @Test
    void TK03_namSinhVaSdtCuaTaiKhoanThuanKhachBiTuChoi() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        for (var o : Map.of("namSinh", (Object) 1990, "sdt", "0900000000").entrySet()) {
            var yeuCau = thongTin(tenMoi(), VaiTro.KHACH_HANG);
            yeuCau.put(o.getKey(), o.getValue());
            var kq = admin.post("/api/v1/tai-khoan", yeuCau);
            assertThat(kq.ma()).isEqualTo(400);
            assertThat(kq.oLoi()).containsExactly(o.getKey());
        }
        // Từng là nhân viên thì vẫn còn hồ sơ để lưu
        var nguoi = taoNguoi(VaiTro.KHO);
        var yeuCau = thongTin(nguoi.ten(), VaiTro.KHACH_HANG);
        yeuCau.put("namSinh", 1990);
        assertThat(sua(admin, "/api/v1/tai-khoan/" + nguoi.ma(), yeuCau).data().get("namSinh").asInt()).isEqualTo(1990);
    }

    @Test
    void TK03_adminCapMatKhauTamChoNhanVien() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var nguoi = taoNguoi(VaiTro.KHO);
        var phienCu = dangNhap(nguoi);
        var kq = admin.post("/api/v1/tai-khoan/" + nguoi.ma() + "/mat-khau-tam", null);
        assertThat(kq.ma()).isEqualTo(200);
        assertThat(phienCu.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        assertThat(new TrinhDuyet(cong).dangNhap(nguoi.ten(), MAT_KHAU).ma()).isEqualTo(401);
        var dn = new TrinhDuyet(cong).dangNhap(nguoi.ten(), kq.data().get("matKhauTam").asString());
        assertThat(dn.ma()).isEqualTo(201);
        assertThat(dn.data().get("nguoiDung").get("phaiDoiMatKhau").asBoolean()).isTrue();
        assertThat(admin.post("/api/v1/tai-khoan/" + UUID.randomUUID() + "/mat-khau-tam", null).ma()).isEqualTo(404);
    }

    @Test
    void TK03_doiQuyenKetThucPhienConSuaTenThiKhong() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var nguoi = taoNguoi(VaiTro.KHO);
        var phien = dangNhap(nguoi);
        var yeuCau = thongTin(nguoi.ten(), VaiTro.KHO);
        yeuCau.put("hoTen", "Tên Mới");
        sua(admin, "/api/v1/tai-khoan/" + nguoi.ma(), yeuCau);
        assertThat(phien.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(200);
        sua(admin, "/api/v1/tai-khoan/" + nguoi.ma(), thongTin(nguoi.ten(), VaiTro.Y_TE));
        assertThat(phien.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
    }

    @Test
    void TK03_timKiemCoiKyTuDaiDienLaChuThuong() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var nguoi = taoNguoi(VaiTro.KHO);
        assertThat(admin.get("/api/v1/tai-khoan?tuKhoa=" + nguoi.ten().toUpperCase()).data().get("totalItems").asInt())
                .isEqualTo(1);
        assertThat(admin.get("/api/v1/tai-khoan?tuKhoa=%25").data().get("totalItems").asInt()).isZero();
        assertThat(admin.get("/api/v1/tai-khoan?page=-1").ma()).isEqualTo(200);
    }

    @Test
    void TK03_phanTrangToiDa100VaChiSapXepTheoCotDuocPhep() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var kq = admin.get("/api/v1/tai-khoan?size=1000&sort=tenDangNhap,asc");
        assertThat(kq.data().get("size").asInt()).isEqualTo(100);
        assertThat(admin.get("/api/v1/tai-khoan?size=1").data().get("items").size()).isEqualTo(1);
        var sai = admin.get("/api/v1/tai-khoan?sort=matKhau,asc");
        assertThat(sai.ma()).isEqualTo(400);
        assertThat(sai.oLoi()).containsExactly("sort");
    }

    @Test
    void TK03_khoaRoiMoKhoaQuaApi() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var nguoi = taoNguoi(VaiTro.KHO);
        String goc = "/api/v1/tai-khoan/" + nguoi.ma() + "/trang-thai";
        assertThat(admin.put(goc, Map.of()).ma()).isEqualTo(400);
        assertThat(admin.put(goc, Map.of("trangThai", false)).data().get("trangThai").asBoolean()).isFalse();
        assertThat(new TrinhDuyet(cong).dangNhap(nguoi.ten(), MAT_KHAU).ma()).isEqualTo(401);
        assertThat(admin.put(goc, Map.of("trangThai", true)).data().get("trangThai").asBoolean()).isTrue();
        dangNhap(nguoi);
    }

    @Test
    void TK03_khongKhoaHayGoQuyenAdminCuoiCung() {
        var nguoi = taoNguoi(VaiTro.ADMIN);
        var admin = dangNhap(nguoi);
        chiConAdmin(nguoi);
        assertThat(admin.put("/api/v1/tai-khoan/" + nguoi.ma() + "/trang-thai", Map.of("trangThai", false)).ma()).isEqualTo(409);
        assertThat(sua(admin, "/api/v1/tai-khoan/" + nguoi.ma(), thongTin(nguoi.ten(), VaiTro.KHO)).ma()).isEqualTo(409);
        assertThat(admin.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(200);
    }

    @RepeatedTest(5)
    void TK03_haiAdminKhoaLanNhauCungLucVanConMotNguoi() throws Exception {
        var a = taoNguoi(VaiTro.ADMIN);
        var b = taoNguoi(VaiTro.ADMIN);
        chiConAdmin(a, b);
        var kq = dongThoi(() -> thuKhoa(a), () -> thuKhoa(b));
        assertThat(kq).containsExactlyInAnyOrder(true, false);
    }

    private boolean thuKhoa(Nguoi n) {
        try {
            taiKhoanService.khoa(n.ma());
            return true;
        } catch (AppException e) {
            return false;
        }
    }

    private void chiConAdmin(Nguoi... nguoi) {
        var ma = Arrays.stream(nguoi).map(Nguoi::ma).toList();
        jdbc.sql("""
                UPDATE tai_khoan SET trang_thai = false WHERE ma_tai_khoan NOT IN (:ma) AND ma_tai_khoan IN (
                    SELECT ma_tai_khoan FROM chi_tiet_phan_quyen JOIN phan_quyen USING (ma_quyen)
                    WHERE ten_quyen = 'ADMIN')""").param("ma", ma).update();
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = {"ADMIN", "HO_TRO"})
    void TK04_vaiTroKhacKhongTaoDuocKhach(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        assertThat(t.get("/api/v1/khach-hang/tai-khoan").ma()).isEqualTo(403);
        assertThat(t.post("/api/v1/khach-hang/tai-khoan", thongTin(tenMoi())).ma()).isEqualTo(403);
        var khach = taoNguoi(VaiTro.KHACH_HANG);
        assertThat(t.post("/api/v1/khach-hang/tai-khoan/" + khach.ma() + "/mat-khau-tam", null).ma()).isEqualTo(403);
        dangNhap(khach);
    }

    @Test
    void TK04_duLieuSaiHoacTrungBiTuChoi() {
        var hoTro = dangNhapMoi(VaiTro.HO_TRO);
        String goc = "/api/v1/khach-hang/tai-khoan";
        var sai = thongTin("tên có dấu");
        sai.put("email", "khong-phai-email");
        sai.put("hoTen", " ");
        sai.put("cmnd", "123");
        var kq = hoTro.post(goc, sai);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactlyInAnyOrder("tenDangNhap", "email", "hoTen", "cmnd");

        var co = taoNguoi(VaiTro.KHACH_HANG);
        var trungTen = thongTin(co.ten());
        trungTen.put("email", tenMoi() + "@example.com");
        kq = hoTro.post(goc, trungTen);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.oLoi()).containsExactly("tenDangNhap");

        var trungEmail = thongTin(tenMoi());
        trungEmail.put("email", co.email());
        kq = hoTro.post(goc, trungEmail);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.oLoi()).containsExactly("email");
    }

    @Test
    void TK04_adminCungTaoXemVaDatLaiDuocTaiKhoanKhach() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        String goc = "/api/v1/khach-hang/tai-khoan";
        String ten = tenMoi();
        var tao = admin.post(goc, thongTin(ten));
        assertThat(tao.ma()).isEqualTo(201);
        assertThat(admin.get(goc + "?tuKhoa=" + ten).data().get("totalItems").asInt()).isEqualTo(1);
        String ma = tao.data().get("maTaiKhoan").asString();
        assertThat(admin.post(goc + "/" + ma + "/mat-khau-tam", null).ma()).isEqualTo(200);
    }

    @Test
    void TK04_hoTroTaoLuonRaKhachHangDuGuiKemQuyenKhac() {
        var hoTro = dangNhapMoi(VaiTro.HO_TRO);
        String ten = tenMoi();
        var kq = hoTro.post("/api/v1/khach-hang/tai-khoan", thongTin(ten, VaiTro.ADMIN));
        assertThat(kq.ma()).isEqualTo(201);
        var dn = new TrinhDuyet(cong).dangNhap(ten, kq.data().get("matKhauTam").asString()).data().get("nguoiDung");
        assertThat(dn.get("vaiTro").toString()).isEqualTo("[\"KHACH_HANG\"]");
        assertThat(dn.get("phaiDoiMatKhau").asBoolean()).isTrue();
        assertThat(jdbc.sql("SELECT count(*) FROM nhan_vien WHERE ma_tai_khoan = ?::uuid")
                .param(dn.get("maTaiKhoan").asString()).query(Integer.class).single()).isZero();
    }

    @Test
    void TK04_hoTroChiThayVaDatLaiDuocTaiKhoanThuanKhach() {
        var hoTro = dangNhapMoi(VaiTro.HO_TRO);
        var khach = taoNguoi(VaiTro.KHACH_HANG);
        var vuaLaNhanVien = taoNguoi(VaiTro.KHACH_HANG, VaiTro.Y_TE);
        var admin = taoNguoi(VaiTro.ADMIN);
        String goc = "/api/v1/khach-hang/tai-khoan";

        for (var n : new Nguoi[] {vuaLaNhanVien, admin}) {
            assertThat(hoTro.get(goc + "?tuKhoa=" + n.ten()).data().get("totalItems").asInt()).isZero();
            assertThat(hoTro.post(goc + "/" + n.ma() + "/mat-khau-tam", null).ma()).isEqualTo(404);
            dangNhap(n);
        }

        var phien = dangNhap(khach);
        assertThat(hoTro.get(goc + "?tuKhoa=" + khach.ten()).data().get("totalItems").asInt()).isEqualTo(1);
        var tam = hoTro.post(goc + "/" + khach.ma() + "/mat-khau-tam", null);
        assertThat(tam.ma()).isEqualTo(200);
        assertThat(phien.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        assertThat(new TrinhDuyet(cong).dangNhap(khach.ten(), tam.data().get("matKhauTam").asString()).ma())
                .isEqualTo(201);
    }
}
