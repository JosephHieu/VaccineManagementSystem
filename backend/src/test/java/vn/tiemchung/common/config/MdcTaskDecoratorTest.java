package vn.tiemchung.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class MdcTaskDecoratorTest {

    @AfterEach
    void donMdc() {
        MDC.clear();
    }

    @Test
    void chuyenMdcSangLuongKhacRoiDon() throws Exception {
        MDC.put(RequestIdFilter.MDC_KEY, "r1");
        var thay = new String[1];
        Runnable tacVu = new MdcTaskDecorator().decorate(() -> thay[0] = MDC.get(RequestIdFilter.MDC_KEY));
        try (var luong = Executors.newSingleThreadExecutor()) {
            luong.submit(tacVu).get();
            assertThat(thay[0]).isEqualTo("r1");
            assertThat(luong.submit(() -> MDC.get(RequestIdFilter.MDC_KEY)).get()).isNull();
        }
    }
}
