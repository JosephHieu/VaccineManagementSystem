package vn.tiemchung.benhnhan.service.impl;

import java.time.LocalDate;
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

    private final BenhNhanRepository benhNhan;
    private final BenhNhanMapper mapper;
    private final TaiKhoanService taiKhoan;
    private final QuyTacHoSo quyTac;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BenhNhanResponse> tim(String tuKhoa, Pageable trang) {
        String tu = QuyTacHoSo.chuanHoa(tuKhoa);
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
                .timTrung(QuyTacHoSo.chuanHoa(tenBenhNhan), ngaySinh, TimKiem.trang(trang, COT_SAP_XEP, "maBenhNhan"))
                .map(this::dong));
    }

    private BenhNhanResponse dong(BenhNhan b) {
        return mapper.toResponse(b, quyTac.tuoiThang(b.getNgaySinh()));
    }

    @Override
    @Transactional(readOnly = true)
    public BenhNhanChiTietResponse xem(UUID ma) {
        return chiTiet(benhNhan.findById(ma).orElseThrow(BenhNhanServiceImpl::khongTimThay));
    }

    @Override
    public BenhNhanChiTietResponse tao(TaoBenhNhanRequest yeuCau) {
        ThongTinBenhNhan thongTin = quyTac.kiemTra(mapper.toThongTin(yeuCau));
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
        ThongTinBenhNhan thongTin = quyTac.kiemTra(mapper.toThongTin(yeuCau));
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

    private static void ganThongTin(BenhNhan b, ThongTinBenhNhan r) {
        b.capNhatThongTin(r.tenBenhNhan(), r.ngaySinh(), r.gioiTinh(), r.nguoiGiamHo(), r.diaChi(), r.sdt());
    }

    private BenhNhanChiTietResponse chiTiet(BenhNhan b) {
        var khach = b.getMaTaiKhoan() == null ? null : taiKhoan.tomTat(b.getMaTaiKhoan());
        return mapper.toChiTiet(b, quyTac.tuoiThang(b.getNgaySinh()), khach);
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.BENH_NHAN_KHONG_TON_TAI);
    }
}
