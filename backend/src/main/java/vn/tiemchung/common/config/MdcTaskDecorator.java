package vn.tiemchung.common.config;

import java.util.Map;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

/** Để log trong tác vụ @Async vẫn có mã của request đã gọi nó. Spring Boot tự gắn bean này vào executor. */
@Component
class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable tacVu) {
        Map<String, String> mdc = MDC.getCopyOfContextMap();
        return () -> {
            if (mdc != null) {
                MDC.setContextMap(mdc);
            }
            try {
                tacVu.run();
            } finally {
                // Luồng được dùng lại cho request khác
                MDC.clear();
            }
        };
    }
}
