package vn.tiemchung.auth.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import vn.tiemchung.auth.service.QuenMatKhauService;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.taikhoan.service.MatKhauService;

/** Không có @Transactional: token đã commit rồi mới gửi email. */
@Service
@RequiredArgsConstructor
@Slf4j
class QuenMatKhauServiceImpl implements QuenMatKhauService {

    private final MatKhauService matKhau;
    private final JavaMailSender mail;
    private final AppProperties properties;

    @Override
    @Async
    public void guiLienKet(String email) {
        matKhau.taoToken(email).ifPresent(y -> {
            var thu = new SimpleMailMessage();
            thu.setFrom(properties.emailGui());
            thu.setTo(y.email());
            thu.setSubject("Đặt lại mật khẩu");
            // Token nằm sau dấu # nên không bị gửi lên máy chủ hay ghi vào nhật ký truy cập
            thu.setText("""
                    Chào %s,

                    Mở liên kết sau để đặt lại mật khẩu. Liên kết có hạn %d phút và chỉ dùng được một lần:

                    %s/dat-lai-mat-khau#token=%s

                    Nếu bạn không yêu cầu, hãy bỏ qua thư này. Mật khẩu của bạn không thay đổi.
                    """.formatted(y.hoTen(), properties.hanDatLaiMatKhau().toMinutes(), properties.diaChiWeb(),
                    y.token()));
            try {
                mail.send(thu);
            } catch (MailException e) {
                // Không kèm exception: thông báo của máy chủ SMTP thường chứa địa chỉ người nhận
                log.error("Không gửi được email đặt lại mật khẩu maTaiKhoan={} loi={} nguyenNhan={}", y.maTaiKhoan(),
                        e.getClass().getSimpleName(), NestedExceptionUtils.getMostSpecificCause(e).getClass().getName());
            }
        });
    }
}
