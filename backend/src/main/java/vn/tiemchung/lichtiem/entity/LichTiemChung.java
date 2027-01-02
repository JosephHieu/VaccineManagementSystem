package vn.tiemchung.lichtiem.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.tiemchung.lichtiem.dto.LyDoKhongChon;
import vn.tiemchung.lichtiem.dto.TrangThaiLich;

/** Một đợt tiêm một vắc xin. Vắc xin và nhân viên thuộc tính năng khác nên chỉ giữ mã. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LichTiemChung {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maLichTiem;

    private UUID maVacXin;
    private LocalDate ngayTiem;
    private LocalTime gioBatDau;
    private LocalTime gioKetThuc;
    private int soLuongNguoiTiem;
    private int tuoiToiThieuThang;
    private Integer tuoiToiDaThang;
    private String diaDiem;
    private String ghiChu;
    @Enumerated(EnumType.STRING)
    private TrangThaiLich trangThai = TrangThaiLich.DANG_MO;
    private String lyDoHuy;
    private int phienBan;
    private Instant ngayTao = Instant.now();
    private Instant ngayCapNhat;

    /** Không có getter: tập này sửa được, mà đổi người phải qua {@link #phanCong}. */
    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "chi_tiet_nv_tham_gia", joinColumns = @JoinColumn(name = "ma_lich_tiem"))
    @Column(name = "ma_nhan_vien")
    private Set<UUID> cacNhanVien = new HashSet<>();

    public static LichTiemChung moi() {
        return new LichTiemChung();
    }

    /** Phần không đổi được khi đã có người đăng ký (Q35). */
    public void datDoiTuong(UUID maVacXin, LocalDate ngayTiem, int tuThang, Integer denThang) {
        this.maVacXin = maVacXin;
        this.ngayTiem = ngayTiem;
        this.tuoiToiThieuThang = tuThang;
        this.tuoiToiDaThang = denThang;
    }

    public void datToChuc(LocalTime gioBatDau, LocalTime gioKetThuc, String diaDiem, int soLuongNguoiTiem,
            String ghiChu) {
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
        this.diaDiem = diaDiem;
        this.soLuongNguoiTiem = soLuongNguoiTiem;
        this.ghiChu = ghiChu;
    }

    public void phanCong(Collection<UUID> cacMaNhanVien) {
        cacNhanVien.retainAll(cacMaNhanVien);
        cacNhanVien.addAll(cacMaNhanVien);
    }

    /** Các đăng ký phải được hủy trong cùng transaction (Q36). */
    public void huy(String lyDo) {
        trangThai = TrangThaiLich.DA_HUY;
        lyDoHuy = lyDo;
        danhDauDaSua();
    }

    /** Hạn chung của đăng ký và hủy đăng ký: hết ngày hôm trước ngày tiêm (Q41). */
    public boolean conHanDangKy(LocalDate homNay) {
        return homNay.isBefore(ngayTiem);
    }

    /** Số tháng tròn vào ngày tiêm. */
    public int tuoiThangKhiTiem(LocalDate ngaySinh) {
        return (int) Period.between(ngaySinh, ngayTiem).toTotalMonths();
    }

    /** QT-05, tính cả hai đầu (D3). @return null nếu đúng độ tuổi */
    public LyDoKhongChon lyDoSaiTuoi(LocalDate ngaySinh) {
        int tuoi = tuoiThangKhiTiem(ngaySinh);
        if (tuoi < tuoiToiThieuThang) {
            return LyDoKhongChon.CHUA_DU_TUOI;
        }
        return tuoiToiDaThang != null && tuoi > tuoiToiDaThang ? LyDoKhongChon.QUA_TUOI : null;
    }

    /** Gọi khi sửa, để form mở từ trước bị từ chối. */
    public void danhDauDaSua() {
        phienBan++;
        ngayCapNhat = Instant.now();
    }
}
