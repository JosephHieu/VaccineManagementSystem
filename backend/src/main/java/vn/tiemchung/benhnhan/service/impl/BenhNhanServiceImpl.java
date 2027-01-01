package vn.tiemchung.benhnhan.service.impl;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.benhnhan.dto.ThongTinBenhNhan;
import vn.tiemchung.benhnhan.dto.request.GanTaiKhoanRequest;
import vn.tiemchung.benhnhan.dto.request.SuaBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.request.TaoBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.response.BenhNhanChiTietResponse;
import vn.tiemchung.benhnhan.dto.response.BenhNhanResponse;
import vn.tiemchung.benhnhan.entity.BenhNhan;
import vn.tiemchung.benhnhan.mapper.BenhNhanMapper;
import vn.tiemchung.benhnhan.repository.BenhNhanRepository;
import vn.tiemchung.benhnhan.service.BenhNhanService;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.Chuoi;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

/** Log chỉ ghi UUID, không ghi thông tin bệnh nhân, kể cả mã BN vì mã này được đọc qua điện thoại. */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class BenhNhanServiceImpl implements BenhNhanService {

    private static final Set<String> COT_SAP_XEP = Set.of("maHienThi", "tenBenhNhan", "ngaySinh");
    private static final Pattern MA_GO_TAT = Pattern.compile("(?i)bn([0-9]{1,9})");
    /** Q26 */
    private static final int THANG_DU_18_TUOI = 18 * 12;
    /** Chỉ để chặn gõ nhầm năm, không phải giới hạn y tế. */
    private static final int TUOI_LON_NHAT = 150;

    private final BenhNhanRepository benhNhan;
    private final BenhNhanMapper mapper;
    private final TaiKhoanService taiKhoan;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BenhNhanResponse> tim(String tuKhoa, Pageable trang) {
        String tu = chuanHoa(tuKhoa);
        String maLien = tu.replace(" ", "");
        var goTat = MA_GO_TAT.matcher(maLien);
        String maDayDu = goTat.matches() ? BenhNhan.maHienThi(Long.parseLong(goTat.group(1))) : "";
        return PageResponse.from(benhNhan
                .tim(TimKiem.mauChua(tu), TimKiem.mauChua(maLien), maDayDu, SoDienThoai.mauTim(tu),
                        TimKiem.trang(trang, COT_SAP_XEP, "maBenhNhan"))
                .map(this::dong));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BenhNhanResponse> timTrung(String tenBenhNhan, LocalDate ngaySinh, Pageable trang) {
        return PageResponse.from(benhNhan
                .timTrung(chuanHoa(tenBenhNhan), ngaySinh, TimKiem.trang(trang, COT_SAP_XEP, "maBenhNhan"))
                .map(this::dong));
    }

    private BenhNhanResponse dong(BenhNhan b) {
        return mapper.toResponse(b, tuoiThang(b.getNgaySinh()));
    }

    @Override
    @Transactional(readOnly = true)
    public BenhNhanChiTietResponse xem(UUID ma) {
        return chiTiet(benhNhan.findById(ma).orElseThrow(BenhNhanServiceImpl::khongTimThay));
    }

    @Override
    public BenhNhanChiTietResponse tao(TaoBenhNhanRequest yeuCau) {
        ThongTinBenhNhan thongTin = chuanHoa(mapper.toThongTin(yeuCau));
        kiemTra(thongTin);
        if (yeuCau.maTaiKhoan() != null) {
            taiKhoan.kiemTraKhachHoatDong(yeuCau.maTaiKhoan());
        }
        // Khóa cả khi đã xác nhận, để người đang tạo mà chưa xác nhận thấy được hồ sơ này
        benhNhan.khoaDeDoTrung(thongTin.tenBenhNhan(), thongTin.ngaySinh());
        if (!Boolean.TRUE.equals(yeuCau.xacNhanKhongTrung()) && benhNhan
                .timTrung(thongTin.tenBenhNhan(), thongTin.ngaySinh(), PageRequest.of(0, 1)).hasContent()) {
            throw new AppException(ErrorCode.HO_SO_CO_THE_TRUNG);
        }
        BenhNhan b = new BenhNhan(benhNhan.soThuTuMoi());
        ganThongTin(b, thongTin);
        b.ganTaiKhoan(yeuCau.maTaiKhoan());
        benhNhan.save(b);
        log.info("Tạo hồ sơ bệnh nhân maBenhNhan={} maTaiKhoan={}", b.getMaBenhNhan(), b.getMaTaiKhoan());
        return chiTiet(b);
    }

    @Override
    public BenhNhanChiTietResponse sua(UUID ma, SuaBenhNhanRequest yeuCau) {
        BenhNhan b = layDeSua(ma, yeuCau.phienBan());
        ThongTinBenhNhan thongTin = chuanHoa(mapper.toThongTin(yeuCau));
        kiemTra(thongTin);
        ganThongTin(b, thongTin);
        log.info("Cập nhật hồ sơ bệnh nhân maBenhNhan={}", ma);
        return chiTiet(b);
    }

    @Override
    public BenhNhanChiTietResponse ganTaiKhoan(UUID ma, GanTaiKhoanRequest yeuCau) {
        BenhNhan b = layDeSua(ma, yeuCau.phienBan());
        if (yeuCau.maTaiKhoan() != null) {
            taiKhoan.kiemTraKhachHoatDong(yeuCau.maTaiKhoan());
        }
        UUID cu = b.getMaTaiKhoan();
        b.ganTaiKhoan(yeuCau.maTaiKhoan());
        log.info("Đổi tài khoản xem hồ sơ maBenhNhan={} maTaiKhoanCu={} maTaiKhoanMoi={}", ma, cu, b.getMaTaiKhoan());
        return chiTiet(b);
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanKhachResponse timTaiKhoanKhach(String dinhDanh) {
        return taiKhoan.timKhachHoatDong(dinhDanh);
    }

    private BenhNhan layDeSua(UUID ma, int phienBan) {
        BenhNhan b = benhNhan.timDeSua(ma).orElseThrow(BenhNhanServiceImpl::khongTimThay);
        if (b.getPhienBan() != phienBan) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        return b;
    }

    private void kiemTra(ThongTinBenhNhan r) {
        // @NotBlank không coi dấu cách không ngắt dòng là trống
        if (r.tenBenhNhan().isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "tenBenhNhan");
        }
        if (r.diaChi().isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "diaChi");
        }
        LocalDate homNay = LocalDate.now(clock);
        if (r.ngaySinh().isAfter(homNay) || r.ngaySinh().isBefore(homNay.minusYears(TUOI_LON_NHAT))) {
            throw new AppException(ErrorCode.NGAY_SINH_CHUA_DUNG, "ngaySinh");
        }
        if (r.nguoiGiamHo() == null && tuoiThang(r.ngaySinh()) < THANG_DU_18_TUOI) {
            throw new AppException(ErrorCode.THIEU_NGUOI_GIAM_HO, "nguoiGiamHo");
        }
    }

    private static void ganThongTin(BenhNhan b, ThongTinBenhNhan r) {
        b.capNhatThongTin(r.tenBenhNhan(), r.ngaySinh(), r.gioiTinh(), r.nguoiGiamHo(), r.diaChi(), r.sdt());
    }

    private BenhNhanChiTietResponse chiTiet(BenhNhan b) {
        var khach = b.getMaTaiKhoan() == null ? null : taiKhoan.tomTat(b.getMaTaiKhoan());
        return mapper.toChiTiet(b, tuoiThang(b.getNgaySinh()), khach);
    }

    private int tuoiThang(LocalDate ngaySinh) {
        return (int) Period.between(ngaySinh, LocalDate.now(clock)).toTotalMonths();
    }

    private static ThongTinBenhNhan chuanHoa(ThongTinBenhNhan r) {
        return new ThongTinBenhNhan(chuanHoa(r.tenBenhNhan()), r.ngaySinh(), r.gioiTinh(),
                r.nguoiGiamHo() == null ? null : Chuoi.boTrong(chuanHoa(r.nguoiGiamHo())), chuanHoa(r.diaChi()),
                SoDienThoai.chuanHoa(r.sdt()));
    }

    /**
     * Dùng khi lưu, khi tìm và khi dò trùng, để chữ dán từ Word hay trang web vẫn khớp với chữ gõ tay: gộp mọi loại
     * dấu cách (kể cả không ngắt dòng), và ghép dấu rời vào chữ cái.
     */
    private static String chuanHoa(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFC).replaceAll("[\\s\\p{Z}]+", " ").strip();
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.BENH_NHAN_KHONG_TON_TAI);
    }
}
