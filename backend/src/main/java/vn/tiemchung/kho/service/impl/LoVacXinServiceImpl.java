package vn.tiemchung.kho.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.RangBuoc;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.kho.dto.KhoangLo;
import vn.tiemchung.kho.dto.ThongTinLo;
import vn.tiemchung.kho.dto.TinhTrangLo;
import vn.tiemchung.kho.dto.request.DieuChinhTonRequest;
import vn.tiemchung.kho.dto.request.NhapLoRequest;
import vn.tiemchung.kho.dto.request.SuaLoRequest;
import vn.tiemchung.kho.dto.response.DieuChinhTonResponse;
import vn.tiemchung.kho.dto.response.LoVacXinResponse;
import vn.tiemchung.kho.entity.DieuChinhTon;
import vn.tiemchung.kho.entity.LoVacXin;
import vn.tiemchung.kho.entity.NhaCungCap;
import vn.tiemchung.kho.mapper.KhoMapper;
import vn.tiemchung.kho.repository.DieuChinhTonRepository;
import vn.tiemchung.kho.repository.LoVacXinRepository;
import vn.tiemchung.kho.repository.NhaCungCapRepository;
import vn.tiemchung.kho.service.LoVacXinService;
import vn.tiemchung.vacxin.service.VacXinService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class LoVacXinServiceImpl implements LoVacXinService {

    /** Q19: chỉ để chặn gõ nhầm năm, không phải số liệu y tế. */
    private static final int SO_NAM_XA_NHAT = 10;

    private final LoVacXinRepository loVacXin;
    private final NhaCungCapRepository nhaCungCap;
    private final DieuChinhTonRepository dieuChinhTon;
    private final VacXinService vacXinService;
    private final KhoMapper mapper;
    private final LoResponses responses;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoVacXinResponse> tim(TinhTrangLo tinhTrang, Pageable trang) {
        return PageResponse.from(loVacXin.tim(KhoangLo.cua(tinhTrang, responses.homNay()), TimKiem.trangKhongSapXep(trang))
                .map(responses::tu));
    }

    @Override
    @Transactional(readOnly = true)
    public LoVacXinResponse xem(UUID ma) {
        return responses.tu(loVacXin.timKemVacXin(ma).orElseThrow(LoVacXinServiceImpl::khongTimThay));
    }

    @Override
    public LoVacXinResponse nhap(NhapLoRequest yeuCau) {
        ThongTinLo thongTin = mapper.toThongTin(yeuCau);
        vacXinService.kiemTraDangDung(yeuCau.maVacXin());
        if (thongTin.hanSuDung().isBefore(responses.homNay())) {
            throw new AppException(ErrorCode.LO_DA_HET_HAN, "hanSuDung");
        }
        LoVacXin lo = new LoVacXin(yeuCau.maVacXin(), yeuCau.soLuong());
        ganThongTin(lo, thongTin);
        loVacXin.save(lo);
        ghiNgay();
        log.info("Nhập kho thành công maLo={} maVacXin={} soLuong={}", lo.getMaLo(), lo.getMaVacXin(),
                lo.getSoLuong());
        return xem(lo.getMaLo());
    }

    @Override
    public LoVacXinResponse sua(UUID ma, SuaLoRequest yeuCau) {
        LoVacXin lo = layDeSua(ma);
        if (lo.getPhienBan() != yeuCau.phienBan()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        ganThongTin(lo, mapper.toThongTin(yeuCau));
        lo.danhDauDaSua();
        ghiNgay();
        log.info("Cập nhật lô maLo={}", ma);
        return xem(ma);
    }

    @Override
    public LoVacXinResponse dieuChinhTon(UUID ma, DieuChinhTonRequest yeuCau, UUID maNguoi) {
        LoVacXin lo = layDeSua(ma);
        int cu = lo.getSoLuong();
        int moi = yeuCau.soLuongMoi();
        if (cu != yeuCau.soLuongHienTai()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        if (cu == moi) {
            throw new AppException(ErrorCode.SO_LUONG_KHONG_DOI, "soLuongMoi");
        }
        lo.dieuChinhTon(moi);
        dieuChinhTon.save(new DieuChinhTon(ma, maNguoi, cu, moi, yeuCau.lyDo().strip()));
        log.info("Điều chỉnh tồn maLo={} soLuongCu={} soLuongMoi={}", ma, cu, moi);
        return xem(ma);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DieuChinhTonResponse> lichSuDieuChinh(UUID ma, Pageable trang) {
        if (!loVacXin.existsById(ma)) {
            throw khongTimThay();
        }
        return PageResponse.from(dieuChinhTon.lichSu(ma, TimKiem.trangKhongSapXep(trang)));
    }

    private void ganThongTin(LoVacXin lo, ThongTinLo r) {
        if (r.ngayNhan().isAfter(responses.homNay())) {
            throw new AppException(ErrorCode.NGAY_NHAN_TUONG_LAI, "ngayNhan");
        }
        if (r.ngayNhan().isBefore(responses.homNay().minusYears(SO_NAM_XA_NHAT))) {
            throw new AppException(ErrorCode.NGAY_NHAN_QUA_XA, "ngayNhan");
        }
        if (r.hanSuDung().isBefore(r.ngayNhan())) {
            throw new AppException(ErrorCode.HAN_TRUOC_NGAY_NHAN, "hanSuDung");
        }
        if (r.hanSuDung().isAfter(r.ngayNhan().plusYears(SO_NAM_XA_NHAT))) {
            throw new AppException(ErrorCode.HAN_QUA_XA, "hanSuDung");
        }
        NhaCungCap ncc = nhaCungCap.findById(r.maNhaCungCap())
                .orElseThrow(() -> new AppException(ErrorCode.NHA_CUNG_CAP_CHUA_DUNG, "maNhaCungCap"));
        lo.datNguonGoc(ncc, r.soLo().strip(), r.giayPhep().strip(), r.nuocSanXuat().strip(), r.giaNhap());
        lo.datNgay(r.ngayNhan(), r.hanSuDung());
    }

    /** Để ràng buộc của database quyết định, nên vẫn đúng khi hai người cùng nhập một đợt giao. */
    private void ghiNgay() {
        try {
            loVacXin.flush();
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "uq_lo_vac_xin_dot_nhap")) {
                throw new AppException(ErrorCode.LO_DA_NHAP, "soLo");
            }
            throw e;
        }
    }

    /** Khóa dòng, để hai lần đổi số lượng cùng lúc phải lần lượt chờ nhau. */
    private LoVacXin layDeSua(UUID ma) {
        return loVacXin.timDeSua(ma).orElseThrow(LoVacXinServiceImpl::khongTimThay);
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.LO_KHONG_TON_TAI);
    }
}
