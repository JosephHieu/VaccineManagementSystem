package vn.tiemchung.taikhoan.service;

import java.util.Optional;
import java.util.UUID;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;
import vn.tiemchung.taikhoan.dto.YeuCauDatLai;

/** Phần tài khoản mà tính năng auth cần: tra cứu, đổi và đặt lại mật khẩu. */
public interface MatKhauService {

    /** Rỗng khi sai tên, sai mật khẩu hoặc bị khóa; không cho biết lý do nào (TK-01). */
    Optional<TaiKhoanDangNhap> xacThuc(String tenDangNhap, String matKhau);

    /** Rỗng khi tài khoản bị khóa hoặc phiên bản đã cũ. */
    Optional<TaiKhoanDangNhap> tim(UUID ma, int phienBanPhien);

    /** Rỗng khi không có tài khoản hoặc tài khoản bị khóa. */
    Optional<TaiKhoanDangNhap> tim(UUID ma);

    /** Mọi phiên cũ hết hiệu lực; kết quả mang phiên bản mới để mở lại phiên đang dùng. */
    TaiKhoanDangNhap doiMatKhau(UUID ma, String hienTai, String moi);

    /** Rỗng khi email không thuộc tài khoản nào đang hoạt động. Liên kết cũ mất hiệu lực. */
    Optional<YeuCauDatLai> taoToken(String email);

    void datLai(String tokenGoc, String moi);
}
