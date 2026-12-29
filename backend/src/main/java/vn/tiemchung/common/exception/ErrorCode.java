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
    DU_LIEU_DA_THAY_DOI(HttpStatus.CONFLICT,
            "Thông tin này vừa được người khác sửa. Hãy tải lại trang để xem bản mới rồi sửa lại"),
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
    CHI_DANH_CHO_NHAN_VIEN(HttpStatus.BAD_REQUEST, "Chỉ nhập cho tài khoản nhân viên. Hãy bỏ trống hoặc chọn thêm quyền"),
    PHAI_CON_QUAN_TRI_VIEN(HttpStatus.CONFLICT, "Phải còn ít nhất một quản trị viên đang hoạt động"),

    VAC_XIN_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy vắc xin"),
    VAC_XIN_DA_CO(HttpStatus.CONFLICT, "Đã có vắc xin cùng tên và hàm lượng"),
    TUOI_TOI_DA_CHUA_DUNG(HttpStatus.BAD_REQUEST, "Tuổi tối đa không được nhỏ hơn tuổi tối thiểu"),
    LOAI_VAC_XIN_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy loại vắc xin"),
    LOAI_VAC_XIN_CHUA_DUNG(HttpStatus.BAD_REQUEST, "Loại vắc xin này không còn. Hãy chọn loại khác"),
    TEN_LOAI_VAC_XIN_DA_DUNG(HttpStatus.CONFLICT, "Đã có loại vắc xin tên này"),
    LOAI_VAC_XIN_DANG_DUNG(HttpStatus.CONFLICT,
            "Loại này đang có vắc xin nên không xóa được. Hãy chuyển các vắc xin đó sang loại khác trước");

    private final HttpStatus status;
    private final String message;
}
