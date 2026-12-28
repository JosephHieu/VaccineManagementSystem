package vn.tiemchung.vacxin.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.vacxin.dto.request.LuuVacXinRequest;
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

    VacXinResponse tao(LuuVacXinRequest yeuCau);

    VacXinResponse sua(UUID ma, LuuVacXinRequest yeuCau);

    VacXinResponse ngungSuDung(UUID ma);

    VacXinResponse suDungLai(UUID ma);
}
