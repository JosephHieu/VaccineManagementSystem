package vn.tiemchung.kho.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.tiemchung.kho.dto.LyDoXuat;

/** KHO-03: một lần xuất từ một lô. Chỉ thêm, không sửa hay xóa. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PhieuXuat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maPhieuXuat;

    private String soPhieu;
    private UUID maYeuCau;
    private UUID maLo;
    /** Người xuất. */
    private UUID maTaiKhoan;
    private int soLuong;

    @Enumerated(EnumType.STRING)
    private LyDoXuat lyDo;

    private String noiNhan;
    private String ghiChu;
    private Instant ngayXuat = Instant.now();

    /** @param soThuTu số lấy từ sequence */
    public PhieuXuat(long soThuTu, UUID maYeuCau, UUID maLo, UUID maTaiKhoan, int soLuong) {
        this.soPhieu = "PX-%04d".formatted(soThuTu);
        this.maYeuCau = maYeuCau;
        this.maLo = maLo;
        this.maTaiKhoan = maTaiKhoan;
        this.soLuong = soLuong;
    }

    /** Gọi một lần, trước khi lưu. */
    public void datLyDo(LyDoXuat lyDo, String noiNhan, String ghiChu) {
        this.lyDo = lyDo;
        this.noiNhan = noiNhan;
        this.ghiChu = ghiChu;
    }
}
