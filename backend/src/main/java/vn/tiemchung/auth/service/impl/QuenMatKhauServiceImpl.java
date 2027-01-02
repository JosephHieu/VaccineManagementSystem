package vn.tiemchung.auth.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import vn.tiemchung.auth.service.QuenMatKhauService;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.email.service.GuiThuService;
import vn.tiemchung.taikhoan.service.MatKhauService;

/** Không có @Transactional: token đã commit rồi mới gửi email. */
@Service
@RequiredArgsConstructor
class QuenMatKhauServiceImpl implements QuenMatKhauService {

    private final MatKhauService matKhau;
    private final GuiThuService guiThu;
    private final AppProperties properties;

    @Override
    @Async
    public void guiLienKet(String email) {
        // Token nằm sau dấu # nên không bị gửi lên máy chủ hay ghi vào nhật ký truy cập
        matKhau.taoToken(email).ifPresent(y -> guiThu.gui(y.maTaiKhoan(), y.email(), "Đặt lại mật khẩu", """
                Chào %s,

                Mở liên kết sau để đặt lại mật khẩu. Liên kết có hạn %d phút và chỉ dùng được một lần:

                %s/dat-lai-mat-khau#token=%s

                Nếu bạn không yêu cầu, hãy bỏ qua thư này. Mật khẩu của bạn không thay đổi.
                """.formatted(y.hoTen(), properties.hanDatLaiMatKhau().toMinutes(), properties.diaChiWeb(),
                y.token())));
    }
}
