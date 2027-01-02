package vn.tiemchung.lichtiem.service.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.benhnhan.dto.response.HoSoResponse;
import vn.tiemchung.benhnhan.service.HoSoService;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.RangBuoc;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.lichtiem.dto.DangKyKemLich;
import vn.tiemchung.lichtiem.dto.DotKemThongTin;
import vn.tiemchung.lichtiem.dto.LichCungVacXin;
import vn.tiemchung.lichtiem.dto.LoaiThu;
import vn.tiemchung.lichtiem.dto.LyDoKhongChon;
import vn.tiemchung.lichtiem.dto.NhomLichHen;
import vn.tiemchung.lichtiem.dto.ThuDangKyEvent;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;
import vn.tiemchung.lichtiem.dto.TrangThaiLich;
import vn.tiemchung.lichtiem.dto.request.DangKyTiemRequest;
import vn.tiemchung.lichtiem.dto.request.DoiTrangThaiDangKyRequest;
import vn.tiemchung.lichtiem.dto.response.DotTiemResponse;
import vn.tiemchung.lichtiem.dto.response.HoSoDangKyResponse;
import vn.tiemchung.lichtiem.dto.response.LichHenResponse;
import vn.tiemchung.lichtiem.entity.ChiTietDkTiem;
import vn.tiemchung.lichtiem.entity.LichTiemChung;
import vn.tiemchung.lichtiem.mapper.LichTiemMapper;
import vn.tiemchung.lichtiem.repository.ChiTietDkTiemRepository;
import vn.tiemchung.lichtiem.repository.LichTiemRepository;
import vn.tiemchung.lichtiem.service.DangKyTiemService;
import vn.tiemchung.vacxin.service.VacXinService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class DangKyTiemServiceImpl implements DangKyTiemService {

    private final LichTiemRepository lichTiem;
    private final ChiTietDkTiemRepository dangKy;
    private final HoSoService hoSo;
    private final VacXinService vacXin;
    private final LichTiemMapper mapper;
    private final ApplicationEventPublisher suKien;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DotTiemResponse> dotSapToi(UUID maVacXin, Pageable trang) {
        return PageResponse.from(lichTiem.dotNhanDangKy(maVacXin, homNay(), TimKiem.trangKhongSapXep(trang))
                .map(this::dotTiem));
    }

    @Override
    @Transactional(readOnly = true)
    public DotTiemResponse xemDot(UUID maLichTiem) {
        return dotTiem(lichTiem.timDot(maLichTiem).orElseThrow(DangKyTiemServiceImpl::khongCoDot));
    }

    private DotTiemResponse dotTiem(DotKemThongTin d) {
        return mapper.toDotTiem(d, d.tinhTrang(homNay()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<HoSoDangKyResponse> hoSoChoDot(UUID maTaiKhoan, UUID maLichTiem, Pageable trang) {
        LichTiemChung lich = lichTiem.findById(maLichTiem).orElseThrow(DangKyTiemServiceImpl::khongCoDot);
        PageResponse<HoSoResponse> cacHoSo = hoSo.danhSach(maTaiKhoan, trang);
        Map<UUID, List<LichCungVacXin>> daCo = dangKy
                .lichCungVacXin(cacHoSo.items().stream().map(HoSoResponse::maBenhNhan).toList(), lich.getMaVacXin(),
                        homNay()).stream()
                .collect(Collectors.groupingBy(LichCungVacXin::maBenhNhan));
        return new PageResponse<>(cacHoSo.items().stream()
                .map(h -> hoSoChoDot(h, lich, daCo.getOrDefault(h.maBenhNhan(), List.of()))).toList(),
                cacHoSo.page(), cacHoSo.size(), cacHoSo.totalItems(), cacHoSo.totalPages());
    }

    private HoSoDangKyResponse hoSoChoDot(HoSoResponse h, LichTiemChung lich, List<LichCungVacXin> daCo) {
        boolean trongDotNay = daCo.stream().anyMatch(l -> l.maLichTiem().equals(lich.getMaLichTiem()));
        return mapper.toHoSoDangKy(h, lich.tuoiThangKhiTiem(h.ngaySinh()),
                trongDotNay ? LyDoKhongChon.DA_DANG_KY : lich.lyDoSaiTuoi(h.ngaySinh()),
                daCo.stream().filter(l -> !l.maLichTiem().equals(lich.getMaLichTiem())).map(LichCungVacXin::ngayTiem)
                        .toList());
    }

    @Override
    public LichHenResponse dangKy(UUID maTaiKhoan, DangKyTiemRequest yeuCau) {
        // Khóa đợt trước tiên: từ đây đến hết transaction không ai khác đăng ký, hủy hay sửa được đợt này
        LichTiemChung lich = lichTiem.timDeSua(yeuCau.maLichTiem()).orElseThrow(DangKyTiemServiceImpl::khongCoDot);
        if (lich.getTrangThai() == TrangThaiLich.DA_HUY) {
            throw new AppException(ErrorCode.LICH_TIEM_DA_HUY);
        }
        if (!lich.conHanDangKy(homNay())) {
            throw new AppException(ErrorCode.HET_HAN_DANG_KY);
        }
        // Chưa ai đăng ký thì Admin còn đổi được cả vắc xin và ngày: khách phải xem lại rồi mới xác nhận
        if (lich.getPhienBan() != yeuCau.phienBan()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        vacXin.kiemTraDangDung(lich.getMaVacXin());
        HoSoResponse nguoiTiem = hoSo.khoaDeDangKy(maTaiKhoan, yeuCau.maBenhNhan());
        if (lich.lyDoSaiTuoi(nguoiTiem.ngaySinh()) != null) {
            throw new AppException(ErrorCode.TUOI_KHONG_PHU_HOP, "maBenhNhan");
        }
        ChiTietDkTiem moi = luu(ChiTietDkTiem.dangKy(lich, nguoiTiem.maBenhNhan()));
        // Lưu rồi mới đếm, để người bấm hai lần vào chỗ cuối được báo là đã đăng ký, không phải là hết chỗ
        if (dangKy.demGiuCho(lich.getMaLichTiem()) > lich.getSoLuongNguoiTiem()) {
            throw new AppException(ErrorCode.DOT_TIEM_HET_CHO);
        }
        if (!Boolean.TRUE.equals(yeuCau.xacNhanTrungVacXin()) && coDotKhacCungVacXin(lich, nguoiTiem.maBenhNhan())) {
            throw new AppException(ErrorCode.CO_LICH_CUNG_VAC_XIN);
        }
        baoKhach(LoaiThu.DANG_KY, moi);
        dangKy.flush();
        log.info("Đăng ký tiêm maDangKy={} maLichTiem={} maBenhNhan={}", moi.getMaChiTietDkTiem(),
                lich.getMaLichTiem(), nguoiTiem.maBenhNhan());
        return lichHen(moi.getMaChiTietDkTiem());
    }

    /** QT-02: để database quyết định. */
    private ChiTietDkTiem luu(ChiTietDkTiem moi) {
        try {
            return dangKy.saveAndFlush(moi);
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "ux_dang_ky_mot_lan")) {
                throw new AppException(ErrorCode.DA_DANG_KY_DOT_NAY, "maBenhNhan");
            }
            throw e;
        }
    }

    private boolean coDotKhacCungVacXin(LichTiemChung lich, UUID maBenhNhan) {
        return dangKy.lichCungVacXin(List.of(maBenhNhan), lich.getMaVacXin(), homNay()).stream()
                .anyMatch(l -> !l.maLichTiem().equals(lich.getMaLichTiem()));
    }

    @Override
    public LichHenResponse doiTrangThai(UUID maTaiKhoan, UUID maDangKy, DoiTrangThaiDangKyRequest yeuCau) {
        if (yeuCau.trangThai() != TrangThaiDangKy.DA_HUY) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "trangThai");
        }
        UUID maLich = dangKy.timLichCuaTaiKhoan(maDangKy, maTaiKhoan).orElseThrow(DangKyTiemServiceImpl::khongCoDangKy);
        LichTiemChung lich = lichTiem.timDeSua(maLich).orElseThrow(DangKyTiemServiceImpl::khongCoDot);
        // Đọc sau khi khóa đợt, vì trung tâm có thể vừa hủy cả đợt
        ChiTietDkTiem d = dangKy.findById(maDangKy).orElseThrow(DangKyTiemServiceImpl::khongCoDangKy);
        if (d.getTrangThai() == TrangThaiDangKy.DA_HUY) {
            throw new AppException(ErrorCode.DANG_KY_DA_HUY);
        }
        if (!huyDuoc(d, lich)) {
            throw new AppException(ErrorCode.HET_HAN_HUY_DANG_KY);
        }
        d.huy();
        baoKhach(LoaiThu.KHACH_HUY, d);
        dangKy.flush();
        log.info("Khách hủy đăng ký tiêm maDangKy={} maLichTiem={}", maDangKy, maLich);
        return lichHen(maDangKy);
    }

    private void baoKhach(LoaiThu loai, ChiTietDkTiem d) {
        suKien.publishEvent(new ThuDangKyEvent(loai, List.of(d.canGuiThu(loai)), null));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LichHenResponse> lichHen(UUID maTaiKhoan, NhomLichHen nhom, Pageable trang) {
        Pageable t = TimKiem.trangKhongSapXep(trang);
        return PageResponse.from((switch (nhom) {
            case SAP_TOI -> dangKy.lichHenSapToi(maTaiKhoan, homNay(), t);
            case DA_QUA -> dangKy.lichHenDaQua(maTaiKhoan, homNay(), t);
        }).map(this::lichHen));
    }

    private LichHenResponse lichHen(UUID maDangKy) {
        return lichHen(dangKy.timKemLich(maDangKy).orElseThrow(DangKyTiemServiceImpl::khongCoDangKy));
    }

    private LichHenResponse lichHen(DangKyKemLich d) {
        // Đợt đã hủy thì không có email nào mới hơn, nên loại email cho biết ai là người hủy
        boolean trungTamHuy = d.dangKy().getLoaiThu() == LoaiThu.HUY_DOT;
        return mapper.toLichHen(d, trungTamHuy, trungTamHuy ? d.lich().getLyDoHuy() : null,
                huyDuoc(d.dangKy(), d.lich()));
    }

    private boolean huyDuoc(ChiTietDkTiem d, LichTiemChung lich) {
        return d.getTrangThai() == TrangThaiDangKy.DA_DANG_KY && lich.conHanDangKy(homNay());
    }

    private LocalDate homNay() {
        return LocalDate.now(clock);
    }

    private static AppException khongCoDot() {
        return new AppException(ErrorCode.LICH_TIEM_KHONG_TON_TAI);
    }

    private static AppException khongCoDangKy() {
        return new AppException(ErrorCode.DANG_KY_KHONG_TON_TAI);
    }
}
