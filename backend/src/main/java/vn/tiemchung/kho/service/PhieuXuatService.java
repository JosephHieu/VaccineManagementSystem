package vn.tiemchung.kho.service;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.kho.dto.LyDoXuat;
import vn.tiemchung.kho.dto.request.XuatKhoRequest;
import vn.tiemchung.kho.dto.response.PhieuXuatResponse;
import vn.tiemchung.kho.dto.response.XuatKhoResponse;

/** KHO-03. Chỉ dùng khi vắc xin rời trung tâm, không dùng cho việc tiêm (Q1). */
public interface PhieuXuatService {

    /**
     * Lập phiếu và trừ tồn cùng lúc: hoặc cả hai được lưu, hoặc không gì được lưu. Từ chối khi vượt tồn (QT-03),
     * khi chuyển đi lô đã hết hạn, và khi trả mà nhà cung cấp của lô vừa bị đổi.
     *
     * @param maNguoi người xuất
     */
    XuatKhoResponse xuat(XuatKhoRequest yeuCau, UUID maNguoi);

    /**
     * Phiếu mới nhất đứng trước.
     *
     * @param tuKhoa tìm trong số phiếu, tên vắc xin, số lô và nơi nhận
     * @param lyDo null là mọi lý do
     */
    PageResponse<PhieuXuatResponse> tim(String tuKhoa, LyDoXuat lyDo, Pageable trang);

    /** Để người bị mất phản hồi biết lần gửi trước đã được ghi những gì. */
    PhieuXuatResponse xemTheoYeuCau(UUID maYeuCau);
}
