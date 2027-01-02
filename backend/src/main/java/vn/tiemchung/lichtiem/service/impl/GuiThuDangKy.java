package vn.tiemchung.lichtiem.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.email.service.GuiThuService;
import vn.tiemchung.lichtiem.dto.DangKyKemLich;
import vn.tiemchung.lichtiem.dto.LoaiThu;
import vn.tiemchung.lichtiem.dto.ThuCanGui;
import vn.tiemchung.lichtiem.dto.ThuDangKyEvent;
import vn.tiemchung.lichtiem.dto.ThuDangKyEvent.NoiHen;
import vn.tiemchung.lichtiem.dto.TrangThaiThu;
import vn.tiemchung.lichtiem.entity.LichTiemChung;
import vn.tiemchung.lichtiem.repository.ChiTietDkTiemRepository;
import vn.tiemchung.taikhoan.dto.NguoiNhanThu;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

/** QT-10: chỉ chạy sau khi đăng ký đã commit, ở luồng khác, nên email lỗi hay chậm không ảnh hưởng đến đăng ký. */
@Component
@RequiredArgsConstructor
@Slf4j
class GuiThuDangKy {

    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    /** Phải ngắn hơn nhiều so với hạn chờ 10 phút của Q43. */
    private static final Duration NHIP_LAM_MOI = Duration.ofMinutes(1);

    private final ChiTietDkTiemRepository dangKy;
    private final TaiKhoanService taiKhoan;
    private final GuiThuService guiThu;
    private final AppProperties properties;
    private final Clock clock;

    /** Gửi lần lượt trong một tác vụ, để hủy một đợt đông người không dồn vào máy chủ email cùng lúc. */
    @Async
    @TransactionalEventListener
    public void gui(ThuDangKyEvent e) {
        Instant lamMoiLuc = clock.instant();
        for (int i = 0; i < e.cacThu().size(); i++) {
            ThuCanGui thu = e.cacThu().get(i);
            Instant bayGio = clock.instant();
            if (!bayGio.isBefore(lamMoiLuc.plus(NHIP_LAM_MOI))) {
                lamMoiLuc = bayGio;
                List<ThuCanGui> conLai = e.cacThu().subList(i, e.cacThu().size());
                lamRieng(thu, () -> dangKy.lamMoiThuDangCho(conLai.stream().map(ThuCanGui::maDangKy).toList(),
                        conLai.stream().map(ThuCanGui::maThu).toList(), bayGio));
            }
            lamRieng(thu, () -> gui(e.loai(), thu, e.cu()));
        }
    }

    /**
     * Lỗi ở một người không được làm mất email của những người sau. Email lỗi vẫn là CHO_GUI và không được làm mới nữa,
     * nên hết hạn chờ thì nhân viên thấy là chưa báo được.
     */
    private static void lamRieng(ThuCanGui thu, Runnable viec) {
        try {
            viec.run();
        } catch (RuntimeException ex) {
            log.error("Lỗi khi xử lý email của đăng ký tiêm maDangKy={}", thu.maDangKy(), ex);
        }
    }

    private void gui(LoaiThu loai, ThuCanGui thu, NoiHen cu) {
        // Đã có email mới hơn thì bỏ thư này: thư mới luôn nêu đủ thông tin hiện tại
        dangKy.timKemLich(thu.maDangKy()).filter(d -> thu.maThu().equals(d.dangKy().getMaThu())).ifPresent(d ->
                dangKy.ghiKetQuaThu(thu.maDangKy(), thu.maThu(),
                        gui(loai, d, cu) ? TrangThaiThu.DA_GUI : TrangThaiThu.LOI));
    }

    private boolean gui(LoaiThu loai, DangKyKemLich d, NoiHen cu) {
        UUID maTaiKhoan = d.benhNhan().getMaTaiKhoan();
        if (maTaiKhoan == null) {
            log.warn("Hồ sơ không còn gắn tài khoản nên không gửi được email maDangKy={}",
                    d.dangKy().getMaChiTietDkTiem());
            return false;
        }
        NguoiNhanThu nguoiNhan = taiKhoan.nguoiNhanThu(maTaiKhoan);
        return guiThu.gui(maTaiKhoan, nguoiNhan.email(), tieuDe(loai) + " ngày " + NGAY.format(d.lich().getNgayTiem()),
                noiDung(loai, nguoiNhan.hoTen(), d, cu));
    }

    /** Hiện ở màn hình khóa của điện thoại, nên không nêu tên người và tên vắc xin. */
    private static String tieuDe(LoaiThu loai) {
        return switch (loai) {
            case DANG_KY -> "Đã đăng ký lịch tiêm";
            case KHACH_HUY -> "Đã hủy lịch tiêm";
            case HUY_DOT -> "Trung tâm đã hủy đợt tiêm";
            case DOI_LICH -> "Thay đổi giờ hoặc địa điểm tiêm";
        };
    }

    private String noiDung(LoaiThu loai, String hoTen, DangKyKemLich d, NoiHen cu) {
        LichTiemChung l = d.lich();
        String moDau = switch (loai) {
            case DANG_KY -> "Lịch tiêm sau đã được đăng ký:";
            case KHACH_HUY -> "Bạn đã hủy lịch tiêm sau:";
            case HUY_DOT -> "Trung tâm đã hủy đợt tiêm sau, vì vậy lịch hẹn của bạn không còn nữa.\nLý do: "
                    + l.getLyDoHuy();
            case DOI_LICH -> "Giờ hoặc địa điểm của lịch tiêm đã thay đổi. Thông tin mới:";
        };
        String ketThuc = switch (loai) {
            case DANG_KY -> "Nếu không đến được, hãy hủy trước ngày tiêm để nhường chỗ cho người khác.";
            case KHACH_HUY, HUY_DOT -> "Bạn có thể chọn đợt tiêm khác ở mục Đăng ký tiêm.";
            case DOI_LICH -> "Trước đây: %s, tại %s.\nNếu không đến được, hãy hủy trước ngày tiêm.".formatted(
                    gio(cu), cu.diaDiem());
        };
        return """
                Chào %s,

                %s

                Người tiêm: %s
                Vắc xin: %s
                Ngày: %s
                Giờ: %s
                Địa điểm: %s

                %s

                Xem lịch hẹn: %s/lich-hen
                """.formatted(hoTen, moDau, d.benhNhan().getTenBenhNhan(), d.tenVacXin(), NGAY.format(l.getNgayTiem()),
                gio(new NoiHen(l.getGioBatDau(), l.getGioKetThuc(), l.getDiaDiem())), l.getDiaDiem(), ketThuc,
                properties.diaChiWeb());
    }

    private static String gio(NoiHen n) {
        return GIO.format(n.gioBatDau()) + " đến " + GIO.format(n.gioKetThuc());
    }
}
