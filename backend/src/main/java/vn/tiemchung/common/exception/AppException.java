package vn.tiemchung.common.exception;

import lombok.Getter;

/** Yêu cầu bị từ chối, kèm thông báo hiển thị được cho người dùng. */
@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String field;

    public AppException(ErrorCode errorCode) {
        this(errorCode, null);
    }

    /** @param field ô nhập gây lỗi, hoặc null nếu lỗi không thuộc ô nào */
    public AppException(ErrorCode errorCode, String field) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.field = field;
    }
}
