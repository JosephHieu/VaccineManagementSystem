package vn.tiemchung.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

@ExtendWith(OutputCaptureExtension.class)
class QuenMatKhauTest extends KiemThuApi {

    private static final String MOI = "mat-khau-dat-lai";

    @Test
    void TK02_datLaiBangLienKetTrongEmail() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        var phienCu = dangNhap(nguoi);
        String token = yeuCau(nguoi);

        assertThat(datLai(token, "ngan").oLoi()).contains("matKhauMoi");
        assertThat(datLai(token, MOI).ma()).isEqualTo(204);
        assertThat(phienCu.get("/api/v1/auth/nguoi-dung").ma()).isEqualTo(401);
        assertThat(new TrinhDuyet(cong).dangNhap(nguoi.ten(), MAT_KHAU).ma()).isEqualTo(401);
        assertThat(new TrinhDuyet(cong).dangNhap(nguoi.ten(), MOI).ma()).isEqualTo(201);
        assertThat(datLai(token, "mat-khau-lan-hai").ma()).isEqualTo(400);
    }

    @Test
    void TK02_datLaiThanhCongThiHuyPhienTrongCookieDuLaCuaNguoiKhac() {
        var nhanVien = taoNguoi(VaiTro.HO_TRO);
        var mayChung = dangNhap(nhanVien);
        var mayKhac = dangNhap(nhanVien);
        var khach = taoNguoi(VaiTro.KHACH_HANG);
        String lienKet = yeuCau(khach);
        mayChung.quenAccessToken();

        var kq = mayChung.post("/api/v1/auth/mat-khau-moi", Map.of("token", lienKet, "matKhauMoi", MOI));
        assertThat(kq.ma()).isEqualTo(204);
        assertThat(mayChung.refreshCookie()).isNull();
        assertThat(jdbc.sql("SELECT count(*) FROM refresh_token WHERE ma_tai_khoan = ?").param(nhanVien.ma())
                .query(Integer.class).single()).isEqualTo(1);
        assertThat(mayKhac.post("/api/v1/auth/access-token", null).ma()).isEqualTo(200);
    }

    @Test
    void TK02_datLaiThatBaiThiGiuNguyenPhienTrongCookie() {
        var t = dangNhapMoi(VaiTro.HO_TRO);
        String cookie = t.refreshCookie().getValue();
        String lienKet = yeuCau(taoNguoi(VaiTro.KHACH_HANG));
        t.quenAccessToken();
        for (var sai : List.of(Map.of("token", "khong-co", "matKhauMoi", MOI), Map.of("token", lienKet, "matKhauMoi", "ngan"))) {
            var kq = t.post("/api/v1/auth/mat-khau-moi", sai);
            assertThat(kq.ma()).isEqualTo(400);
            assertThat(kq.header().firstValue("Set-Cookie")).isEmpty();
        }
        assertThat(t.refreshCookie().getValue()).isEqualTo(cookie);
        assertThat(t.post("/api/v1/auth/access-token", null).ma()).isEqualTo(200);
    }

    @Test
    void TK02_databaseChiLuuTokenDaBam() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        String token = yeuCau(nguoi);
        String luu = jdbc.sql("SELECT token FROM password_reset_tokens WHERE ma_tai_khoan = ?").param(nguoi.ma())
                .query(String.class).single();
        assertThat(luu).hasSize(64).isNotEqualTo(token);
        assertThat(datLai(luu, MOI).ma()).isEqualTo(400);
    }

    @Test
    void TK02_tokenHetHanBiTuChoi() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        String token = yeuCau(nguoi);
        jdbc.sql("UPDATE password_reset_tokens SET expiry_date = now() - interval '1 second' WHERE ma_tai_khoan = ?")
                .param(nguoi.ma()).update();
        assertThat(datLai(token, MOI).ma()).isEqualTo(400);
        dangNhap(nguoi);
    }

    @Test
    void TK02_yeuCauMoiLamLienKetCuMatHieuLuc() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        String cu = yeuCau(nguoi);
        String moi = yeuCau(nguoi);
        assertThat(datLai(cu, MOI).ma()).isEqualTo(400);
        assertThat(datLai(moi, MOI).ma()).isEqualTo(204);
    }

    @Test
    void TK02_khoaDoiEmailHoacDoiMatKhauLamLienKetMatHieuLuc() {
        var biKhoa = taoNguoi(VaiTro.KHACH_HANG);
        String t1 = yeuCau(biKhoa);
        taiKhoanService.khoa(biKhoa.ma());
        taiKhoanService.moKhoa(biKhoa.ma());
        assertThat(datLai(t1, MOI).ma()).isEqualTo(400);

        var doiEmail = taoNguoi(VaiTro.KHACH_HANG);
        String t2 = yeuCau(doiEmail);
        var yc = thongTin(doiEmail.ten(), VaiTro.KHACH_HANG);
        yc.put("email", "moi-" + doiEmail.email());
        assertThat(sua(dangNhapMoi(VaiTro.ADMIN), "/api/v1/tai-khoan/" + doiEmail.ma(), yc).ma()).isEqualTo(200);
        assertThat(datLai(t2, MOI).ma()).isEqualTo(400);

        var doiMatKhau = taoNguoi(VaiTro.KHACH_HANG);
        String t3 = yeuCau(doiMatKhau);
        matKhauService.doiMatKhau(doiMatKhau.ma(), MAT_KHAU, MOI);
        assertThat(datLai(t3, "mat-khau-khac").ma()).isEqualTo(400);
    }

    @RepeatedTest(5)
    void TK02_haiRequestCungTokenChiMotThanhCong() throws Exception {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        String token = yeuCau(nguoi);
        assertThat(dongThoi(() -> datLai(token, "mat-khau-a-1").ma(), () -> datLai(token, "mat-khau-b-1").ma()))
                .containsExactlyInAnyOrder(204, 400);
    }

    @Test
    void TK02_emailLaHoacTaiKhoanBiKhoaTraLoiNhuNhauVaKhongGuiThu() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        var biKhoa = taoNguoi(VaiTro.KHACH_HANG);
        taiKhoanService.khoa(biKhoa.ma());
        var t = new TrinhDuyet(cong);
        var la = t.post("/api/v1/auth/yeu-cau-dat-lai-mat-khau", Map.of("email", "khong-co@example.com"));
        assertThat(la.ma()).isEqualTo(202);
        assertThat(t.post("/api/v1/auth/yeu-cau-dat-lai-mat-khau", Map.of("email", biKhoa.email())).phanCoDinh())
                .isEqualTo(la.phanCoDinh());
        verify(mail, after(700).never()).send(any(SimpleMailMessage.class));
        assertThat(t.post("/api/v1/auth/yeu-cau-dat-lai-mat-khau", Map.of("email", nguoi.email())).phanCoDinh())
                .isEqualTo(la.phanCoDinh());
    }

    @Test
    void TK02_yeuCauLanThuTuTrongMotGioBiChanDuEmailCoThatHayKhong() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        yeuCau(nguoi);
        yeuCau(nguoi);
        String cuoi = yeuCau(nguoi);
        clearInvocations(mail);
        var t = new TrinhDuyet(cong);
        String duongDan = "/api/v1/auth/yeu-cau-dat-lai-mat-khau";
        var biChan = t.post(duongDan, Map.of("email", nguoi.email()));
        assertThat(biChan.ma()).isEqualTo(429);
        assertThat(biChan.code()).isEqualTo("YEU_CAU_DAT_LAI_QUA_NHIEU");

        var la = Map.of("email", tenMoi() + "@example.com");
        for (int i = 0; i < 3; i++) {
            assertThat(t.post(duongDan, la).ma()).isEqualTo(202);
        }
        assertThat(t.post(duongDan, la).phanCoDinh()).isEqualTo(biChan.phanCoDinh());
        verify(mail, after(700).never()).send(any(SimpleMailMessage.class));

        // Lần bị chặn không làm hỏng liên kết đã gửi
        assertThat(datLai(cuoi, MOI).ma()).isEqualTo(204);
        choHetGioiHan("DAT_LAI:" + nguoi.email());
        yeuCau(nguoi);
    }

    @Test
    void TK02_datLaiMatKhauThiHetBiChanDangNhap() {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        var t = new TrinhDuyet(cong);
        for (int i = 0; i < 5; i++) {
            t.dangNhap(nguoi.ten(), "sai-mat-khau");
        }
        assertThat(t.dangNhap(nguoi.ten(), MAT_KHAU).ma()).isEqualTo(429);
        assertThat(datLai(yeuCau(nguoi), MOI).ma()).isEqualTo(204);
        assertThat(t.dangNhap(nguoi.ten(), MOI).ma()).isEqualTo(201);
    }

    @Test
    void TK02_yeuCauThieuEmailBiTuChoi() {
        var t = new TrinhDuyet(cong);
        for (var noiDung : List.of(Map.of(), Map.of("email", " "), Map.of("email", "x".repeat(255)))) {
            var kq = t.post("/api/v1/auth/yeu-cau-dat-lai-mat-khau", noiDung);
            assertThat(kq.ma()).isEqualTo(400);
            assertThat(kq.oLoi()).containsExactly("email");
        }
    }

    @Test
    void TK02_guiEmailLoiVanTraLoiNhuThuongVaLogKhongLoEmail(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.KHACH_HANG);
        doThrow(new MailSendException("550 <" + nguoi.email() + "> bị từ chối")).when(mail).send(any(SimpleMailMessage.class));
        var kq = new TrinhDuyet(cong).post("/api/v1/auth/yeu-cau-dat-lai-mat-khau", Map.of("email", nguoi.email()));
        assertThat(kq.ma()).isEqualTo(202);
        assertThat(NhatKy.cho(output, kq, "ERROR")).filteredOn(d -> d.contains("ERROR")).singleElement().asString()
                .contains("maTaiKhoan=" + nguoi.ma(), "MailSendException");
        assertThat(output.getAll()).doesNotContain(nguoi.email());
    }

    /** Yêu cầu đặt lại rồi lấy token trong email. */
    private String yeuCau(Nguoi nguoi) {
        clearInvocations(mail);
        assertThat(new TrinhDuyet(cong).post("/api/v1/auth/yeu-cau-dat-lai-mat-khau", Map.of("email", nguoi.email().toUpperCase())).ma())
                .isEqualTo(202);
        var thu = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, timeout(5000)).send(thu.capture());
        assertThat(thu.getValue().getTo()).containsExactly(nguoi.email());
        return thu.getValue().getText().split("#token=")[1].split("\\s")[0];
    }

    private TrinhDuyet.PhanHoi datLai(String token, String matKhauMoi) {
        return new TrinhDuyet(cong).post("/api/v1/auth/mat-khau-moi", Map.of("token", token, "matKhauMoi", matKhauMoi));
    }
}
