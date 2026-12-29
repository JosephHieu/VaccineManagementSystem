package vn.tiemchung.kho.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Q16: một lần sửa số lượng bằng tay. Chỉ thêm, không sửa hay xóa. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DieuChinhTon {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maDieuChinh;

    private UUID maLo;
    private UUID maTaiKhoan;
    private int soLuongCu;
    private int soLuongMoi;
    private String lyDo;
    private Instant ngayTao = Instant.now();

    public DieuChinhTon(UUID maLo, UUID maTaiKhoan, int soLuongCu, int soLuongMoi, String lyDo) {
        this.maLo = maLo;
        this.maTaiKhoan = maTaiKhoan;
        this.soLuongCu = soLuongCu;
        this.soLuongMoi = soLuongMoi;
        this.lyDo = lyDo;
    }
}
