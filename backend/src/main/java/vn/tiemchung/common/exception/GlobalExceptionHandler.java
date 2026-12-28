package vn.tiemchung.common.exception;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.ApiResponse.FieldError;

/** Nơi duy nhất tạo response lỗi, kể cả lỗi 401/403 do SecurityConfig chuyển đến. */
@RestControllerAdvice
@Slf4j
class GlobalExceptionHandler {

    @ExceptionHandler
    ResponseEntity<ApiResponse<Void>> app(AppException e) {
        ErrorCode ma = e.getErrorCode();
        if (ma.getStatus() == HttpStatus.CONFLICT || ma.getStatus() == HttpStatus.TOO_MANY_REQUESTS
                || ma == ErrorCode.SAI_THONG_TIN_DANG_NHAP) {
            log.warn("Từ chối yêu cầu code={}", ma);
        } else {
            log.debug("Từ chối yêu cầu code={}", ma);
        }
        return response(ma, e.getField() == null ? null : List.of(new FieldError(e.getField(), ma.getMessage())));
    }

    @ExceptionHandler
    ResponseEntity<ApiResponse<Void>> invalidBody(MethodArgumentNotValidException e) {
        Map<String, FieldError> loi = new LinkedHashMap<>();
        e.getFieldErrors().forEach(f ->
                loi.putIfAbsent(f.getField(), new FieldError(f.getField(), f.getDefaultMessage())));
        return response(ErrorCode.VALIDATION_ERROR, List.copyOf(loi.values()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiResponse<Void>> unreadable() {
        return response(ErrorCode.VALIDATION_ERROR, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiResponse<Void>> unauthenticated() {
        return response(ErrorCode.UNAUTHORIZED, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> forbidden() {
        return response(ErrorCode.FORBIDDEN, null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiResponse<Void>> notFound() {
        return response(ErrorCode.NOT_FOUND, null);
    }

    @ExceptionHandler
    ResponseEntity<ApiResponse<Void>> unexpected(Exception e) {
        // Lỗi của Spring MVC như sai phương thức (405) hay sai Content-Type (415): giữ nguyên status
        if (e instanceof ErrorResponse loi && loi.getStatusCode().is4xxClientError()) {
            return response(loi.getStatusCode(), ErrorCode.VALIDATION_ERROR, null);
        }
        log.error("Lỗi không lường trước", e);
        return response(ErrorCode.INTERNAL_ERROR, null);
    }

    private static ResponseEntity<ApiResponse<Void>> response(ErrorCode ma, List<FieldError> errors) {
        return response(ma.getStatus(), ma, errors);
    }

    private static ResponseEntity<ApiResponse<Void>> response(HttpStatusCode status, ErrorCode ma, List<FieldError> errors) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(ApiResponse.error(ma.name(), ma.getMessage(), errors));
    }
}
