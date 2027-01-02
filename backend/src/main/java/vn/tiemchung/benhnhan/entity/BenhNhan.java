package vn.tiemchung.benhnhan.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.tiemchung.benhnhan.dto.GioiTinh;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BenhNhan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maBenhNhan;

    private String maHienThi;
    private UUID maTaiKhoan;
    private String tenBenhNhan;
    private LocalDate ngaySinh;
    @Enumerated(EnumType.STRING)
    private GioiTinh gioiTinh;
    private String nguoiGiamHo;
    private String diaChi;
    private String sdt;
    /** Tăng khi sửa thông tin hoặc đổi tài khoản, để phát hiện form mở từ trước. */
    private int phienBan;
    private Instant ngayTao = Instant.now();
    private Instant ngayCapNhat;

    /** @param soThuTu số lấy từ sequence; mã không đổi trong suốt vòng đời hồ sơ */
    public BenhNhan(long soThuTu) {
        maHienThi = maHienThi(soThuTu);
    }

    public static String maHienThi(long soThuTu) {
        return "BN%06d".formatted(soThuTu);
    }

    public void capNhatThongTin(String ten, LocalDate ngaySinh, GioiTinh gioiTinh, String nguoiGiamHo, String diaChi,
            String sdt) {
        this.tenBenhNhan = ten;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.nguoiGiamHo = nguoiGiamHo;
        this.diaChi = diaChi;
        this.sdt = sdt;
        danhDauDaSua();
    }

    /** Phần khách hàng được tự sửa (Q29). */
    public void capNhatLienHe(String nguoiGiamHo, String diaChi, String sdt) {
        capNhatThongTin(tenBenhNhan, ngaySinh, gioiTinh, nguoiGiamHo, diaChi, sdt);
    }

    /** @param ma người được xem hồ sơ; null là gỡ */
    public void ganTaiKhoan(UUID ma) {
        maTaiKhoan = ma;
        danhDauDaSua();
    }

    private void danhDauDaSua() {
        phienBan++;
        ngayCapNhat = Instant.now();
    }
}
