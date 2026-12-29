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

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NhaCungCap {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maNhaCungCap;

    private String tenNhaCungCap;
    private String sdt;
    private String email;
    private String diaChi;
    private int phienBan;
    private Instant ngayTao = Instant.now();
    private Instant ngayCapNhat;

    public NhaCungCap(String ten, String sdt, String email, String diaChi) {
        ganThongTin(ten, sdt, email, diaChi);
    }

    public void capNhatThongTin(String ten, String sdt, String email, String diaChi) {
        ganThongTin(ten, sdt, email, diaChi);
        phienBan++;
        ngayCapNhat = Instant.now();
    }

    private void ganThongTin(String ten, String sdt, String email, String diaChi) {
        this.tenNhaCungCap = ten;
        this.sdt = sdt;
        this.email = email;
        this.diaChi = diaChi;
    }
}
