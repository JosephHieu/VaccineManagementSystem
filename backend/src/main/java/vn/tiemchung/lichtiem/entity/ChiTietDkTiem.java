package vn.tiemchung.lichtiem.entity;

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
import vn.tiemchung.lichtiem.dto.LoaiThu;
import vn.tiemchung.lichtiem.dto.ThuCanGui;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;
import vn.tiemchung.lichtiem.dto.TrangThaiThu;

/** Một bệnh nhân trong một đợt tiêm, hoặc một mũi được kê đơn đang chờ đặt lịch. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChiTietDkTiem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maChiTietDkTiem;

    private UUID maBenhNhan;
    private UUID maVacXin;
    private UUID maLichTiem;
    @Enumerated(EnumType.STRING)
    private TrangThaiDangKy trangThai;
    private Instant ngayTao = Instant.now();

    /** Email gần nhất (Q43). Đổi mỗi lần có email mới, để kết quả của email cũ không ghi đè. */
    private UUID maThu;
    @Enumerated(EnumType.STRING)
    private LoaiThu loaiThu;
    @Enumerated(EnumType.STRING)
    private TrangThaiThu trangThaiThu;
    private Instant thoiDiemThu;

    /** Phải đang khóa đợt tiêm, và đếm lại số chỗ sau khi lưu (QT-01). */
    public static ChiTietDkTiem dangKy(LichTiemChung lich, UUID maBenhNhan) {
        var d = new ChiTietDkTiem();
        d.maBenhNhan = maBenhNhan;
        d.maVacXin = lich.getMaVacXin();
        d.maLichTiem = lich.getMaLichTiem();
        d.trangThai = TrangThaiDangKy.DA_DANG_KY;
        return d;
    }

    public void huy() {
        trangThai = TrangThaiDangKy.DA_HUY;
    }

    /** Ghi nhận là cần gửi trong cùng transaction, nên máy chủ tắt trước khi gửi thì vẫn biết khách chưa được báo. */
    public ThuCanGui canGuiThu(LoaiThu loai) {
        maThu = UUID.randomUUID();
        loaiThu = loai;
        trangThaiThu = TrangThaiThu.CHO_GUI;
        thoiDiemThu = Instant.now();
        return new ThuCanGui(maChiTietDkTiem, maThu);
    }

    /** @param hanCho email chờ gửi từ trước lúc này thì coi như không gửi được */
    public boolean chuaBaoDuoc(Instant hanCho) {
        return trangThaiThu == TrangThaiThu.LOI
                || trangThaiThu == TrangThaiThu.CHO_GUI && thoiDiemThu.isBefore(hanCho);
    }
}
