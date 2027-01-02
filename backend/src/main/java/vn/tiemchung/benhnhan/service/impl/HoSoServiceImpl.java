package vn.tiemchung.benhnhan.service.impl;

import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.benhnhan.dto.ThongTinBenhNhan;
import vn.tiemchung.benhnhan.dto.request.SuaLienHeRequest;
import vn.tiemchung.benhnhan.dto.request.ThemHoSoRequest;
import vn.tiemchung.benhnhan.dto.response.HoSoResponse;
import vn.tiemchung.benhnhan.entity.BenhNhan;
import vn.tiemchung.benhnhan.mapper.BenhNhanMapper;
import vn.tiemchung.benhnhan.repository.BenhNhanRepository;
import vn.tiemchung.benhnhan.service.HoSoService;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.TimKiem;

/** Log chỉ ghi UUID, không ghi thông tin bệnh nhân. */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class HoSoServiceImpl implements HoSoService {

    private static final Set<String> COT_SAP_XEP = Set.of("maHienThi", "tenBenhNhan", "ngaySinh");
    /** Q31 */
    private static final int SO_HO_SO_TOI_DA = 10;

    private final BenhNhanRepository benhNhan;
    private final BenhNhanMapper mapper;
    private final QuyTacHoSo quyTac;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<HoSoResponse> danhSach(UUID maTaiKhoan, Pageable trang) {
        return PageResponse.from(benhNhan
                .findByMaTaiKhoan(maTaiKhoan, TimKiem.trang(trang, COT_SAP_XEP, "maBenhNhan"))
                .map(this::hoSo));
    }

    @Override
    @Transactional(readOnly = true)
    public HoSoResponse xem(UUID maTaiKhoan, UUID ma) {
        return hoSo(benhNhan.findByMaBenhNhanAndMaTaiKhoan(ma, maTaiKhoan).orElseThrow(HoSoServiceImpl::khongTimThay));
    }

    @Override
    public HoSoResponse khoaDeDangKy(UUID maTaiKhoan, UUID ma) {
        return hoSo(benhNhan.timCuaTaiKhoanDeSua(ma, maTaiKhoan).orElseThrow(HoSoServiceImpl::khongTimThay));
    }

    @Override
    public HoSoResponse them(UUID maTaiKhoan, ThemHoSoRequest yeuCau) {
        ThongTinBenhNhan r = quyTac.kiemTra(mapper.toThongTin(yeuCau));
        benhNhan.khoaDeDem(maTaiKhoan);
        if (benhNhan.countByMaTaiKhoan(maTaiKhoan) >= SO_HO_SO_TOI_DA) {
            throw new AppException(ErrorCode.DA_DU_HO_SO);
        }
        // Nhân viên đang tạo cùng người này thì phải thấy được hồ sơ của khách (Q27)
        benhNhan.khoaDeDoTrung(r.tenBenhNhan(), r.ngaySinh());
        if (!Boolean.TRUE.equals(yeuCau.xacNhanKhongTrung())
                && benhNhan.coTrungTrongTaiKhoan(maTaiKhoan, r.tenBenhNhan(), r.ngaySinh())) {
            throw new AppException(ErrorCode.HO_SO_CO_THE_TRUNG);
        }
        BenhNhan b = new BenhNhan(benhNhan.soThuTuMoi());
        b.capNhatThongTin(r.tenBenhNhan(), r.ngaySinh(), r.gioiTinh(), r.nguoiGiamHo(), r.diaChi(), r.sdt());
        b.ganTaiKhoan(maTaiKhoan);
        benhNhan.save(b);
        log.info("Khách thêm hồ sơ maBenhNhan={}", b.getMaBenhNhan());
        return hoSo(b);
    }

    @Override
    public HoSoResponse suaLienHe(UUID maTaiKhoan, UUID ma, SuaLienHeRequest yeuCau) {
        BenhNhan b = benhNhan.timCuaTaiKhoanDeSua(ma, maTaiKhoan).orElseThrow(HoSoServiceImpl::khongTimThay);
        if (b.getPhienBan() != yeuCau.phienBan()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        ThongTinBenhNhan r = quyTac.kiemTra(new ThongTinBenhNhan(b.getTenBenhNhan(), b.getNgaySinh(), b.getGioiTinh(),
                yeuCau.nguoiGiamHo(), yeuCau.diaChi(), yeuCau.sdt()));
        b.capNhatLienHe(r.nguoiGiamHo(), r.diaChi(), r.sdt());
        log.info("Khách sửa thông tin liên hệ maBenhNhan={}", ma);
        return hoSo(b);
    }

    private HoSoResponse hoSo(BenhNhan b) {
        return mapper.toHoSo(b, quyTac.tuoiThang(b.getNgaySinh()));
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.HO_SO_KHONG_TON_TAI);
    }
}
