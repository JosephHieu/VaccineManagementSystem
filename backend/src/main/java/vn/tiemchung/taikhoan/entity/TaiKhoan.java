package vn.tiemchung.taikhoan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.time.Instant;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.tiemchung.common.security.VaiTro;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaiKhoan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maTaiKhoan;

    private String tenDangNhap;
    private String matKhau;
    private String hoTen;
    private String cmnd;
    @Column(name = "noi_o")
    private String noiO;
    private String moTa;
    private String email;
    private boolean trangThai = true;
    private boolean phaiDoiMatKhau = true;
    private int phienBanPhien;
    /** Tăng khi sửa thông tin hoặc quyền, để phát hiện form mở từ trước. */
    private int phienBan;
    private Instant ngayTao = Instant.now();
    private Instant ngayCapNhat;

    /** Không có getter: tập này sửa được, mà đổi quyền phải qua {@link #datQuyen}. */
    @Getter(AccessLevel.NONE)
    @ManyToMany
    @JoinTable(
            name = "chi_tiet_phan_quyen",
            joinColumns = @JoinColumn(name = "ma_tai_khoan"),
            inverseJoinColumns = @JoinColumn(name = "ma_quyen"))
    private Set<PhanQuyen> phanQuyen = new HashSet<>();

    public TaiKhoan(String tenDangNhap, String matKhauBam) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhauBam;
    }

    public void capNhatThongTin(String hoTen, String email, String cmnd, String noiO, String moTa) {
        this.hoTen = hoTen;
        this.email = email;
        this.cmnd = cmnd;
        this.noiO = noiO;
        this.moTa = moTa;
        this.phienBan++;
        this.ngayCapNhat = Instant.now();
    }

    public void datQuyen(Collection<PhanQuyen> quyenMoi) {
        phanQuyen.clear();
        phanQuyen.addAll(quyenMoi);
        phienBan++;
        ketThucMoiPhien();
    }

    public void datTrangThai(boolean hoatDong) {
        trangThai = hoatDong;
        ketThucMoiPhien();
    }

    public void datMatKhau(String matKhauBam, boolean laMatKhauTam) {
        matKhau = matKhauBam;
        phaiDoiMatKhau = laMatKhauTam;
        ketThucMoiPhien();
    }

    private void ketThucMoiPhien() {
        phienBanPhien++;
        ngayCapNhat = Instant.now();
    }

    /** Theo đúng thứ tự khai báo của {@link VaiTro}. */
    public Set<VaiTro> getVaiTro() {
        Set<VaiTro> ketQua = EnumSet.noneOf(VaiTro.class);
        phanQuyen.forEach(q -> ketQua.add(q.getTenQuyen()));
        return ketQua;
    }

    /** Chỉ là khách; người vừa là khách vừa là nhân viên không tính. */
    public boolean chiLaKhachHang() {
        return getVaiTro().equals(EnumSet.of(VaiTro.KHACH_HANG));
    }
}
