package vn.tiemchung.lichtiem.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.lichtiem.dto.DangKyKemBenhNhan;
import vn.tiemchung.lichtiem.dto.DangKyKemLich;
import vn.tiemchung.lichtiem.dto.LichCungVacXin;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;
import vn.tiemchung.lichtiem.dto.TrangThaiThu;
import vn.tiemchung.lichtiem.entity.ChiTietDkTiem;

/** Có đọc BenhNhan, VacXin để ghép trong một truy vấn; việc ghi vẫn thuộc các tính năng đó. */
public interface ChiTietDkTiemRepository extends JpaRepository<ChiTietDkTiem, UUID> {

    /** Số đăng ký đang giữ chỗ. Muốn dựa vào số này để ghi thì phải khóa đợt tiêm trước. */
    @Query("select count(d) from ChiTietDkTiem d where d.maLichTiem = :maLichTiem and d.trangThai <> DA_HUY")
    long demGiuCho(UUID maLichTiem);

    /**
     * Đăng ký sớm đứng trước, đã hủy ở cuối.
     *
     * @param chuaBao true: chỉ lấy người chưa báo được qua email, khớp với {@link ChiTietDkTiem#chuaBaoDuoc}
     * @param dangGui true: chỉ lấy người có email đang chờ gửi, chưa quá hạn chờ
     */
    @Query(value = "select new vn.tiemchung.lichtiem.dto.DangKyKemBenhNhan(d, b) " + CUA_LICH + """
             order by case when d.trangThai = DA_HUY then 1 else 0 end, d.ngayTao, d.maChiTietDkTiem""",
            countQuery = "select count(d) " + CUA_LICH)
    Page<DangKyKemBenhNhan> cuaLich(UUID maLichTiem, boolean chuaBao, boolean dangGui, Instant hanCho, Pageable trang);

    String CUA_LICH = """
            from ChiTietDkTiem d join BenhNhan b on b.maBenhNhan = d.maBenhNhan
            where d.maLichTiem = :maLichTiem
              and (:chuaBao = false or d.trangThaiThu = LOI
                or (d.trangThaiThu = CHO_GUI and d.thoiDiemThu < :hanCho))
              and (:dangGui = false or (d.trangThaiThu = CHO_GUI and d.thoiDiemThu >= :hanCho))""";

    /** Phải đang khóa đợt tiêm, để không có đăng ký mới chen vào. */
    List<ChiTietDkTiem> findByMaLichTiemAndTrangThai(UUID maLichTiem, TrangThaiDangKy trangThai);

    /** Lịch còn hiệu lực, từ hôm nay trở đi, của các bệnh nhân với một vắc xin (Q42). */
    @Query("""
            select new vn.tiemchung.lichtiem.dto.LichCungVacXin(d.maBenhNhan, l.maLichTiem, l.ngayTiem)
            from ChiTietDkTiem d join LichTiemChung l on l.maLichTiem = d.maLichTiem
            where d.maBenhNhan in :cacMaBenhNhan and d.maVacXin = :maVacXin and d.trangThai <> DA_HUY
              and l.ngayTiem >= :homNay
            order by l.ngayTiem, l.maLichTiem""")
    List<LichCungVacXin> lichCungVacXin(Collection<UUID> cacMaBenhNhan, UUID maVacXin, LocalDate homNay);

    // KH-02: quyền sở hữu (QT-09) nằm trong điều kiện truy vấn, theo tài khoản đang gắn với hồ sơ

    /** Chỉ lấy mã, để chưa đọc đăng ký trước khi khóa đợt tiêm. */
    @Query("""
            select d.maLichTiem from ChiTietDkTiem d join BenhNhan b on b.maBenhNhan = d.maBenhNhan
            where d.maChiTietDkTiem = :ma and b.maTaiKhoan = :maTaiKhoan""")
    Optional<UUID> timLichCuaTaiKhoan(UUID ma, UUID maTaiKhoan);

    String LICH_HEN = """
            select new vn.tiemchung.lichtiem.dto.DangKyKemLich(d, l, b, v.tenVacXin)
            from ChiTietDkTiem d join LichTiemChung l on l.maLichTiem = d.maLichTiem
                join BenhNhan b on b.maBenhNhan = d.maBenhNhan join VacXin v on v.maVacXin = d.maVacXin
            """;

    @Query(LICH_HEN + "where d.maChiTietDkTiem = :ma")
    Optional<DangKyKemLich> timKemLich(UUID ma);

    /** Gần nhất đứng trước. Gồm cả lịch trung tâm vừa hủy, để khách thấy dù không nhận được email. */
    @Query(value = LICH_HEN + SAP_TOI + " order by l.ngayTiem, l.gioBatDau, d.maChiTietDkTiem",
            countQuery = DEM_LICH_HEN + SAP_TOI)
    Page<DangKyKemLich> lichHenSapToi(UUID maTaiKhoan, LocalDate homNay, Pageable trang);

    /** Phần còn lại của {@link #lichHenSapToi}; mới nhất đứng trước. */
    @Query(value = LICH_HEN + DA_QUA + " order by l.ngayTiem desc, l.gioBatDau desc, d.maChiTietDkTiem",
            countQuery = DEM_LICH_HEN + DA_QUA)
    Page<DangKyKemLich> lichHenDaQua(UUID maTaiKhoan, LocalDate homNay, Pageable trang);

    String DEM_LICH_HEN = """
            select count(d) from ChiTietDkTiem d join LichTiemChung l on l.maLichTiem = d.maLichTiem
                join BenhNhan b on b.maBenhNhan = d.maBenhNhan
            """;

    String SAP_TOI = """
            where b.maTaiKhoan = :maTaiKhoan and l.ngayTiem >= :homNay
              and (d.trangThai = DA_DANG_KY or d.loaiThu = HUY_DOT)""";

    String DA_QUA = """
            where b.maTaiKhoan = :maTaiKhoan and (l.ngayTiem < :homNay
              or (d.trangThai <> DA_DANG_KY and (d.loaiThu is null or d.loaiThu <> HUY_DOT)))""";

    /** Chạy ngoài transaction của đăng ký. Đã có email mới hơn thì không ghi gì. */
    @Modifying
    @Transactional
    @Query("update ChiTietDkTiem d set d.trangThaiThu = :ketQua where d.maChiTietDkTiem = :ma and d.maThu = :maThu")
    void ghiKetQuaThu(UUID ma, UUID maThu, TrangThaiThu ketQua);

    /**
     * Cho biết các email này vẫn đang chờ đến lượt, không phải bị bỏ dở. Bỏ qua dòng đang bị khóa, để không khóa chéo
     * với việc sửa hay hủy đợt tiêm; lần làm mới sau sẽ bù.
     */
    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = """
            update chi_tiet_dk_tiem set thoi_diem_thu = :luc where ma_chi_tiet_dk_tiem in (
                select ma_chi_tiet_dk_tiem from chi_tiet_dk_tiem
                where ma_chi_tiet_dk_tiem in (:cacMa) and ma_thu in (:cacMaThu) and trang_thai_thu = 'CHO_GUI'
                for update skip locked)""")
    void lamMoiThuDangCho(Collection<UUID> cacMa, Collection<UUID> cacMaThu, Instant luc);
}
