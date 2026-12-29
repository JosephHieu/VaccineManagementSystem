package vn.tiemchung.vacxin.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.vacxin.entity.VacXin;

public interface VacXinRepository extends JpaRepository<VacXin, UUID> {

    @Query(value = "select nextval('seq_ma_vac_xin')", nativeQuery = true)
    long soThuTuMoi();

    @Query("select v from VacXin v join fetch v.loaiVacXin where v.maVacXin = :ma")
    Optional<VacXin> timKemLoai(UUID ma);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VacXin v where v.maVacXin = :ma")
    Optional<VacXin> timDeSua(UUID ma);

    /** Khóa chia sẻ: nhiều người cùng giữ được, nhưng {@link #timDeSua} phải chờ. */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select v from VacXin v where v.maVacXin = :ma")
    Optional<VacXin> timDeDung(UUID ma);

    /**
     * Tìm trong mã, tên và bệnh phòng ngừa, không phân biệt hoa thường và dấu.
     *
     * @param mau xem {@link vn.tiemchung.common.util.TimKiem#mauChua}
     * @param maLoai null là mọi loại
     * @param trangThai null là cả đang dùng và ngừng sử dụng
     */
    @EntityGraph(attributePaths = "loaiVacXin")
    @Query("""
            select v from VacXin v
            where (lower(v.maHienThi) like :mau escape '!'
                or cast(function('unaccent', lower(v.tenVacXin)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!'
                or cast(function('unaccent', lower(v.phongNguaBenh)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!')
              and (:maLoai is null or v.loaiVacXin.maLoaiVacXin = :maLoai)
              and (:trangThai is null or v.trangThai = :trangThai)""")
    Page<VacXin> tim(String mau, UUID maLoai, Boolean trangThai, Pageable trang);
}
