package vn.tiemchung.kho.service;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.kho.dto.response.TonKhoResponse;

/** KHO-01 */
public interface TonKhoService {

    /**
     * @param tuKhoa tìm trong mã, tên, bệnh phòng ngừa và số lô
     * @param maLoai null là mọi loại
     * @param nuocSanXuat giữ lại vắc xin có ít nhất một lô từ nước này; rỗng là mọi nước
     * @param tuoiThang giữ lại vắc xin tiêm được ở tuổi này; null là mọi độ tuổi
     */
    PageResponse<TonKhoResponse> tim(String tuKhoa, UUID maLoai, String nuocSanXuat, Integer tuoiThang,
            Pageable trang);

    /** Các nước đã từng nhập, theo bảng chữ cái. */
    PageResponse<String> nuocSanXuat(Pageable trang);

    /** Cho tính năng khác: tổng số liều đang có của các lô còn dùng được trong ngày này. */
    long soLieuConHanDen(UUID maVacXin, LocalDate ngay);
}
