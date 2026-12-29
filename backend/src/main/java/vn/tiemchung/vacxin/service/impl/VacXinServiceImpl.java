package vn.tiemchung.vacxin.service.impl;

import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.util.Chuoi;
import vn.tiemchung.common.util.RangBuoc;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.vacxin.dto.ThongTinVacXin;
import vn.tiemchung.vacxin.dto.request.SuaVacXinRequest;
import vn.tiemchung.vacxin.dto.request.TaoVacXinRequest;
import vn.tiemchung.vacxin.dto.response.VacXinResponse;
import vn.tiemchung.vacxin.dto.response.VacXinTraCuuResponse;
import vn.tiemchung.vacxin.entity.LoaiVacXin;
import vn.tiemchung.vacxin.entity.VacXin;
import vn.tiemchung.vacxin.mapper.VacXinMapper;
import vn.tiemchung.vacxin.repository.LoaiVacXinRepository;
import vn.tiemchung.vacxin.repository.VacXinRepository;
import vn.tiemchung.vacxin.service.VacXinService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class VacXinServiceImpl implements VacXinService {

    private static final Set<String> COT_SAP_XEP = Set.of("maHienThi", "tenVacXin", "donGia");

    private final VacXinRepository vacXin;
    private final LoaiVacXinRepository loaiVacXin;
    private final VacXinMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VacXinTraCuuResponse> traCuu(String tuKhoa, UUID maLoai, Pageable trang) {
        return PageResponse.from(timTrang(tuKhoa, maLoai, true, trang).map(mapper::toTraCuu));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VacXinResponse> tim(String tuKhoa, UUID maLoai, Boolean trangThai, Pageable trang) {
        return PageResponse.from(timTrang(tuKhoa, maLoai, trangThai, trang).map(mapper::toResponse));
    }

    private Page<VacXin> timTrang(String tuKhoa, UUID maLoai, Boolean trangThai, Pageable trang) {
        return vacXin.tim(TimKiem.mauChua(tuKhoa), maLoai, trangThai, TimKiem.trang(trang, COT_SAP_XEP, "maVacXin"));
    }

    @Override
    @Transactional(readOnly = true)
    public VacXinResponse xem(UUID ma) {
        return mapper.toResponse(vacXin.timKemLoai(ma).orElseThrow(VacXinServiceImpl::khongTimThay));
    }

    @Override
    public VacXinResponse tao(TaoVacXinRequest yeuCau) {
        ThongTinVacXin thongTin = mapper.toThongTin(yeuCau);
        LoaiVacXin loai = kiemTra(thongTin);
        VacXin v = new VacXin(vacXin.soThuTuMoi());
        ganThongTin(v, loai, thongTin);
        vacXin.save(v);
        ghiNgay();
        log.info("Tạo vắc xin maVacXin={} donGia={}", v.getMaVacXin(), v.getDonGia());
        return mapper.toResponse(v);
    }

    @Override
    public VacXinResponse sua(UUID ma, SuaVacXinRequest yeuCau) {
        VacXin v = layDeSua(ma);
        if (v.getPhienBan() != yeuCau.phienBan()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        ThongTinVacXin thongTin = mapper.toThongTin(yeuCau);
        var giaCu = v.getDonGia();
        ganThongTin(v, kiemTra(thongTin), thongTin);
        ghiNgay();
        log.info("Cập nhật vắc xin maVacXin={} giaCu={} giaMoi={}", ma, giaCu, v.getDonGia());
        return mapper.toResponse(v);
    }

    @Override
    public VacXinResponse ngungSuDung(UUID ma) {
        VacXin v = layDeSua(ma);
        v.ngungSuDung();
        log.info("Ngừng sử dụng vắc xin maVacXin={}", ma);
        return mapper.toResponse(v);
    }

    @Override
    public VacXinResponse suDungLai(UUID ma) {
        VacXin v = layDeSua(ma);
        v.suDungLai();
        log.info("Sử dụng lại vắc xin maVacXin={}", ma);
        return mapper.toResponse(v);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void kiemTraDangDung(UUID ma) {
        if (!vacXin.timDeDung(ma).map(VacXin::isTrangThai).orElse(false)) {
            throw new AppException(ErrorCode.VAC_XIN_NGUNG_SU_DUNG, "maVacXin");
        }
    }

    /** @return loại vắc xin đã chọn */
    private LoaiVacXin kiemTra(ThongTinVacXin r) {
        if (r.tuoiToiDaThang() != null && r.tuoiToiDaThang() < r.tuoiToiThieuThang()) {
            throw new AppException(ErrorCode.TUOI_TOI_DA_CHUA_DUNG, "tuoiToiDaThang");
        }
        return loaiVacXin.findById(r.maLoaiVacXin()).orElseThrow(VacXinServiceImpl::loaiChuaDung);
    }

    private static void ganThongTin(VacXin v, LoaiVacXin loai, ThongTinVacXin r) {
        v.capNhatThongTin(loai, r.tenVacXin().strip(), r.phongNguaBenh().strip(), Chuoi.boTrong(r.hamLuong()),
                Chuoi.boTrong(r.dieuKienBaoQuan()));
        v.datDoTuoi(Chuoi.boTrong(r.doTuoiTiemChung()), r.tuoiToiThieuThang(), r.tuoiToiDaThang());
        v.datGia(r.donGia());
    }

    /** Để ràng buộc của database quyết định, nên vẫn đúng khi nhiều người cùng sửa một lúc. */
    private void ghiNgay() {
        try {
            vacXin.flush();
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "uq_vac_xin_ten_ham_luong")) {
                throw new AppException(ErrorCode.VAC_XIN_DA_CO, "tenVacXin");
            }
            // Loại vừa bị người khác xóa sau khi kiểm tra
            if (RangBuoc.biViPham(e, "fk_vac_xin_loai")) {
                throw loaiChuaDung();
            }
            throw e;
        }
    }

    private VacXin layDeSua(UUID ma) {
        return vacXin.timDeSua(ma).orElseThrow(VacXinServiceImpl::khongTimThay);
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.VAC_XIN_KHONG_TON_TAI);
    }

    private static AppException loaiChuaDung() {
        return new AppException(ErrorCode.LOAI_VAC_XIN_CHUA_DUNG, "maLoaiVacXin");
    }
}
