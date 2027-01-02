package vn.tiemchung.lichtiem.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.Chuoi;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.kho.service.TonKhoService;
import vn.tiemchung.lichtiem.dto.LichKemThongTin;
import vn.tiemchung.lichtiem.dto.LoaiThu;
import vn.tiemchung.lichtiem.dto.NhanVienCuaLich;
import vn.tiemchung.lichtiem.dto.NhomLich;
import vn.tiemchung.lichtiem.dto.ThongTinLich;
import vn.tiemchung.lichtiem.dto.ThuDangKyEvent;
import vn.tiemchung.lichtiem.dto.ThuDangKyEvent.NoiHen;
import vn.tiemchung.lichtiem.dto.TinhTrangLich;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;
import vn.tiemchung.lichtiem.dto.TrangThaiLich;
import vn.tiemchung.lichtiem.dto.request.CanhBaoRequest;
import vn.tiemchung.lichtiem.dto.request.HuyLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.SuaLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.TaoLichTiemRequest;
import vn.tiemchung.lichtiem.dto.response.CanhBaoResponse;
import vn.tiemchung.lichtiem.dto.response.LichTiemResponse;
import vn.tiemchung.lichtiem.dto.response.NguoiDangKyResponse;
import vn.tiemchung.lichtiem.entity.ChiTietDkTiem;
import vn.tiemchung.lichtiem.entity.LichTiemChung;
import vn.tiemchung.lichtiem.mapper.LichTiemMapper;
import vn.tiemchung.lichtiem.repository.ChiTietDkTiemRepository;
import vn.tiemchung.lichtiem.repository.LichTiemRepository;
import vn.tiemchung.lichtiem.service.LichTiemService;
import vn.tiemchung.taikhoan.service.TaiKhoanService;
import vn.tiemchung.vacxin.dto.response.VacXinResponse;
import vn.tiemchung.vacxin.service.VacXinService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class LichTiemServiceImpl implements LichTiemService {

    /** Q40: chỉ để chặn gõ nhầm năm. */
    private static final int SO_NAM_XA_NHAT = 1;
    /**
     * Quá lâu mà chưa có kết quả thì máy chủ đã tắt giữa chừng, email sẽ không được gửi nữa (Q43). Đợt đông người gửi
     * lâu hơn thế, nên {@link GuiThuDangKy} làm mới thời điểm của các email còn chờ.
     */
    private static final Duration CHO_GUI_THU_TOI_DA = Duration.ofMinutes(10);

    private final LichTiemRepository lichTiem;
    private final ChiTietDkTiemRepository dangKy;
    private final VacXinService vacXin;
    private final TonKhoService tonKho;
    private final TaiKhoanService taiKhoan;
    private final LichTiemMapper mapper;
    private final ApplicationEventPublisher suKien;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LichTiemResponse> tim(String tuKhoa, NhomLich nhom, boolean thieuLieu, Pageable trang) {
        LocalDateTime bayGio = bayGio();
        var chieu = nhom == NhomLich.CHUA_KET_THUC ? Sort.Direction.ASC : Sort.Direction.DESC;
        Page<LichKemThongTin> cacLich = lichTiem.tim(TimKiem.mauChua(tuKhoa),
                nhom == NhomLich.DA_HUY ? TrangThaiLich.DA_HUY : TrangThaiLich.DANG_MO, nhom == NhomLich.DA_KET_THUC,
                thieuLieu, bayGio.toLocalDate(), bayGio.toLocalTime(), PageRequest.of(trang.getPageNumber(),
                        trang.getPageSize(), Sort.by(chieu, "ngayTiem", "gioBatDau", "maLichTiem")));
        Map<UUID, List<NhanVienCuaLich>> nhanVien = lichTiem
                .nhanVienCua(cacLich.stream().map(l -> l.lich().getMaLichTiem()).toList()).stream()
                .collect(Collectors.groupingBy(NhanVienCuaLich::maLichTiem));
        return PageResponse.from(cacLich.map(l ->
                response(l, nhanVien.getOrDefault(l.lich().getMaLichTiem(), List.of()), bayGio)));
    }

    @Override
    @Transactional(readOnly = true)
    public LichTiemResponse xem(UUID ma) {
        LichKemThongTin l = lichTiem.timKemThongTin(ma).orElseThrow(LichTiemServiceImpl::khongTimThay);
        return response(l, lichTiem.nhanVienCua(List.of(ma)), bayGio());
    }

    private LichTiemResponse response(LichKemThongTin l, List<NhanVienCuaLich> nhanVien, LocalDateTime bayGio) {
        return mapper.toResponse(l, TinhTrangLich.cua(l.lich(), bayGio), nhanVien);
    }

    @Override
    public LichTiemResponse tao(TaoLichTiemRequest yeuCau) {
        ThongTinLich thongTin = mapper.toThongTin(yeuCau);
        vacXin.kiemTraDangDung(thongTin.maVacXin());
        kiemTraDoTuoi(thongTin);
        LichTiemChung lich = LichTiemChung.moi();
        ganThongTin(lich, thongTin);
        lichTiem.saveAndFlush(lich);
        log.info("Tạo đợt tiêm maLichTiem={} maVacXin={} soLuong={}", lich.getMaLichTiem(), lich.getMaVacXin(),
                lich.getSoLuongNguoiTiem());
        return xem(lich.getMaLichTiem());
    }

    @Override
    public LichTiemResponse sua(UUID ma, SuaLichTiemRequest yeuCau) {
        LichTiemChung lich = layDeSua(ma, yeuCau.phienBan());
        ThongTinLich thongTin = mapper.toThongTin(yeuCau);
        long soDangKy = dangKy.demGiuCho(ma);
        String oDaDoi = oDoiTuongDaDoi(lich, thongTin);
        if (soDangKy > 0 && oDaDoi != null) {
            throw new AppException(ErrorCode.LICH_TIEM_DA_CO_DANG_KY, oDaDoi);
        }
        if (thongTin.soLuongNguoiTiem() < soDangKy) {
            throw new AppException(ErrorCode.SO_LUONG_DUOI_DANG_KY, "soLuongNguoiTiem");
        }
        // Chỉ kiểm tra phần vừa đổi: vắc xin ngừng sử dụng sau khi tạo đợt thì vẫn phải sửa được địa điểm, nhân viên
        if (!lich.getMaVacXin().equals(thongTin.maVacXin())) {
            vacXin.kiemTraDangDung(thongTin.maVacXin());
        }
        if (oDaDoi != null) {
            kiemTraDoTuoi(thongTin);
        }
        var noiHenCu = noiHen(lich);
        ganThongTin(lich, thongTin);
        lich.danhDauDaSua();
        if (!noiHen(lich).equals(noiHenCu)) {
            baoKhach(LoaiThu.DOI_LICH, dangKy.findByMaLichTiemAndTrangThai(ma, TrangThaiDangKy.DA_DANG_KY), noiHenCu);
        }
        lichTiem.flush();
        log.info("Cập nhật đợt tiêm maLichTiem={} soLuong={}", ma, lich.getSoLuongNguoiTiem());
        return xem(ma);
    }

    @Override
    public LichTiemResponse huy(UUID ma, HuyLichTiemRequest yeuCau) {
        LichTiemChung lich = layDeSua(ma, yeuCau.phienBan());
        if (dangKy.demGiuCho(ma) != yeuCau.soDangKy()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        lich.huy(yeuCau.lyDoHuy().strip());
        List<ChiTietDkTiem> biHuy = dangKy.findByMaLichTiemAndTrangThai(ma, TrangThaiDangKy.DA_DANG_KY);
        biHuy.forEach(ChiTietDkTiem::huy);
        baoKhach(LoaiThu.HUY_DOT, biHuy, null);
        dangKy.flush();
        log.info("Hủy đợt tiêm maLichTiem={} soDangKyDaHuy={}", ma, biHuy.size());
        return xem(ma);
    }

    private static NoiHen noiHen(LichTiemChung l) {
        return new NoiHen(l.getGioBatDau(), l.getGioKetThuc(), l.getDiaDiem());
    }

    private void baoKhach(LoaiThu loai, List<ChiTietDkTiem> cacDangKy, NoiHen cu) {
        if (!cacDangKy.isEmpty()) {
            suKien.publishEvent(
                    new ThuDangKyEvent(loai, cacDangKy.stream().map(d -> d.canGuiThu(loai)).toList(), cu));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CanhBaoResponse canhBao(CanhBaoRequest r) {
        LocalDateTime bayGio = bayGio();
        boolean coNhanVien = r.maNhanVien() != null && !r.maNhanVien().isEmpty();
        boolean coGio = r.ngayTiem() != null && r.gioBatDau() != null && r.gioKetThuc() != null;
        return new CanhBaoResponse(
                r.maVacXin() == null || r.ngayTiem() == null ? null
                        : tonKho.soLieuConHanDen(r.maVacXin(), r.ngayTiem()),
                r.maVacXin() == null ? null
                        : lichTiem.soChoChuaKetThuc(r.maVacXin(), r.truLich(), bayGio.toLocalDate(),
                                bayGio.toLocalTime()),
                coNhanVien && coGio
                        ? lichTiem.trungGio(r.maNhanVien(), r.ngayTiem(), r.gioBatDau(), r.gioKetThuc(), r.truLich())
                        : List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NguoiDangKyResponse> nguoiDangKy(UUID ma, boolean chuaBao, boolean dangGui, Pageable trang) {
        LichTiemChung lich = lichTiem.findById(ma).orElseThrow(LichTiemServiceImpl::khongTimThay);
        Instant hanCho = Instant.now().minus(CHO_GUI_THU_TOI_DA);
        return PageResponse.from(dangKy.cuaLich(ma, chuaBao, dangGui, hanCho, TimKiem.trangKhongSapXep(trang))
                .map(d -> mapper.toResponse(d, lich.tuoiThangKhiTiem(d.benhNhan().getNgaySinh()),
                        d.dangKy().chuaBaoDuoc(hanCho))));
    }

    /** Khóa dòng, để số đăng ký không đổi cho đến khi xong. */
    private LichTiemChung layDeSua(UUID ma, int phienBan) {
        LichTiemChung lich = lichTiem.timDeSua(ma).orElseThrow(LichTiemServiceImpl::khongTimThay);
        switch (TinhTrangLich.cua(lich, bayGio())) {
            case DA_HUY -> throw new AppException(ErrorCode.LICH_TIEM_DA_HUY);
            case DANG_DIEN_RA, DA_KET_THUC -> throw new AppException(ErrorCode.LICH_TIEM_DA_BAT_DAU);
            case SAP_TOI -> { }
        }
        if (lich.getPhienBan() != phienBan) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        return lich;
    }

    /** @return ô đầu tiên khác với đợt đang lưu trong các ô bị khóa khi có người đăng ký (Q35), hoặc null */
    private static String oDoiTuongDaDoi(LichTiemChung cu, ThongTinLich moi) {
        if (!cu.getMaVacXin().equals(moi.maVacXin())) {
            return "maVacXin";
        }
        if (!cu.getNgayTiem().equals(moi.ngayTiem())) {
            return "ngayTiem";
        }
        if (cu.getTuoiToiThieuThang() != moi.tuoiToiThieuThang()) {
            return "tuoiToiThieuThang";
        }
        return Objects.equals(cu.getTuoiToiDaThang(), moi.tuoiToiDaThang()) ? null : "tuoiToiDaThang";
    }

    /** Q34 */
    private void kiemTraDoTuoi(ThongTinLich r) {
        Integer den = r.tuoiToiDaThang();
        if (den != null && den < r.tuoiToiThieuThang()) {
            throw new AppException(ErrorCode.TUOI_TOI_DA_CHUA_DUNG, "tuoiToiDaThang");
        }
        VacXinResponse v = vacXin.xem(r.maVacXin());
        if (r.tuoiToiThieuThang() < v.tuoiToiThieuThang()) {
            throw new AppException(ErrorCode.TUOI_NGOAI_VAC_XIN, "tuoiToiThieuThang");
        }
        if (v.tuoiToiDaThang() != null && (den == null || den > v.tuoiToiDaThang())) {
            throw new AppException(ErrorCode.TUOI_NGOAI_VAC_XIN, "tuoiToiDaThang");
        }
    }

    private void ganThongTin(LichTiemChung lich, ThongTinLich r) {
        LocalDateTime bayGio = bayGio();
        if (!r.gioKetThuc().isAfter(r.gioBatDau())) {
            throw new AppException(ErrorCode.GIO_KET_THUC_CHUA_DUNG, "gioKetThuc");
        }
        if (r.ngayTiem().isBefore(bayGio.toLocalDate())) {
            throw new AppException(ErrorCode.LICH_TIEM_TRONG_QUA_KHU, "ngayTiem");
        }
        if (!r.ngayTiem().atTime(r.gioBatDau()).isAfter(bayGio)) {
            throw new AppException(ErrorCode.LICH_TIEM_TRONG_QUA_KHU, "gioBatDau");
        }
        if (r.ngayTiem().isAfter(bayGio.toLocalDate().plusYears(SO_NAM_XA_NHAT))) {
            throw new AppException(ErrorCode.NGAY_TIEM_QUA_XA, "ngayTiem");
        }
        taiKhoan.kiemTraNhanVienYTe(r.maNhanVien());
        lich.datDoiTuong(r.maVacXin(), r.ngayTiem(), r.tuoiToiThieuThang(), r.tuoiToiDaThang());
        lich.datToChuc(r.gioBatDau(), r.gioKetThuc(), r.diaDiem().strip(), r.soLuongNguoiTiem(),
                Chuoi.boTrong(r.ghiChu()));
        lich.phanCong(r.maNhanVien());
    }

    private LocalDateTime bayGio() {
        return LocalDateTime.now(clock);
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.LICH_TIEM_KHONG_TON_TAI);
    }
}
