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
            "Loại này đang có vắc xin nên không xóa được. Hãy chuyển các vắc xin đó sang loại khác trước"),
    VAC_XIN_NGUNG_SU_DUNG(HttpStatus.BAD_REQUEST, "Vắc xin này không còn được sử dụng. Hãy chọn vắc xin khác"),

    NHA_CUNG_CAP_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy nhà cung cấp"),
    NHA_CUNG_CAP_CHUA_DUNG(HttpStatus.BAD_REQUEST, "Không có nhà cung cấp này. Hãy chọn lại"),
    TEN_NHA_CUNG_CAP_DA_DUNG(HttpStatus.CONFLICT, "Đã có nhà cung cấp tên này"),
    LO_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy lô vắc xin"),
    LO_DA_NHAP(HttpStatus.CONFLICT,
            "Lô này của cùng nhà cung cấp đã được nhập với cùng ngày nhận. Hãy kiểm tra lại số lô và ngày nhận"),
    LO_DA_HET_HAN(HttpStatus.BAD_REQUEST, "Lô đã hết hạn nên không nhập được. Hãy kiểm tra lại hạn sử dụng"),
    HAN_TRUOC_NGAY_NHAN(HttpStatus.BAD_REQUEST, "Hạn sử dụng không được trước ngày nhận"),
    HAN_QUA_XA(HttpStatus.BAD_REQUEST, "Hạn sử dụng không được quá 10 năm sau ngày nhận. Hãy kiểm tra lại năm"),
    NGAY_NHAN_TUONG_LAI(HttpStatus.BAD_REQUEST, "Ngày nhận không được sau hôm nay"),
    NGAY_NHAN_QUA_XA(HttpStatus.BAD_REQUEST, "Ngày nhận không được quá 10 năm trước. Hãy kiểm tra lại năm"),
    SO_LUONG_KHONG_DOI(HttpStatus.BAD_REQUEST, "Số lượng mới đang bằng số lượng hiện tại"),
    PHIEU_XUAT_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu xuất"),
    KHONG_DU_TON(HttpStatus.CONFLICT, "Lô này không còn đủ số liều. Hãy xem lại số liều đang có"),
    LO_HET_HAN_KHONG_CHUYEN(HttpStatus.BAD_REQUEST,
            "Lô đã hết hạn nên không chuyển đi được. Chỉ được hủy hoặc trả nhà cung cấp"),
    THIEU_NOI_NHAN(HttpStatus.BAD_REQUEST, "Khi chuyển đi phải ghi nơi nhận"),
    THIEU_GHI_CHU(HttpStatus.BAD_REQUEST, "Khi hủy phải ghi rõ vì sao hủy"),
    PHIEU_DA_LAP(HttpStatus.CONFLICT, "Phiếu này đã được lập ở lần gửi trước. Hãy xem lịch sử xuất"),

    BENH_NHAN_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy bệnh nhân"),
    HO_SO_CO_THE_TRUNG(HttpStatus.CONFLICT,
            "Đã có hồ sơ cùng họ tên và ngày sinh. Hãy xem lại trước khi tạo hồ sơ mới"),
    HO_SO_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ này trong tài khoản của bạn"),
    DA_DU_HO_SO(HttpStatus.CONFLICT,
            "Tài khoản của bạn đã có đủ số hồ sơ được tự thêm. Hãy liên hệ trung tâm để thêm hồ sơ"),
    NGAY_SINH_CHUA_DUNG(HttpStatus.BAD_REQUEST, "Ngày sinh không được sau hôm nay hay quá 150 năm trước"),
    THIEU_NGUOI_GIAM_HO(HttpStatus.BAD_REQUEST, "Bệnh nhân dưới 18 tuổi phải có người giám hộ"),
    TAI_KHOAN_KHACH_CHUA_DUNG(HttpStatus.BAD_REQUEST,
            "Không có tài khoản khách hàng nào đang hoạt động với thông tin này. Hãy kiểm tra lại"),

    LICH_TIEM_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy đợt tiêm"),
    LICH_TIEM_DA_HUY(HttpStatus.CONFLICT, "Đợt tiêm này đã bị hủy nên không thay đổi được nữa"),
    LICH_TIEM_DA_BAT_DAU(HttpStatus.CONFLICT, "Đợt tiêm này đã bắt đầu nên không sửa hay hủy được nữa"),
    LICH_TIEM_DA_CO_DANG_KY(HttpStatus.CONFLICT,
            "Đã có người đăng ký nên không đổi được vắc xin, ngày tiêm và độ tuổi. Hãy hủy đợt này rồi tạo đợt mới"),
    SO_LUONG_DUOI_DANG_KY(HttpStatus.CONFLICT, "Số lượng tối đa không được thấp hơn số người đã đăng ký"),
    GIO_KET_THUC_CHUA_DUNG(HttpStatus.BAD_REQUEST, "Giờ kết thúc phải sau giờ bắt đầu"),
    LICH_TIEM_TRONG_QUA_KHU(HttpStatus.BAD_REQUEST, "Đợt tiêm phải bắt đầu sau thời điểm hiện tại"),
    NGAY_TIEM_QUA_XA(HttpStatus.BAD_REQUEST, "Ngày tiêm không được quá 1 năm tới. Hãy kiểm tra lại năm"),
    TUOI_NGOAI_VAC_XIN(HttpStatus.BAD_REQUEST, "Độ tuổi của đợt tiêm không được vượt ra ngoài độ tuổi của vắc xin"),
    NHAN_VIEN_CHUA_DUNG(HttpStatus.BAD_REQUEST,
            "Có người không còn là nhân viên y tế đang hoạt động. Hãy bỏ chọn người đó"),

    DOT_TIEM_HET_CHO(HttpStatus.CONFLICT, "Đợt tiêm này vừa hết chỗ. Hãy chọn đợt khác"),
    DA_DANG_KY_DOT_NAY(HttpStatus.CONFLICT, "Người này đã đăng ký đợt tiêm này rồi. Hãy xem ở Lịch hẹn"),
    HET_HAN_DANG_KY(HttpStatus.CONFLICT,
            "Đợt tiêm này đã hết hạn đăng ký. Chỉ đăng ký được đến hết ngày hôm trước ngày tiêm"),
    CO_LICH_CUNG_VAC_XIN(HttpStatus.CONFLICT,
            "Người này đã có lịch tiêm cùng vắc xin. Hãy xem lại rồi xác nhận nếu vẫn muốn đăng ký"),
    TUOI_KHONG_PHU_HOP(HttpStatus.BAD_REQUEST, "Tuổi của người này vào ngày tiêm không thuộc độ tuổi của đợt tiêm"),
    DANG_KY_KHONG_TON_TAI(HttpStatus.NOT_FOUND, "Không tìm thấy lịch hẹn này trong tài khoản của bạn"),
    HET_HAN_HUY_DANG_KY(HttpStatus.CONFLICT,
            "Chỉ hủy được đến hết ngày hôm trước ngày tiêm. Hãy liên hệ trung tâm nếu không đến được"),
    DANG_KY_DA_HUY(HttpStatus.CONFLICT, "Lịch hẹn này đã được hủy trước đó");

    private final HttpStatus status;
    private final String message;
}
