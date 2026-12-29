package vn.tiemchung.auth.service;

import java.util.UUID;
import vn.tiemchung.auth.dto.PhienMoi;
import vn.tiemchung.auth.dto.request.DangNhapRequest;
import vn.tiemchung.auth.dto.request.DatLaiMatKhauRequest;
import vn.tiemchung.auth.dto.request.DoiMatKhauRequest;
import vn.tiemchung.auth.dto.response.NguoiDungResponse;
import vn.tiemchung.auth.dto.response.PhienResponse;

/**
 * TK-01. Refresh token mang phiên bản của tài khoản lúc đăng nhập, nên khóa tài khoản, đổi quyền hay
 * đổi mật khẩu cũng làm nó mất hiệu lực. Token không đổi sau mỗi lần làm mới, để nhiều tab mở cùng lúc
 * không làm mất phiên của nhau.
 */
public interface PhienService {

    /** @param tokenCu refresh token trình duyệt đang giữ, hoặc null */
    PhienMoi dangNhap(DangNhapRequest yeuCau, String tokenCu);

    /** @param token refresh token trong cookie, hoặc null */
    PhienResponse lamMoi(String token);

    /** @param token refresh token trong cookie, hoặc null */
    void dangXuat(String token);

    /** Kết thúc mọi phiên của tài khoản rồi mở lại một phiên cho người đang đổi. */
    PhienMoi doiMatKhau(UUID maTaiKhoan, DoiMatKhauRequest yeuCau);

    /**
     * Đặt lại bằng token trong email, và hủy luôn phiên trình duyệt đang giữ: phiên đó có thể của người khác,
     * ví dụ khách dùng nhờ máy của nhân viên. Thất bại thì phiên giữ nguyên.
     *
     * @param refreshToken refresh token trong cookie, hoặc null
     */
    void datLaiMatKhau(DatLaiMatKhauRequest yeuCau, String refreshToken);

    NguoiDungResponse nguoiDung(UUID maTaiKhoan);
}
