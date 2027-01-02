package vn.tiemchung.benhnhan.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.benhnhan.dto.request.SuaLienHeRequest;
import vn.tiemchung.benhnhan.dto.request.ThemHoSoRequest;
import vn.tiemchung.benhnhan.dto.response.HoSoResponse;
import vn.tiemchung.common.dto.PageResponse;

/**
 * KH-03: hồ sơ của khách hàng và người mình giám hộ.
 *
 * <p>QT-09: {@code maTaiKhoan} luôn là người đang đăng nhập. Hồ sơ không thuộc tài khoản này được trả lời y như không
 * tồn tại, để người dò mã không biết mã nào có thật.
 */
public interface HoSoService {

    PageResponse<HoSoResponse> danhSach(UUID maTaiKhoan, Pageable trang);

    HoSoResponse xem(UUID maTaiKhoan, UUID ma);

    /**
     * Cho việc đăng ký tiêm: như {@link #xem}, và khóa dòng đến hết transaction của người gọi, để ngày sinh và tài
     * khoản được gắn không đổi giữa chừng.
     */
    HoSoResponse khoaDeDangKy(UUID maTaiKhoan, UUID ma);

    /**
     * Chỉ cảnh báo trùng với hồ sơ trong cùng tài khoản. Trùng với hồ sơ khác thì vẫn tạo và không báo, vì báo là cho
     * biết một người có hồ sơ ở trung tâm; nhân viên y tế đối chiếu sau (Q30).
     */
    HoSoResponse them(UUID maTaiKhoan, ThemHoSoRequest yeuCau);

    /** Bị từ chối nếu người khác đã sửa sau khi form được mở. */
    HoSoResponse suaLienHe(UUID maTaiKhoan, UUID ma, SuaLienHeRequest yeuCau);
}
