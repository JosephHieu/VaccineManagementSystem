package vn.tiemchung.kho.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.kho.dto.KhoangLo;
import vn.tiemchung.kho.dto.LoKemVacXin;
import vn.tiemchung.kho.dto.VacXinKemTon;
import vn.tiemchung.kho.entity.LoVacXin;

/** Có đọc VacXin để ghép tên và lọc trong một truy vấn; việc ghi vắc xin vẫn thuộc tính năng vacxin. */
public interface LoVacXinRepository extends JpaRepository<LoVacXin, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LoVacXin l where l.maLo = :ma")
    Optional<LoVacXin> timDeSua(UUID ma);

    @Query("""
            select new vn.tiemchung.kho.dto.LoKemVacXin(l, v.maHienThi, v.tenVacXin)
            from LoVacXin l join VacXin v on v.maVacXin = l.maVacXin
            where l.maLo = :ma""")
    Optional<LoKemVacXin> timKemVacXin(UUID ma);

    /** Hết hạn sớm nhất đứng trước. */
    @Query(value = """
            select new vn.tiemchung.kho.dto.LoKemVacXin(l, v.maHienThi, v.tenVacXin)
            from LoVacXin l join VacXin v on v.maVacXin = l.maVacXin
            where l.soLuong between :#{#k.itNhat} and :#{#k.nhieuNhat}
              and l.hanSuDung between :#{#k.tuNgay} and :#{#k.denNgay}
            order by l.hanSuDung, v.tenVacXin, l.soLo, l.maLo""",
            countQuery = """
            select count(l) from LoVacXin l
            where l.soLuong between :#{#k.itNhat} and :#{#k.nhieuNhat}
              and l.hanSuDung between :#{#k.tuNgay} and :#{#k.denNgay}""")
    Page<LoKemVacXin> tim(KhoangLo k, Pageable trang);

    /** Mọi lô của các vắc xin này; lô hết hàng ở cuối. */
    @Query("""
            select new vn.tiemchung.kho.dto.LoKemVacXin(l, v.maHienThi, v.tenVacXin)
            from LoVacXin l join VacXin v on v.maVacXin = l.maVacXin
            where l.maVacXin in :cacMa
            order by case when l.soLuong = 0 then 1 else 0 end, l.hanSuDung, l.ngayNhan, l.soLo, l.maLo""")
    List<LoKemVacXin> cuaCacVacXin(Collection<UUID> cacMa);

    @Query("select coalesce(sum(l.soLuong), 0) from LoVacXin l where l.maVacXin = :maVacXin and l.hanSuDung >= :ngay")
    long soLieuConHanDen(UUID maVacXin, LocalDate ngay);

    /**
     * KHO-01. Vắc xin đã ngừng sử dụng chỉ có mặt khi còn liều.
     *
     * @param mau tìm trong mã, tên, bệnh phòng ngừa và số lô; xem {@link vn.tiemchung.common.util.TimKiem#mauChua}
     * @param maLoai null là mọi loại
     * @param nuoc chữ thường; rỗng là mọi nước
     * @param tuoiThang null là mọi độ tuổi; tính cả hai đầu (D3)
     */
    @Query(value = "select new vn.tiemchung.kho.dto.VacXinKemTon(v, (select coalesce(sum(l.soLuong), 0) from LoVacXin l"
            + " where l.maVacXin = v.maVacXin and l.hanSuDung >= :homNay)) " + LOC_TON_KHO,
            countQuery = "select count(v) " + LOC_TON_KHO)
    Page<VacXinKemTon> tonKho(String mau, UUID maLoai, String nuoc, Integer tuoiThang, LocalDate homNay,
            Pageable trang);

    String LOC_TON_KHO = """
            from VacXin v
            where (lower(v.maHienThi) like :mau escape '!'
                or cast(function('unaccent', lower(v.tenVacXin)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!'
                or cast(function('unaccent', lower(v.phongNguaBenh)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!'
                or exists (select 1 from LoVacXin a
                    where a.maVacXin = v.maVacXin and lower(a.soLo) like :mau escape '!'))
              and (:maLoai is null or v.loaiVacXin.maLoaiVacXin = :maLoai)
              and (:nuoc = '' or exists (select 1 from LoVacXin b
                    where b.maVacXin = v.maVacXin and lower(b.nuocSanXuat) = :nuoc))
              and (:tuoiThang is null or (v.tuoiToiThieuThang <= :tuoiThang
                    and (v.tuoiToiDaThang is null or v.tuoiToiDaThang >= :tuoiThang)))
              and (v.trangThai = true or exists (select 1 from LoVacXin c
                    where c.maVacXin = v.maVacXin and c.soLuong > 0))""";

    /** Mỗi nước một lần, không phân biệt hoa thường. */
    @Query(value = "select min(l.nuocSanXuat) from LoVacXin l group by lower(l.nuocSanXuat) order by lower(l.nuocSanXuat)",
            countQuery = "select count(distinct lower(l.nuocSanXuat)) from LoVacXin l")
    Page<String> cacNuocSanXuat(Pageable trang);
}
