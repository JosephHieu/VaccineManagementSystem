package vn.tiemchung.taikhoan.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.taikhoan.entity.TaiKhoan;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, UUID> {

    @Query("select t from TaiKhoan t left join fetch t.phanQuyen where lower(t.tenDangNhap) = :tenDangNhap")
    Optional<TaiKhoan> timTheoTenDangNhap(String tenDangNhap);

    @Query("select t from TaiKhoan t left join fetch t.phanQuyen where t.maTaiKhoan = :ma")
    Optional<TaiKhoan> timKemQuyen(UUID ma);

    /** Tên đăng nhập không chứa @ nên nhiều nhất một dòng khớp. */
    @Query("""
            select t from TaiKhoan t
            where (lower(t.tenDangNhap) = :dinhDanh or lower(t.email) = :dinhDanh) and t.trangThai = true
              and exists (select 1 from t.phanQuyen q where q.tenQuyen = KHACH_HANG)""")
    Optional<TaiKhoan> timKhachHoatDong(String dinhDanh);

    @Query("""
            select count(t) > 0 from TaiKhoan t join t.phanQuyen q
            where t.maTaiKhoan = :ma and t.trangThai = true and q.tenQuyen = KHACH_HANG""")
    boolean laKhachHoatDong(UUID ma);

    @Query("select t.maTaiKhoan from TaiKhoan t where lower(t.email) = :email")
    Optional<UUID> timMaTheoEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TaiKhoan t where t.maTaiKhoan = :ma")
    Optional<TaiKhoan> timDeSua(UUID ma);

    @Query("""
            select count(t) from TaiKhoan t join t.phanQuyen q
            where q.tenQuyen = ADMIN and t.trangThai = true and t.maTaiKhoan <> :tru""")
    long demAdminHoatDongKhac(UUID tru);

    @Query("select count(t) > 0 from TaiKhoan t join t.phanQuyen q where q.tenQuyen = ADMIN")
    boolean daCoAdmin();

    /** @param mau mẫu LIKE viết thường, ký tự đặc biệt đã được thoát bằng dấu ! */
    @Query("""
            select t from TaiKhoan t
            where (lower(t.tenDangNhap) like :mau escape '!'
                or lower(t.hoTen) like :mau escape '!'
                or lower(t.email) like :mau escape '!')
              and (:chiKhachHang = false or (
                    exists (select 1 from t.phanQuyen q where q.tenQuyen = KHACH_HANG)
                    and not exists (select 1 from t.phanQuyen q where q.tenQuyen <> KHACH_HANG)))""")
    Page<TaiKhoan> tim(String mau, boolean chiKhachHang, Pageable trang);
}
