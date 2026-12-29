package vn.tiemchung.vacxin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VacXin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maVacXin;

    private String maHienThi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_loai_vac_xin")
    private LoaiVacXin loaiVacXin;

    private String tenVacXin;
    private String phongNguaBenh;
    private String hamLuong;
    private String doTuoiTiemChung;
    private int tuoiToiThieuThang;
    private Integer tuoiToiDaThang;
    private String dieuKienBaoQuan;
    private BigDecimal donGia;
    private boolean trangThai = true;
    private int phienBan;
    private Instant ngayTao = Instant.now();
    private Instant ngayCapNhat;

    /** @param soThuTu số lấy từ sequence; mã không đổi trong suốt vòng đời vắc xin */
    public VacXin(long soThuTu) {
        maHienThi = "VX-%04d".formatted(soThuTu);
    }

    public void capNhatThongTin(LoaiVacXin loai, String ten, String phongNguaBenh, String hamLuong,
            String dieuKienBaoQuan) {
        this.loaiVacXin = loai;
        this.tenVacXin = ten;
        this.phongNguaBenh = phongNguaBenh;
        this.hamLuong = hamLuong;
        this.dieuKienBaoQuan = dieuKienBaoQuan;
        this.phienBan++;
        this.ngayCapNhat = Instant.now();
    }

    /**
     * @param moTa chữ để hiển thị, hoặc null
     * @param denThang tính cả tháng này; null là không giới hạn
     */
    public void datDoTuoi(String moTa, int tuThang, Integer denThang) {
        doTuoiTiemChung = moTa;
        tuoiToiThieuThang = tuThang;
        tuoiToiDaThang = denThang;
    }

    /** Hóa đơn cũ không đổi theo, vì giá lúc bán được lưu riêng (QT-08). */
    public void datGia(BigDecimal giaMoi) {
        donGia = giaMoi;
    }

    public void ngungSuDung() {
        trangThai = false;
        ngayCapNhat = Instant.now();
    }

    public void suDungLai() {
        trangThai = true;
        ngayCapNhat = Instant.now();
    }
}
