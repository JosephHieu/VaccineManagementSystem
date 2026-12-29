package vn.tiemchung.kho.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.kho.dto.TinhTrangLo;
import vn.tiemchung.kho.dto.request.DieuChinhTonRequest;
import vn.tiemchung.kho.dto.request.NhapLoRequest;
import vn.tiemchung.kho.dto.request.SuaLoRequest;
import vn.tiemchung.kho.dto.response.DieuChinhTonResponse;
import vn.tiemchung.kho.dto.response.LoVacXinResponse;

/** KHO-02, và phần danh sách lô của KHO-01. */
public interface LoVacXinService {

    /** @param tinhTrang null là mọi lô */
    PageResponse<LoVacXinResponse> tim(TinhTrangLo tinhTrang, Pageable trang);

    LoVacXinResponse xem(UUID ma);

    /** Từ chối lô đã hết hạn, ngày nhận ở tương lai, vắc xin đã ngừng sử dụng, và đợt giao đã nhập (Q17, Q19). */
    LoVacXinResponse nhap(NhapLoRequest yeuCau);

    /** Không đổi số lượng và vắc xin. Lô đã hết hạn vẫn sửa được, để còn chữa thông tin sai. */
    LoVacXinResponse sua(UUID ma, SuaLoRequest yeuCau);

    /**
     * Sửa số lượng bằng tay và ghi lịch sử (Q16). Bị từ chối nếu tồn đã đổi so với số người dùng đang thấy.
     *
     * @param maNguoi người thực hiện
     */
    LoVacXinResponse dieuChinhTon(UUID ma, DieuChinhTonRequest yeuCau, UUID maNguoi);

    /** Lần mới nhất đứng trước. */
    PageResponse<DieuChinhTonResponse> lichSuDieuChinh(UUID ma, Pageable trang);
}
