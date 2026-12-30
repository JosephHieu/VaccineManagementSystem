package vn.tiemchung.kho.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;

/** Một đợt giao của một lô. Số lượng chỉ đổi qua method có tên rõ nghĩa, không sửa cùng thông tin lô (Q16). */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoVacXin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maLo;

    /** Không đổi sau khi nhập. Vắc xin thuộc tính năng khác nên chỉ giữ mã. */
    private UUID maVacXin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nha_cung_cap")
    private NhaCungCap nhaCungCap;

    private String soLo;
    private int soLuongNhap;
    private int soLuong;
    private LocalDate hanSuDung;
    private LocalDate ngayNhan;
    private String giayPhep;
    private String nuocSanXuat;
    private BigDecimal giaNhap;
    private int phienBan;
    private Instant ngayTao = Instant.now();
    private Instant ngayCapNhat;

    public LoVacXin(UUID maVacXin, int soLuongNhap) {
        this.maVacXin = maVacXin;
        this.soLuongNhap = soLuongNhap;
        this.soLuong = soLuongNhap;
    }

    public void datNguonGoc(NhaCungCap nhaCungCap, String soLo, String giayPhep, String nuocSanXuat,
            BigDecimal giaNhap) {
        this.nhaCungCap = nhaCungCap;
        this.soLo = soLo;
        this.giayPhep = giayPhep;
        this.nuocSanXuat = nuocSanXuat;
        this.giaNhap = giaNhap;
    }

    public void datNgay(LocalDate ngayNhan, LocalDate hanSuDung) {
        this.ngayNhan = ngayNhan;
        this.hanSuDung = hanSuDung;
    }

    /** Gọi khi sửa thông tin, để form mở từ trước bị từ chối. */
    public void danhDauDaSua() {
        phienBan++;
        ngayCapNhat = Instant.now();
    }

    /**
     * QT-03. Gọi khi đã khóa dòng lô này. Không tăng phiên bản, cùng lý do với {@link #dieuChinhTon}.
     *
     * @param soLieu lớn hơn 0
     */
    public void truTon(int soLieu) {
        if (soLieu > soLuong) {
            throw new AppException(ErrorCode.KHONG_DU_TON, "soLuong");
        }
        soLuong -= soLieu;
        ngayCapNhat = Instant.now();
    }

    /** Không tăng phiên bản: form sửa thông tin không chứa số lượng nên không ghi đè được. */
    public void dieuChinhTon(int soLuongMoi) {
        soLuong = soLuongMoi;
        ngayCapNhat = Instant.now();
    }
}
