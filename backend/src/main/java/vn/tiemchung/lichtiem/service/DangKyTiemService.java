package vn.tiemchung.lichtiem.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.lichtiem.dto.NhomLichHen;
import vn.tiemchung.lichtiem.dto.request.DangKyTiemRequest;
import vn.tiemchung.lichtiem.dto.request.DoiTrangThaiDangKyRequest;
import vn.tiemchung.lichtiem.dto.response.DotTiemResponse;
import vn.tiemchung.lichtiem.dto.response.HoSoDangKyResponse;
import vn.tiemchung.lichtiem.dto.response.LichHenResponse;

/**
 * KH-02. Mọi ngày giờ theo giờ Việt Nam.
 *
 * <p>QT-09: {@code maTaiKhoan} luôn là người đang đăng nhập. Hồ sơ và lịch hẹn của người khác được trả lời y như không
 * tồn tại.
 */
public interface DangKyTiemService {

    /**
     * Các đợt còn nhận đăng ký, kể cả đã hết chỗ; gần nhất đứng trước.
     *
     * @param maVacXin null là mọi vắc xin
     */
    PageResponse<DotTiemResponse> dotSapToi(UUID maVacXin, Pageable trang);

    /** Kể cả đợt đã hủy hay hết hạn, để liên kết cũ vẫn nói rõ được tình trạng. */
    DotTiemResponse xemDot(UUID maLichTiem);

    /** Mọi hồ sơ của tài khoản, kèm lý do nếu không đăng ký được đợt này. */
    PageResponse<HoSoDangKyResponse> hoSoChoDot(UUID maTaiKhoan, UUID maLichTiem, Pageable trang);

    /**
     * Giữ một chỗ rồi gửi email sau khi lưu xong; email lỗi không làm mất đăng ký (QT-10).
     *
     * <p>Từ chối khi hết chỗ (QT-01), đã đăng ký đợt này (QT-02), sai độ tuổi (QT-05), hết hạn (Q41), và khi có lịch
     * khác cùng vắc xin mà chưa xác nhận (Q42).
     */
    LichHenResponse dangKy(UUID maTaiKhoan, DangKyTiemRequest yeuCau);

    /** Khách chỉ được hủy, và chỉ đến hết ngày hôm trước ngày tiêm (Q41). Chỗ trống trả lại cho đợt. */
    LichHenResponse doiTrangThai(UUID maTaiKhoan, UUID maDangKy, DoiTrangThaiDangKyRequest yeuCau);

    PageResponse<LichHenResponse> lichHen(UUID maTaiKhoan, NhomLichHen nhom, Pageable trang);
}
