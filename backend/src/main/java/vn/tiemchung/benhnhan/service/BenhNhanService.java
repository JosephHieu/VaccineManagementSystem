package vn.tiemchung.benhnhan.service;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.benhnhan.dto.request.GanTaiKhoanRequest;
import vn.tiemchung.benhnhan.dto.request.SuaBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.request.TaoBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.response.BenhNhanChiTietResponse;
import vn.tiemchung.benhnhan.dto.response.BenhNhanResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;

/** YT-01 và YT-02. Không kiểm tra quyền sở hữu: chỉ dành cho người được xem mọi hồ sơ (Q24). Khách dùng {@link HoSoService}. */
public interface BenhNhanService {

    /** @param tuKhoa một phần họ tên, mã (gõ tắt BN123 cũng được) hoặc điện thoại */
    PageResponse<BenhNhanResponse> tim(String tuKhoa, Pageable trang);

    /** Các hồ sơ khiến {@link #tao} bị từ chối vì có thể trùng (Q27): cùng cả họ tên và ngày sinh. */
    PageResponse<BenhNhanResponse> timTrung(String tenBenhNhan, LocalDate ngaySinh, Pageable trang);

    BenhNhanChiTietResponse xem(UUID ma);

    /** Đã có hồ sơ cùng họ tên và ngày sinh thì bị từ chối, trừ khi người dùng xác nhận là người khác (Q27). */
    BenhNhanChiTietResponse tao(TaoBenhNhanRequest yeuCau);

    /** Bị từ chối nếu người khác đã sửa sau khi form được mở. */
    BenhNhanChiTietResponse sua(UUID ma, SuaBenhNhanRequest yeuCau);

    /** Gắn, đổi hoặc gỡ tài khoản được xem hồ sơ (Q25). */
    BenhNhanChiTietResponse ganTaiKhoan(UUID ma, GanTaiKhoanRequest yeuCau);

    /** @param dinhDanh đúng tên đăng nhập hoặc email, không tìm gần đúng */
    TaiKhoanKhachResponse timTaiKhoanKhach(String dinhDanh);
}
