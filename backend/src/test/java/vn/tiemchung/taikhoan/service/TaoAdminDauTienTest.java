package vn.tiemchung.taikhoan.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.taikhoan.repository.TaiKhoanRepository;

class TaoAdminDauTienTest {

    private final TaiKhoanService service = mock(TaiKhoanService.class);

    @Test
    void TK03_tenVaEmailSaiQuyTacThiDungKhoiDongVaNeuTenBien() {
        assertThatThrownBy(() -> chay("admin@trungtam.vn", "khong-phai-email"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_TEN_DANG_NHAP: Tên đăng nhập gồm")
                .hasMessageContaining("ADMIN_EMAIL: Email chưa đúng")
                .hasMessageNotContaining("trungtam");
        verify(service, never()).taoAdminDauTien(any(), any(), any());
    }

    @Test
    void TK03_boQuaKhoangTrangHaiDau() {
        chay(" admin ", " admin@example.com ");
        verify(service).taoAdminDauTien(" admin ", " admin@example.com ", "mat-khau-thu-1");
    }

    private void chay(String ten, String email) {
        var cauHinh = new AppProperties("web", "email", null, null, null,
                new AppProperties.AdminDauTien(ten, email, "mat-khau-thu-1"));
        try (var nhaMay = Validation.buildDefaultValidatorFactory()) {
            new TaoAdminDauTien(service, mock(TaiKhoanRepository.class), cauHinh, nhaMay.getValidator()).run(null);
        }
    }
}
