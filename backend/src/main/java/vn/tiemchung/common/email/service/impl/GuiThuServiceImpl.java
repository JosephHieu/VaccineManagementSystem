package vn.tiemchung.common.email.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.email.service.GuiThuService;

@Service
@RequiredArgsConstructor
@Slf4j
class GuiThuServiceImpl implements GuiThuService {

    private final JavaMailSender mail;
    private final AppProperties properties;

    @Override
    public boolean gui(UUID maTaiKhoan, String email, String tieuDe, String noiDung) {
        var thu = new SimpleMailMessage();
        thu.setFrom(properties.emailGui());
        thu.setTo(email);
        thu.setSubject(tieuDe);
        thu.setText(noiDung);
        try {
            mail.send(thu);
            return true;
        } catch (MailException e) {
            // Không kèm exception: thông báo của máy chủ SMTP thường chứa địa chỉ người nhận
            log.error("Không gửi được email tieuDe=\"{}\" maTaiKhoan={} loi={} nguyenNhan={}", tieuDe, maTaiKhoan,
                    e.getClass().getSimpleName(), NestedExceptionUtils.getMostSpecificCause(e).getClass().getName());
            return false;
        }
    }
}
