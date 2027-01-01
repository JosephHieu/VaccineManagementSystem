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
