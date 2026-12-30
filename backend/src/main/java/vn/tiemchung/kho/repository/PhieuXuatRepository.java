package vn.tiemchung.kho.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.kho.dto.LyDoXuat;
import vn.tiemchung.kho.dto.response.PhieuXuatResponse;
import vn.tiemchung.kho.entity.PhieuXuat;

public interface PhieuXuatRepository extends JpaRepository<PhieuXuat, UUID> {

    @Query(value = "select nextval('seq_so_phieu_xuat')", nativeQuery = true)
    long soTiepTheo();

    /**
     * Phiếu mới nhất đứng trước.
     *
     * @param mau tìm trong số phiếu, tên vắc xin, số lô và nơi nhận; xem
     *         {@link vn.tiemchung.common.util.TimKiem#mauChua}
     * @param lyDo null là mọi lý do
     */
    @Query(value = CHON + LOC + " order by p.ngayXuat desc, p.maPhieuXuat",
            countQuery = """
            select count(p) from PhieuXuat p join LoVacXin l on l.maLo = p.maLo
            join VacXin v on v.maVacXin = l.maVacXin
            """ + LOC)
    Page<PhieuXuatResponse> tim(String mau, LyDoXuat lyDo, Pageable trang);

    @Query(CHON + " where p.maYeuCau = :maYeuCau")
    Optional<PhieuXuatResponse> timTheoYeuCau(UUID maYeuCau);

    String CHON = """
            select new vn.tiemchung.kho.dto.response.PhieuXuatResponse(
                p.maPhieuXuat, p.soPhieu, l.maLo, l.soLo, v.maHienThi, v.tenVacXin, p.soLuong,
                p.lyDo, p.noiNhan, p.ghiChu, t.hoTen, p.ngayXuat)
            from PhieuXuat p join LoVacXin l on l.maLo = p.maLo join VacXin v on v.maVacXin = l.maVacXin
            join TaiKhoan t on t.maTaiKhoan = p.maTaiKhoan
            """;

    String LOC = """
            where (lower(p.soPhieu) like :mau escape '!'
                or lower(l.soLo) like :mau escape '!'
                or cast(function('unaccent', lower(v.tenVacXin)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!'
                or cast(function('unaccent', lower(p.noiNhan)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!')
              and (:lyDo is null or p.lyDo = :lyDo)""";
}
