package vn.tiemchung.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Map;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.OpaqueToken;
import vn.tiemchung.common.security.VaiTro;
import vn.tiemchung.taikhoan.service.TaoAdminDauTien;

@ExtendWith(OutputCaptureExtension.class)
class DangNhapTest extends KiemThuApi {

    private static final String LAM_MOI = "/api/v1/auth/access-token";

    @Value("${tiem-chung.jwt.secret}")
    String khoa;

    @Autowired
    TaoAdminDauTien taoAdminDauTien;

    @Autowired
    ApplicationArguments thamSo;

    @Test
    void TK01_dangNhapDungTraVaiTroTheoThuTuSpec() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG, VaiTro.Y_TE, VaiTro.KHO);
        var t = new TrinhDuyet(cong);
        var kq = t.dangNhap(nguoi.ten().toUpperCase(), MAT_KHAU);
        assertThat(kq.ma()).isEqualTo(201);
        assertThat(kq.data().get("nguoiDung").get("vaiTro").toString()).isEqualTo("[\"KHO\",\"Y_TE\",\"KHACH_HANG\"]");
        assertThat(kq.noiDung()).doesNotContain("$2a$");
        assertThat(t.get("/api/v1/auth/nguoi-dung").data()).isEqualTo(kq.data().get("nguoiDung"));
    }

    @Test
    void TK01_saiTenSaiMatKhauVaBiKhoaNhanCungMotTraLoi() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var biKhoa = taoNguoi(VaiTro.KHO);
        taiKhoanService.khoa(biKhoa.ma());
        var t = new TrinhDuyet(cong);

        var saiTen = t.dangNhap(tenMoi(), MAT_KHAU);
        assertThat(saiTen.ma()).isEqualTo(401);
        assertThat(saiTen.code()).isEqualTo("SAI_THONG_TIN_DANG_NHAP");
        assertThat(t.dangNhap(nguoi.ten(), "sai-mat-khau").phanCoDinh()).isEqualTo(saiTen.phanCoDinh());
        assertThat(t.dangNhap(biKhoa.ten(), MAT_KHAU).phanCoDinh()).isEqualTo(saiTen.phanCoDinh());
    }

    @Test
    void TK01_dangNhapSaiGhiCanhBaoKhongLoTenVaMatKhau(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.KHO);
        var kq = new TrinhDuyet(cong).dangNhap(nguoi.ten(), "mat-khau-go-nham");
        assertThat(NhatKy.cua(output, kq)).filteredOn(d -> d.contains("WARN")).singleElement().asString()
                .contains("code=SAI_THONG_TIN_DANG_NHAP");
        assertThat(output.getAll()).doesNotContain(nguoi.ten(), "mat-khau-go-nham");
    }

    @Test
    void TK01_sai5LanThiChanDuTenCoThatHayKhong(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.KHO);
        var phienDangMo = dangNhap(nguoi);
        var t = new TrinhDuyet(cong);
        saiLienTiep(nguoi.ten(), 5);
        var biChan = t.dangNhap(" " + nguoi.ten().toUpperCase(), MAT_KHAU);
        assertThat(biChan.ma()).isEqualTo(429);
        assertThat(biChan.code()).isEqualTo("DANG_NHAP_SAI_QUA_NHIEU");
        assertThat(NhatKy.cua(output, biChan)).filteredOn(d -> d.contains("WARN")).hasSize(1);

        String khongCo = tenMoi();
        saiLienTiep(khongCo, 5);
        assertThat(t.dangNhap(khongCo, MAT_KHAU).phanCoDinh()).isEqualTo(biChan.phanCoDinh());

        assertThat(phienDangMo.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(200);
        dangNhapMoi(VaiTro.KHO);
        choHetGioiHan("DANG_NHAP:" + nguoi.ten());
        dangNhap(nguoi);
    }

    @Test
    void TK01_lanSaiThuNamTinhLaiDu15PhutConBiChanThiKhongKeoDai() {
        String ten = tenMoi();
        saiLienTiep(ten, 4);
        jdbc.sql("UPDATE gioi_han_thu SET het_han = now() + interval '1 minute' WHERE khoa = ?")
                .param(OpaqueToken.hash("DANG_NHAP:" + ten)).update();
        saiLienTiep(ten, 1);
        var hetHan = hetHan(ten);
        assertThat(hetHan).isAfter(Instant.now().plusSeconds(14 * 60));
        assertThat(new TrinhDuyet(cong).dangNhap(ten, MAT_KHAU).ma()).isEqualTo(429);
        assertThat(hetHan(ten)).isEqualTo(hetHan);
    }

    @Test
    void TK01_dangNhapDungThiDemLaiTuDau() {
        var nguoi = taoNguoi(VaiTro.KHO);
        for (int i = 0; i < 2; i++) {
            saiLienTiep(nguoi.ten(), 4);
            dangNhap(nguoi);
        }
    }

    @RepeatedTest(5)
    void TK01_haiLanSaiCungLucKhongVuotGioiHan() throws Exception {
        String ten = tenMoi();
        saiLienTiep(ten, 4);
        assertThat(dongThoi(() -> new TrinhDuyet(cong).dangNhap(ten, "sai-a").ma(),
                () -> new TrinhDuyet(cong).dangNhap(ten, "sai-b").ma())).containsExactlyInAnyOrder(401, 429);
    }

    @Test
    void TK01_capMatKhauTamThiHetBiChan() {
        var nguoi = taoNguoi(VaiTro.KHO);
        saiLienTiep(nguoi.ten(), 5);
        String tam = taiKhoanService.capMatKhauTam(nguoi.ma()).matKhauTam();
        assertThat(new TrinhDuyet(cong).dangNhap(nguoi.ten(), tam).ma()).isEqualTo(201);
    }

    private void saiLienTiep(String ten, int soLan) {
        for (int i = 0; i < soLan; i++) {
            assertThat(new TrinhDuyet(cong).dangNhap(ten, "sai-mat-khau").ma()).isEqualTo(401);
        }
    }

    private Instant hetHan(String ten) {
        return jdbc.sql("SELECT het_han FROM gioi_han_thu WHERE khoa = ?").param(OpaqueToken.hash("DANG_NHAP:" + ten))
                .query(OffsetDateTime.class).single().toInstant();
    }

    @Test
    void TK01_matKhauRatDaiKhongGayLoiMayChu() {
        var nguoi = taoNguoi(VaiTro.KHO);
        assertThat(new TrinhDuyet(cong).dangNhap(nguoi.ten(), "x".repeat(150)).ma()).isEqualTo(401);
    }

    @Test
    void TK01_dangNhapLaiThuHoiRefreshTokenCu() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t = dangNhap(nguoi);
        String cu = t.refreshCookie().getValue();
        t.dangNhap(nguoi.ten(), MAT_KHAU);
        assertThat(t.refreshCookie().getValue()).isNotEqualTo(cu);
        assertThat(jdbc.sql("SELECT count(*) FROM refresh_token WHERE ma_tai_khoan = ?").param(nguoi.ma())
                .query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void TK01_refreshTokenChiNamTrongCookieHttpOnlyVaDatabaseLuuBanBam() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t = new TrinhDuyet(cong);
        var kq = t.dangNhap(nguoi.ten(), MAT_KHAU);
        var cookie = t.refreshCookie();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/api/v1/auth");
        assertThat(kq.noiDung()).doesNotContain(cookie.getValue());
        assertThat(jdbc.sql("SELECT token FROM refresh_token WHERE ma_tai_khoan = ?").param(nguoi.ma())
                .query(String.class).single()).hasSize(64).isNotEqualTo(cookie.getValue());
    }

    @Test
    void TK01_chiCoCookieThiKhongGoiDuocApiNhungLamMoiDuocToken() {
        var t = dangNhapMoi(VaiTro.KHO);
        t.quenAccessToken();
        assertThat(t.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        assertThat(t.post(LAM_MOI, null).ma()).isEqualTo(200);
        assertThat(t.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(200);
    }

    @Test
    void TK01_khongLamMoiDuocKhiThieuHoacHetHanRefreshToken() {
        var khongCo = new TrinhDuyet(cong).post(LAM_MOI, null);
        assertThat(khongCo.ma()).isEqualTo(401);
        assertThat(khongCo.code()).isEqualTo("PHIEN_HET_HAN");

        var nguoi = taoNguoi(VaiTro.KHO);
        var t = dangNhap(nguoi);
        jdbc.sql("UPDATE refresh_token SET ngay_het_han = now() - interval '1 second' WHERE ma_tai_khoan = ?")
                .param(nguoi.ma()).update();
        t.quenAccessToken();
        assertThat(t.post(LAM_MOI, null).ma()).isEqualTo(401);
    }

    @Test
    void TK01_accessTokenHetHanHoacSaiChuKyBiTuChoi() throws Exception {
        var nguoi = taoNguoi(VaiTro.KHO);
        assertThat(goiVoiToken(token(nguoi, khoa, 60))).isEqualTo(200);
        assertThat(goiVoiToken(token(nguoi, khoa, -120))).isEqualTo(401);
        assertThat(goiVoiToken(token(nguoi, "khoa-khac-khoa-khac-khoa-khac-1234", 60))).isEqualTo(401);
    }

    @Test
    void TK01_dangXuatThuHoiRefreshTokenVaXoaCookie() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t = dangNhap(nguoi);
        assertThat(t.delete("/api/v1/auth/phien").ma()).isEqualTo(204);
        assertThat(t.refreshCookie()).isNull();
        assertThat(jdbc.sql("SELECT count(*) FROM refresh_token WHERE ma_tai_khoan = ?").param(nguoi.ma())
                .query(Integer.class).single()).isZero();
    }

    @Test
    void TK01_biKhoaThiMatPhienNgayVaMoKhoaKhongHoiSinhPhienCu() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t1 = dangNhap(nguoi);
        var t2 = dangNhap(nguoi);
        taiKhoanService.khoa(nguoi.ma());
        assertThat(t1.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        taiKhoanService.moKhoa(nguoi.ma());
        assertThat(t2.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        t2.quenAccessToken();
        assertThat(t2.post(LAM_MOI, null).ma()).isEqualTo(401);
        dangNhap(nguoi);
    }

    @Test
    void TK01_chuaDoiMatKhauTamThiChiDuocDoiMatKhau() {
        String ten = tenMoi();
        String tam = dangNhapMoi(VaiTro.ADMIN).post("/api/v1/tai-khoan", thongTin(ten, VaiTro.ADMIN))
                .data().get("matKhauTam").asString();
        var t = new TrinhDuyet(cong);
        assertThat(t.dangNhap(ten, tam).data().get("nguoiDung").get("phaiDoiMatKhau").asBoolean()).isTrue();
        assertThat(t.get("/api/v1/tai-khoan").ma()).isEqualTo(403);
        assertThat(t.get("/api/v1/khach-hang/tai-khoan").ma()).isEqualTo(403);

        assertThat(doi(t, tam, tam).ma()).isEqualTo(400);
        assertThat(doi(t, tam, MAT_KHAU).ma()).isEqualTo(200);
        assertThat(t.get("/api/v1/tai-khoan").ma()).isEqualTo(200);
        assertThat(new TrinhDuyet(cong).dangNhap(ten, tam).ma()).isEqualTo(401);
    }

    @Test
    void TK01_doiMatKhauGiuPhienNayVaKetThucPhienKhac() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t1 = dangNhap(nguoi);
        var t2 = dangNhap(nguoi);
        assertThat(doi(t1, "sai-mat-khau", "mat-khau-moi-1").oLoi()).contains("matKhauHienTai");
        assertThat(doi(t1, MAT_KHAU, "ngan").oLoi()).contains("matKhauMoi");
        assertThat(doi(t1, MAT_KHAU, "ắ".repeat(25)).oLoi()).contains("matKhauMoi");
        assertThat(t2.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(200);

        assertThat(doi(t1, MAT_KHAU, "mat-khau-moi-1").ma()).isEqualTo(200);
        assertThat(t1.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(200);
        assertThat(t2.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        t1.quenAccessToken();
        assertThat(t1.post(LAM_MOI, null).ma()).isEqualTo(200);
        t2.quenAccessToken();
        assertThat(t2.post(LAM_MOI, null).ma()).isEqualTo(401);
    }

    @Test
    void TK01_apiKhacCanDangNhap() {
        var t = new TrinhDuyet(cong);
        assertThat(t.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        assertThat(t.get("/api/chua-co").ma()).isEqualTo(401);
        assertThat(t.put("/api/v1/auth/mat-khau", Map.of()).ma()).isEqualTo(401);
    }

    @Test
    void adminDauTienPhaiDoiMatKhauVaChiDuocTaoMotLan() {
        // Test về Admin cuối cùng có thể đã khóa tài khoản này
        jdbc.sql("UPDATE tai_khoan SET trang_thai = true WHERE ten_dang_nhap = 'admin.dau.tien'").update();
        var kq = new TrinhDuyet(cong).dangNhap("admin.dau.tien", MAT_KHAU_ADMIN_DAU_TIEN);
        assertThat(kq.data().get("nguoiDung").get("phaiDoiMatKhau").asBoolean()).isTrue();
        long truoc = soTaiKhoan();
        taoAdminDauTien.run(thamSo);
        assertThat(taiKhoanService.taoAdminDauTien(tenMoi(), tenMoi() + "@example.com", MAT_KHAU)).isFalse();
        assertThat(soTaiKhoan()).isEqualTo(truoc);
    }

    private static String token(Nguoi nguoi, String khoa, int conHanGiay) {
        var encoder = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(khoa.getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
        Instant hetHan = Instant.now().plusSeconds(conHanGiay);
        var claims = JwtClaimsSet.builder().subject(nguoi.ma().toString()).issuedAt(hetHan.minusSeconds(300))
                .expiresAt(hetHan).claim("phienBanPhien", 2).build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private int goiVoiToken(String token) throws Exception {
        try (var http = HttpClient.newHttpClient()) {
            return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + cong + "/api/v1/auth/nguoi-dung"))
                    .header("Authorization", "Bearer " + token).build(), HttpResponse.BodyHandlers.discarding()).statusCode();
        }
    }

    private long soTaiKhoan() {
        return jdbc.sql("SELECT count(*) FROM tai_khoan").query(Long.class).single();
    }

    private static TrinhDuyet.PhanHoi doi(TrinhDuyet t, String cu, String moi) {
        return t.put("/api/v1/auth/mat-khau", Map.of("matKhauHienTai", cu, "matKhauMoi", moi));
    }
}
