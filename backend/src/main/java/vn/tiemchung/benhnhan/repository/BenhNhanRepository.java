package vn.tiemchung.benhnhan.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.benhnhan.entity.BenhNhan;

public interface BenhNhanRepository extends JpaRepository<BenhNhan, UUID> {

    @Query(value = "select nextval('seq_ma_benh_nhan')", nativeQuery = true)
    long soThuTuMoi();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BenhNhan b where b.maBenhNhan = :ma")
    Optional<BenhNhan> timDeSua(UUID ma);

    /**
     * Giữ đến hết transaction: người tạo sau cùng họ tên và ngày sinh phải chờ, nên thấy được hồ sơ của người trước.
     *
     * @return không có ý nghĩa; có giá trị trả về vì hàm của PostgreSQL trả về void, Hibernate không đọc được
     */
    @Query(value = """
            select count(*) from pg_advisory_xact_lock(
                hashtextextended(unaccent(lower(:ten)) || ' ' || cast(:ngaySinh as date), 0))""", nativeQuery = true)
    long khoaDeDoTrung(String ten, LocalDate ngaySinh);

    /** Cùng ngày sinh và cả họ tên, không phân biệt hoa thường và dấu. */
    @Query("""
            select b from BenhNhan b
            where b.ngaySinh = :ngaySinh
              and cast(function('unaccent', lower(b.tenBenhNhan)) as String)
                  = cast(function('unaccent', lower(:ten)) as String)""")
    Page<BenhNhan> timTrung(String ten, LocalDate ngaySinh, Pageable trang);

    // KH-03: quyền sở hữu (QT-09) nằm trong điều kiện truy vấn, nên không lấy ra được hồ sơ của người khác

    Page<BenhNhan> findByMaTaiKhoan(UUID maTaiKhoan, Pageable trang);

    Optional<BenhNhan> findByMaBenhNhanAndMaTaiKhoan(UUID maBenhNhan, UUID maTaiKhoan);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BenhNhan b where b.maBenhNhan = :ma and b.maTaiKhoan = :maTaiKhoan")
    Optional<BenhNhan> timCuaTaiKhoanDeSua(UUID ma, UUID maTaiKhoan);

    long countByMaTaiKhoan(UUID maTaiKhoan);

    /** Giữ đến hết transaction, để các lần thêm cùng lúc của một tài khoản được đếm lần lượt (Q31). */
    @Query(value = """
            select count(*) from pg_advisory_xact_lock(
                hashtextextended('ho_so_cua ' || cast(:maTaiKhoan as text), 0))""", nativeQuery = true)
    long khoaDeDem(UUID maTaiKhoan);

    /** Như {@link #timTrung}, nhưng chỉ trong các hồ sơ của một tài khoản. */
    @Query("""
            select count(b) > 0 from BenhNhan b
            where b.maTaiKhoan = :maTaiKhoan
              and b.ngaySinh = :ngaySinh
              and cast(function('unaccent', lower(b.tenBenhNhan)) as String)
                  = cast(function('unaccent', lower(:ten)) as String)""")
    boolean coTrungTrongTaiKhoan(UUID maTaiKhoan, String ten, LocalDate ngaySinh);

    /**
     * Tìm trong họ tên (không phân biệt hoa thường và dấu), mã và điện thoại.
     *
     * @param mauTen mẫu LIKE viết thường, thoát bằng dấu !; mauMa cũng vậy
     * @param maDayDu mã viết đủ số 0, khi người dùng gõ tắt như BN123; rỗng là không có
     * @param mauSdt mẫu theo dạng số đã lưu; rỗng là không tìm theo điện thoại
     */
    @Query("""
            select b from BenhNhan b
            where cast(function('unaccent', lower(b.tenBenhNhan)) as String)
                    like cast(function('unaccent', :mauTen) as String) escape '!'
               or lower(b.maHienThi) like :mauMa escape '!'
               or b.maHienThi = :maDayDu
               or b.sdt like :mauSdt""")
    Page<BenhNhan> tim(String mauTen, String mauMa, String maDayDu, String mauSdt, Pageable trang);
}
