package vn.tiemchung.lichtiem.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.lichtiem.dto.DotKemThongTin;
import vn.tiemchung.lichtiem.dto.LichKemThongTin;
import vn.tiemchung.lichtiem.dto.NhanVienCuaLich;
import vn.tiemchung.lichtiem.dto.TrangThaiLich;
import vn.tiemchung.lichtiem.dto.response.TrungGioResponse;
import vn.tiemchung.lichtiem.entity.LichTiemChung;

/** Có đọc VacXin, LoVacXin, NhanVien để ghép trong một truy vấn; việc ghi vẫn thuộc các tính năng đó. */
public interface LichTiemRepository extends JpaRepository<LichTiemChung, UUID> {

    /** Khóa dòng. Mọi việc dựa vào số đăng ký của đợt đều phải lấy khóa này trước khi đếm (QT-01, QT-11). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LichTiemChung l where l.maLichTiem = :ma")
    Optional<LichTiemChung> timDeSua(UUID ma);

    String SO_LIEU = """
            (select coalesce(sum(k.soLuong), 0) from LoVacXin k
             where k.maVacXin = l.maVacXin and k.hanSuDung >= l.ngayTiem)""";

    String KEM_THONG_TIN = "select new vn.tiemchung.lichtiem.dto.LichKemThongTin(l, v.maHienThi, v.tenVacXin,"
            + " v.trangThai, (select count(d) from ChiTietDkTiem d where d.maLichTiem = l.maLichTiem"
            + " and d.trangThai <> DA_HUY), " + SO_LIEU + ") ";

    @Query(KEM_THONG_TIN + "from LichTiemChung l join VacXin v on v.maVacXin = l.maVacXin where l.maLichTiem = :ma")
    Optional<LichKemThongTin> timKemThongTin(UUID ma);

    /**
     * @param mau tìm trong mã, tên vắc xin và địa điểm; xem {@link vn.tiemchung.common.util.TimKiem#mauChua}
     * @param daKetThuc không dùng đến khi tìm đợt đã hủy
     * @param thieuLieu chỉ lấy đợt chưa bắt đầu mà số lượng tối đa lớn hơn số liều
     */
    @Query(value = KEM_THONG_TIN + LOC, countQuery = "select count(l) " + LOC)
    Page<LichKemThongTin> tim(String mau, TrangThaiLich trangThai, boolean daKetThuc, boolean thieuLieu,
            LocalDate homNay, LocalTime gio, Pageable trang);

    String KEM_CHO_TRONG = """
            select new vn.tiemchung.lichtiem.dto.DotKemThongTin(l, v.tenVacXin, v.phongNguaBenh, v.donGia, v.trangThai,
                (select count(d) from ChiTietDkTiem d where d.maLichTiem = l.maLichTiem and d.trangThai <> DA_HUY))
            from LichTiemChung l join VacXin v on v.maVacXin = l.maVacXin
            """;

    @Query(KEM_CHO_TRONG + "where l.maLichTiem = :ma")
    Optional<DotKemThongTin> timDot(UUID ma);

    /**
     * KH-02: đợt khách còn đăng ký được, kể cả đã hết chỗ; gần nhất đứng trước.
     *
     * @param maVacXin null là mọi vắc xin
     */
    @Query(value = KEM_CHO_TRONG + NHAN_DANG_KY + " order by l.ngayTiem, l.gioBatDau, l.maLichTiem",
            countQuery = "select count(l) from LichTiemChung l join VacXin v on v.maVacXin = l.maVacXin "
                    + NHAN_DANG_KY)
    Page<DotKemThongTin> dotNhanDangKy(UUID maVacXin, LocalDate homNay, Pageable trang);

    String NHAN_DANG_KY = """
            where l.trangThai = DANG_MO and v.trangThai = true and l.ngayTiem > :homNay
              and (:maVacXin is null or l.maVacXin = :maVacXin)""";

    String LOC = """
            from LichTiemChung l join VacXin v on v.maVacXin = l.maVacXin
            where (lower(v.maHienThi) like :mau escape '!'
                or cast(function('unaccent', lower(v.tenVacXin)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!'
                or cast(function('unaccent', lower(l.diaDiem)) as String)
                    like cast(function('unaccent', :mau) as String) escape '!')
              and l.trangThai = :trangThai
              and (l.trangThai = DA_HUY
                or (:daKetThuc = false
                    and (l.ngayTiem > :homNay or (l.ngayTiem = :homNay and l.gioKetThuc > :gio)))
                or (:daKetThuc = true
                    and (l.ngayTiem < :homNay or (l.ngayTiem = :homNay and l.gioKetThuc <= :gio))))
              and (:thieuLieu = false
                or ((l.ngayTiem > :homNay or (l.ngayTiem = :homNay and l.gioBatDau > :gio))
                    and l.soLuongNguoiTiem > """ + SO_LIEU + "))";

    @Query("""
            select new vn.tiemchung.lichtiem.dto.NhanVienCuaLich(l.maLichTiem, n.maNhanVien, n.tenNhanVien,
                case when t.trangThai = true and exists (select 1 from t.phanQuyen q where q.tenQuyen = Y_TE)
                    then true else false end)
            from LichTiemChung l join l.cacNhanVien m join NhanVien n on n.maNhanVien = m
                join TaiKhoan t on t.maTaiKhoan = n.maTaiKhoan
            where l.maLichTiem in :cacMa
            order by n.tenNhanVien, n.maNhanVien""")
    List<NhanVienCuaLich> nhanVienCua(Collection<UUID> cacMa);

    /** @param tru đợt không tính, hoặc null */
    @Query("""
            select coalesce(sum(l.soLuongNguoiTiem), 0) from LichTiemChung l
            where l.maVacXin = :maVacXin and l.trangThai = DANG_MO
              and (l.ngayTiem > :homNay or (l.ngayTiem = :homNay and l.gioKetThuc > :gio))
              and (:tru is null or l.maLichTiem <> :tru)""")
    long soChoChuaKetThuc(UUID maVacXin, UUID tru, LocalDate homNay, LocalTime gio);

    /** Hai đợt nối tiếp nhau không tính là trùng (Q38). */
    @Query("""
            select new vn.tiemchung.lichtiem.dto.response.TrungGioResponse(n.maNhanVien, n.tenNhanVien, l.maLichTiem,
                v.tenVacXin, l.gioBatDau, l.gioKetThuc, l.diaDiem)
            from LichTiemChung l join l.cacNhanVien m join NhanVien n on n.maNhanVien = m
                join VacXin v on v.maVacXin = l.maVacXin
            where l.trangThai = DANG_MO and l.ngayTiem = :ngay and l.gioBatDau < :ketThuc and l.gioKetThuc > :batDau
              and m in :cacMaNhanVien and (:tru is null or l.maLichTiem <> :tru)
            order by n.tenNhanVien, n.maNhanVien, l.gioBatDau, l.maLichTiem""")
    List<TrungGioResponse> trungGio(Collection<UUID> cacMaNhanVien, LocalDate ngay, LocalTime batDau,
            LocalTime ketThuc, UUID tru);
}
