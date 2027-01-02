package vn.tiemchung.lichtiem.repository;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.lichtiem.dto.DangKyKemBenhNhan;
import vn.tiemchung.lichtiem.entity.ChiTietDkTiem;

/** Có đọc BenhNhan để ghép trong một truy vấn; việc ghi hồ sơ vẫn thuộc tính năng benhnhan. */
public interface ChiTietDkTiemRepository extends JpaRepository<ChiTietDkTiem, UUID> {

    /** Số đăng ký đang giữ chỗ. Muốn dựa vào số này để ghi thì phải khóa đợt tiêm trước. */
    @Query("select count(d) from ChiTietDkTiem d where d.maLichTiem = :maLichTiem and d.trangThai <> DA_HUY")
    long demGiuCho(UUID maLichTiem);

    /** Đăng ký sớm đứng trước, đã hủy ở cuối. */
    @Query(value = """
            select new vn.tiemchung.lichtiem.dto.DangKyKemBenhNhan(d, b)
            from ChiTietDkTiem d join BenhNhan b on b.maBenhNhan = d.maBenhNhan
            where d.maLichTiem = :maLichTiem
            order by case when d.trangThai = DA_HUY then 1 else 0 end, d.ngayTao, d.maChiTietDkTiem""",
            countQuery = "select count(d) from ChiTietDkTiem d where d.maLichTiem = :maLichTiem")
    Page<DangKyKemBenhNhan> cuaLich(UUID maLichTiem, Pageable trang);

    /** @return số đăng ký vừa bị hủy */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ChiTietDkTiem d set d.trangThai = DA_HUY where d.maLichTiem = :maLichTiem and d.trangThai = DA_DANG_KY")
    int huyTheoLich(UUID maLichTiem);
}
