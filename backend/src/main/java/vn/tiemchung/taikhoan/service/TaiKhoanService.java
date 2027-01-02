package vn.tiemchung.taikhoan.service;

import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.taikhoan.dto.NguoiNhanThu;
import vn.tiemchung.taikhoan.dto.request.SuaTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.request.TaoKhachHangRequest;
import vn.tiemchung.taikhoan.dto.request.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.response.MatKhauTamResponse;
import vn.tiemchung.taikhoan.dto.response.NhanVienResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanChiTietResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanResponse;

/** TK-03 và TK-04. */
public interface TaiKhoanService {

    PageResponse<TaiKhoanResponse> tim(String tuKhoa, Pageable trang);

    PageResponse<TaiKhoanResponse> timKhachHang(String tuKhoa, Pageable trang);

    TaiKhoanChiTietResponse xem(UUID ma);

    MatKhauTamResponse tao(TaoTaiKhoanRequest yeuCau);

    MatKhauTamResponse taoKhachHang(TaoKhachHangRequest yeuCau);

    /** @return false nếu hệ thống đã có Admin nên không tạo gì */
    boolean taoAdminDauTien(String tenDangNhap, String email, String matKhau);

    /** Bị từ chối nếu người khác đã sửa sau khi form được mở. */
    TaiKhoanChiTietResponse sua(UUID ma, SuaTaiKhoanRequest yeuCau);

    TaiKhoanChiTietResponse khoa(UUID ma);

    TaiKhoanChiTietResponse moKhoa(UUID ma);

    MatKhauTamResponse capMatKhauTam(UUID ma);

    MatKhauTamResponse capMatKhauTamChoKhach(UUID ma);

    /**
     * Tài khoản có quyền khách hàng, kể cả nhân viên cũng là khách.
     *
     * @param dinhDanh đúng tên đăng nhập hoặc email
     */
    TaiKhoanKhachResponse timKhachHoatDong(String dinhDanh);

    /** Từ chối nếu không phải tài khoản khách hàng đang hoạt động. */
    void kiemTraKhachHoatDong(UUID ma);

    /** Kể cả khi tài khoản đã bị khóa. */
    TaiKhoanKhachResponse tomTat(UUID ma);

    /** Địa chỉ hiện tại để gửi email, kể cả khi tài khoản đã bị khóa. */
    NguoiNhanThu nguoiNhanThu(UUID ma);

    /** Người có quyền nhân viên y tế và đang hoạt động, xếp theo tên. */
    PageResponse<NhanVienResponse> nhanVienYTe(Pageable trang);

    /** Từ chối, gắn vào ô "maNhanVien", nếu có người không phải nhân viên y tế đang hoạt động. */
    void kiemTraNhanVienYTe(Set<UUID> cacMaNhanVien);
}
