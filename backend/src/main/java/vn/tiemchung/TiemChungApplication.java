package vn.tiemchung;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;

// Đăng nhập do tính năng auth xử lý, không cần người dùng mặc định của Spring Security
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
@EnableAsync
public class TiemChungApplication {

    public static void main(String[] args) {
        SpringApplication.run(TiemChungApplication.class, args);
    }
}
