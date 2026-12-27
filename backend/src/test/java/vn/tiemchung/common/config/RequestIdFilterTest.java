package vn.tiemchung.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.NhatKy;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

@ExtendWith(OutputCaptureExtension.class)
class RequestIdFilterTest extends KiemThuApi {

    @Test
    void moiRequestMotDongKhongCoQueryString(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.ADMIN);
        var kq = dangNhap(nguoi).get("/api/v1/tai-khoan?tuKhoa=tu-khoa-rieng");
        assertThat(NhatKy.cua(output, kq)).singleElement().asString()
                .contains("INFO", "[" + nguoi.ma() + "]", "GET /api/v1/tai-khoan status=200 thoiGianMs=");
        assertThat(output.getAll()).doesNotContain("tu-khoa-rieng");
    }

    @Test
    void biTuChoiQuyenVanCoMaNguoiDung(CapturedOutput output) {
        var nguoi = taoNguoi(VaiTro.KHO);
        var kq = dangNhap(nguoi).get("/api/v1/tai-khoan");
        assertThat(NhatKy.cua(output, kq)).singleElement().asString()
                .contains("[" + nguoi.ma() + "]", "status=403");
    }

    @Test
    void chuaDangNhapKhongMangMaCuaRequestTruoc(CapturedOutput output) {
        dangNhapMoi(VaiTro.KHO).get("/api/v1/auth/nguoi-dung");
        var kq = new TrinhDuyet(cong).get("/api/v1/auth/nguoi-dung");
        assertThat(NhatKy.cua(output, kq)).singleElement().asString()
                .contains("[" + kq.requestId() + "] []", "status=401");
    }
}
