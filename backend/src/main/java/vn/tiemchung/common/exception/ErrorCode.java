package vn.tiemchung.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Dữ liệu chưa hợp lệ"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Bạn chưa đăng nhập"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy nội dung yêu cầu"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Hệ thống gặp lỗi. Hãy thử lại sau"),

    SAI_THONG_TIN_DANG_NHAP(HttpStatus.UNAUTHORIZED, "Tên đăng nhập hoặc mật khẩu không đúng"),
    DANG_NHAP_SAI_QUA_NHIEU(HttpStatus.TOO_MANY_REQUESTS,
            "Đăng nhập sai quá nhiều lần. Hãy thử lại sau 15 phút hoặc đặt lại mật khẩu"),
    YEU_CAU_DAT_LAI_QUA_NHIEU(HttpStatus.TOO_MANY_REQUESTS,
            "Email này đã được yêu cầu quá nhiều lần. Hãy dùng liên kết mới nhất trong hộp thư hoặc thử lại sau 1 giờ"),
    PHIEN_HET_HAN(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập đã hết hạn"),
    LIEN_KET_DAT_LAI_KHONG_HOP_LE(HttpStatus.BAD_REQUEST,
            "Liên kết không hợp lệ hoặc đã hết hạn. Hãy yêu cầu liên kết mới"),
    MAT_KHAU_HIEN_TAI_SAI(HttpStatus.BAD_REQUEST, "Mật khẩu hiện tại chưa đúng"),
    MAT_KHAU_QUA_NGAN(HttpStatus.BAD_REQUEST, "Mật khẩu phải có ít nhất 8 ký tự"),
    MAT_KHAU_QUA_DAI(HttpStatus.BAD_REQUEST, "Mật khẩu quá dài"),
    MAT_KHAU_MOI_TRUNG_CU(HttpStatus.BAD_REQUEST, "Mật khẩu mới phải khác mật khẩu hiện tại"),

    TAI_KHOAN_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"),
    TEN_DANG_NHAP_DA_DUNG(HttpStatus.CONFLICT, "Tên đăng nhập đã được sử dụng"),
    EMAIL_DA_DUNG(HttpStatus.CONFLICT, "Email đã được sử dụng"),
    PHAI_CON_QUAN_TRI_VIEN(HttpStatus.CONFLICT, "Phải còn ít nhất một quản trị viên đang hoạt động");

    private final HttpStatus status;
    private final String message;
}
