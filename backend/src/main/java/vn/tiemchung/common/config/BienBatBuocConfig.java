package vn.tiemchung.common.config;

import java.util.List;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/** Dừng khởi động ở prod khi thiếu biến môi trường, và báo đủ các biến thiếu trong một lần. */
@Configuration
@Profile("prod")
class BienBatBuocConfig {

    static final List<String> BAT_BUOC = List.of("DB_URL", "POSTGRES_USER", "POSTGRES_PASSWORD", "JWT_SECRET",
            "SMTP_HOST", "EMAIL_GUI", "DIA_CHI_WEB");

    /** BeanFactoryPostProcessor chạy trước khi tạo bean, nên chưa kết nối database hay chạy migration. */
    @Bean
    static BeanFactoryPostProcessor kiemTraBienBatBuoc(Environment environment) {
        return beanFactory -> {
            var thieu = BAT_BUOC.stream().filter(b -> !StringUtils.hasText(environment.getProperty(b))).toList();
            if (!thieu.isEmpty()) {
                throw new IllegalStateException("Thiếu biến môi trường: " + String.join(", ", thieu));
            }
        };
    }
}
