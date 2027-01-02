package vn.tiemchung.taikhoan.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.taikhoan.dto.response.NhanVienResponse;
import vn.tiemchung.taikhoan.entity.NhanVien;

public interface NhanVienRepository extends JpaRepository<NhanVien, UUID> {

    Optional<NhanVien> findByMaTaiKhoan(UUID maTaiKhoan);

    String LA_NHAN_VIEN_Y_TE = """
            from NhanVien n join TaiKhoan t on t.maTaiKhoan = n.maTaiKhoan
            where t.trangThai = true and exists (select 1 from t.phanQuyen q where q.tenQuyen = Y_TE)""";

    /** Nhân viên y tế đang hoạt động. */
    @Query(value = "select new vn.tiemchung.taikhoan.dto.response.NhanVienResponse(n.maNhanVien, n.tenNhanVien,"
            + " t.tenDangNhap) " + LA_NHAN_VIEN_Y_TE + " order by n.tenNhanVien, t.tenDangNhap",
            countQuery = "select count(n) " + LA_NHAN_VIEN_Y_TE)
    Page<NhanVienResponse> nhanVienYTe(Pageable trang);

    @Query("select count(n) " + LA_NHAN_VIEN_Y_TE + " and n.maNhanVien in :cacMa")
    long demNhanVienYTe(Collection<UUID> cacMa);
}
