package vn.tiemchung.vacxin.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.vacxin.dto.request.SuaVacXinRequest;
import vn.tiemchung.vacxin.dto.request.TaoVacXinRequest;
import vn.tiemchung.vacxin.dto.response.VacXinResponse;
import vn.tiemchung.vacxin.dto.response.VacXinTraCuuResponse;

/** TC-01 và KH-01. Vắc xin không xóa được, chỉ ngừng sử dụng, để không mất lịch sử. */
public interface VacXinService {

    /** Chỉ trả về vắc xin đang dùng. */
    PageResponse<VacXinTraCuuResponse> traCuu(String tuKhoa, UUID maLoai, Pageable trang);

    /**
     * @param maLoai null là mọi loại
     * @param trangThai null là cả đang dùng và ngừng sử dụng
     */
    PageResponse<VacXinResponse> tim(String tuKhoa, UUID maLoai, Boolean trangThai, Pageable trang);

    VacXinResponse xem(UUID ma);

    VacXinResponse tao(TaoVacXinRequest yeuCau);

    /** Bị từ chối nếu người khác đã sửa sau khi form được mở. */
    VacXinResponse sua(UUID ma, SuaVacXinRequest yeuCau);

    VacXinResponse ngungSuDung(UUID ma);

    VacXinResponse suDungLai(UUID ma);

    /**
     * Cho tính năng khác: từ chối, gắn vào ô "maVacXin", khi vắc xin không có hoặc đã ngừng sử dụng.
     * Phải gọi trong transaction ghi dữ liệu: vắc xin không bị ngừng cho đến khi transaction đó kết thúc.
     */
    void kiemTraDangDung(UUID ma);
}
