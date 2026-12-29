package vn.tiemchung.vacxin.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.vacxin.dto.request.LuuLoaiVacXinRequest;
import vn.tiemchung.vacxin.dto.response.LoaiVacXinResponse;

/** TC-01, phần loại vắc xin. */
public interface LoaiVacXinService {

    PageResponse<LoaiVacXinResponse> danhSach(Pageable trang);

    LoaiVacXinResponse tao(LuuLoaiVacXinRequest yeuCau);

    LoaiVacXinResponse doiTen(UUID ma, LuuLoaiVacXinRequest yeuCau);

    /** Bị từ chối khi còn vắc xin thuộc loại này, kể cả vắc xin đã ngừng sử dụng. */
    void xoa(UUID ma);
}
