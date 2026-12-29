package vn.tiemchung.kho.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.kho.dto.request.SuaNhaCungCapRequest;
import vn.tiemchung.kho.dto.request.TaoNhaCungCapRequest;
import vn.tiemchung.kho.dto.response.NhaCungCapResponse;

/** Nhà cung cấp vắc xin, dùng khi nhập lô (KHO-02). */
public interface NhaCungCapService {

    PageResponse<NhaCungCapResponse> tim(String tuKhoa, Pageable trang);

    NhaCungCapResponse xem(UUID ma);

    NhaCungCapResponse tao(TaoNhaCungCapRequest yeuCau);

    /** Bị từ chối nếu người khác đã sửa sau khi form được mở. */
    NhaCungCapResponse sua(UUID ma, SuaNhaCungCapRequest yeuCau);
}
