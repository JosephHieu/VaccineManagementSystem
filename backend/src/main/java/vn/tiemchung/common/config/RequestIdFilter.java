package vn.tiemchung.common.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Gắn mã cho mỗi request để đối chiếu thông báo lỗi với log. Nằm ngoài cùng nên cũng chuyển lỗi xảy ra trong
 * các filter (ví dụ mất database khi kiểm tra token) cho GlobalExceptionHandler, và ghi log mỗi request một dòng
 * khi đã có status cuối cùng.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class RequestIdFilter extends OncePerRequestFilter {

    public static final String MDC_KEY = "requestId";
    /** Do NguoiDungMdcFilter đặt, xóa ở đây để dòng log cuối của request vẫn có. */
    public static final String MDC_NGUOI_DUNG = "maNguoiDung";

    private final HandlerExceptionResolver resolver;

    // Viết tay vì Lombok không chép @Qualifier sang tham số constructor
    RequestIdFilter(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long batDau = System.nanoTime();
        String requestId = UUID.randomUUID().toString();
        MDC.put(MDC_KEY, requestId);
        response.setHeader("X-Request-Id", requestId);
        try {
            chain.doFilter(request, response);
        } catch (RuntimeException e) {
            if (response.isCommitted() || resolver.resolveException(request, response, null, e) == null) {
                throw e;
            }
        } finally {
            // Không ghi query string: từ khóa tìm kiếm có thể là email hay số điện thoại
            log.info("{} {} status={} thoiGianMs={}", request.getMethod(), request.getRequestURI(),
                    response.getStatus(), (System.nanoTime() - batDau) / 1_000_000);
            MDC.remove(MDC_NGUOI_DUNG);
            MDC.remove(MDC_KEY);
        }
    }
}
