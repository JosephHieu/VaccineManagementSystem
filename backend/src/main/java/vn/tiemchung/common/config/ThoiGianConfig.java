package vn.tiemchung.common.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ThoiGianConfig {

    /** "Hôm nay" luôn theo giờ Việt Nam, dù máy chủ đặt ở múi giờ nào. */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Ho_Chi_Minh"));
    }
}
