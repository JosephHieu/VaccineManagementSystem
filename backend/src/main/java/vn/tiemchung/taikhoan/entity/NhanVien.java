package vn.tiemchung.taikhoan.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NhanVien {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maNhanVien;

    private UUID maTaiKhoan;
    private String tenNhanVien;
    private Integer namSinh;
    private String sdt;

    public NhanVien(UUID maTaiKhoan) {
        this.maTaiKhoan = maTaiKhoan;
    }

    public void capNhat(String tenNhanVien, Integer namSinh, String sdt) {
        this.tenNhanVien = tenNhanVien;
        this.namSinh = namSinh;
        this.sdt = sdt;
    }
}
