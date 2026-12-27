package vn.tiemchung.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import org.slf4j.MDC;
import vn.tiemchung.common.config.RequestIdFilter;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success, String code, String message, T data, List<FieldError> errors, String requestId,
        Instant timestamp) {

    public record FieldError(String field, String message) {
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", null, data, null, MDC.get(RequestIdFilter.MDC_KEY), Instant.now());
    }

    public static ApiResponse<Void> message(String message) {
        return new ApiResponse<>(true, "OK", message, null, null, MDC.get(RequestIdFilter.MDC_KEY), Instant.now());
    }

    /** @param errors lỗi theo ô nhập, hoặc null */
    public static ApiResponse<Void> error(String code, String message, List<FieldError> errors) {
        return new ApiResponse<>(false, code, message, null, errors, MDC.get(RequestIdFilter.MDC_KEY), Instant.now());
    }
}
