package vn.tiemchung.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.tiemchung.common.config.RequestIdFilter;

/** Gắn mã người dùng vào log. Không phải bean, vì Spring Boot sẽ đăng ký thêm lần nữa ngoài chuỗi bảo mật. */
class NguoiDungMdcFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var xacThuc = SecurityContextHolder.getContext().getAuthentication();
        if (xacThuc != null && xacThuc.getPrincipal() instanceof CurrentUser user) {
            MDC.put(RequestIdFilter.MDC_NGUOI_DUNG, user.maTaiKhoan().toString());
        }
        chain.doFilter(request, response);
    }
}
