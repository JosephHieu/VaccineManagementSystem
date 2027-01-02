package vn.tiemchung.lichtiem.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.lichtiem.dto.NhomLich;
import vn.tiemchung.lichtiem.dto.request.CanhBaoRequest;
import vn.tiemchung.lichtiem.dto.request.HuyLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.SuaLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.TaoLichTiemRequest;
import vn.tiemchung.lichtiem.dto.response.CanhBaoResponse;
import vn.tiemchung.lichtiem.dto.response.LichTiemResponse;
import vn.tiemchung.lichtiem.dto.response.NguoiDangKyResponse;

/** LT-01 và LT-02. Mọi ngày giờ theo giờ Việt Nam. */
public interface LichTiemService {

    /**
     * Đợt chưa kết thúc thì gần nhất đứng trước; đã kết thúc và đã hủy thì mới nhất đứng trước.
     *
     * @param tuKhoa tìm trong mã, tên vắc xin và địa điểm
     * @param thieuLieu true: chỉ lấy đợt chưa bắt đầu mà chưa đủ liều (Q37)
     */
    PageResponse<LichTiemResponse> tim(String tuKhoa, NhomLich nhom, boolean thieuLieu, Pageable trang);

    LichTiemResponse xem(UUID ma);

    /** Không từ chối khi thiếu liều hay trùng giờ; hai việc đó chỉ cảnh báo. */
    LichTiemResponse tao(TaoLichTiemRequest yeuCau);

    /**
     * Từ chối khi đợt đã bắt đầu hoặc đã hủy, khi số lượng thấp hơn số đăng ký (QT-11), và khi đã có người đăng ký mà
     * đổi vắc xin, ngày hay độ tuổi (Q35). Đổi giờ hay địa điểm thì gửi email cho người đã đăng ký (Q44).
     *
     * <p>Khóa dòng đợt tiêm trước khi đếm. Việc nhận đăng ký (KH-02) cũng phải khóa dòng đó trước khi đếm chỗ, nếu
     * không thì QT-01 và QT-11 không đúng khi nhiều người cùng thao tác.
     */
    LichTiemResponse sua(UUID ma, SuaLichTiemRequest yeuCau);

    /** Hủy cả các đăng ký trong cùng transaction rồi gửi email báo khách. Không mở lại được (Q36). */
    LichTiemResponse huy(UUID ma, HuyLichTiemRequest yeuCau);

    CanhBaoResponse canhBao(CanhBaoRequest yeuCau);

    /**
     * LT-02
     *
     * @param chuaBao true: chỉ lấy người mà email gần nhất không gửi được (Q43)
     * @param dangGui true: chỉ lấy người mà email gần nhất đang chờ gửi
     */
    PageResponse<NguoiDangKyResponse> nguoiDangKy(UUID ma, boolean chuaBao, boolean dangGui, Pageable trang);
}
