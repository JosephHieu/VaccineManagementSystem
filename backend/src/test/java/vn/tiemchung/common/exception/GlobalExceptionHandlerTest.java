package vn.tiemchung.common.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.auth.service.PhienService;
import vn.tiemchung.common.security.CurrentUserLoader;
import vn.tiemchung.common.security.VaiTro;

@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest extends KiemThuApi {

    @MockitoSpyBean
    CurrentUserLoader loader;

    @MockitoSpyBean
    PhienService phienService;

    @Test
    void loiTraCungDangKemRequestIdVaBoTruongNull() {
        var kq = new TrinhDuyet(cong).get("/api/v1/auth/nguoi-dung");
        assertThat(kq.ma()).isEqualTo(401);
        assertThat(kq.json().propertyNames())
                .containsExactlyInAnyOrder("success", "code", "message", "requestId", "timestamp");
        assertThat(kq.json().get("success").asBoolean()).isFalse();
        assertThat(kq.code()).isEqualTo("UNAUTHORIZED");
    }

    @Test
    void khongCoQuyenKhongTimThayVaSaiPhuongThuc() {
        var kho = dangNhapMoi(VaiTro.KHO);
        assertThat(kho.get("/api/v1/tai-khoan").code()).isEqualTo("FORBIDDEN");
        var khongCo = kho.get("/api/v1/chua-co");
        assertThat(khongCo.ma()).isEqualTo(404);
        assertThat(khongCo.code()).isEqualTo("NOT_FOUND");
        assertThat(kho.put("/api/v1/tai-khoan", Map.of()).ma()).isEqualTo(405);
    }

    @Test
    void loiTrongFilterTra500ChungKhongLoChiTiet() {
        var t = dangNhapMoi(VaiTro.KHO);
        doThrow(new DataAccessResourceFailureException("chi tiết nội bộ")).when(loader).load(any(), anyInt());
        var kq = t.get("/api/v1/auth/nguoi-dung");
        assertThat(kq.ma()).isEqualTo(500);
        assertThat(kq.code()).isEqualTo("INTERNAL_ERROR");
        assertThat(kq.json().get("requestId").asString()).isEqualTo(kq.requestId());
        assertThat(kq.noiDung()).doesNotContain("nội bộ");
    }

    @Test
    void loi500CoRequestIdTrungVoiLogVaKhongLoStackTrace(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t = dangNhap(nguoi);
        doThrow(new IllegalStateException("chi tiết nội bộ")).when(phienService).nguoiDung(any());
        var kq = t.get("/api/v1/auth/nguoi-dung");

        assertThat(kq.ma()).isEqualTo(500);
        assertThat(kq.json().get("requestId").asString()).isEqualTo(kq.requestId());
        assertThat(kq.json().propertyNames())
                .containsExactlyInAnyOrder("success", "code", "message", "requestId", "timestamp");
        assertThat(kq.noiDung()).doesNotContain("nội bộ", "IllegalState", "at vn.", "at org.", ".java");

        assertThat(NhatKy.cua(output, kq)).hasSize(2).allMatch(d -> d.contains("[" + nguoi.ma() + "]"))
                .filteredOn(d -> d.contains("ERROR")).hasSize(1);
        assertThat(output.getAll()).containsOnlyOnce("java.lang.IllegalStateException: chi tiết nội bộ")
                .contains("at vn.tiemchung.");
    }
}
