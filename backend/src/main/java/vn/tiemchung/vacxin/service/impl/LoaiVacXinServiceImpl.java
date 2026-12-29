package vn.tiemchung.vacxin.service.impl;

import java.util.Set;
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
import vn.tiemchung.vacxin.dto.request.LuuLoaiVacXinRequest;
import vn.tiemchung.vacxin.dto.response.LoaiVacXinResponse;
import vn.tiemchung.vacxin.entity.LoaiVacXin;
import vn.tiemchung.vacxin.mapper.VacXinMapper;
import vn.tiemchung.vacxin.repository.LoaiVacXinRepository;
import vn.tiemchung.vacxin.service.LoaiVacXinService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class LoaiVacXinServiceImpl implements LoaiVacXinService {

    private static final Set<String> COT_SAP_XEP = Set.of("tenLoaiVacXin");

    private final LoaiVacXinRepository loaiVacXin;
    private final VacXinMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoaiVacXinResponse> danhSach(Pageable trang) {
        return PageResponse.from(loaiVacXin.findAll(TimKiem.trang(trang, COT_SAP_XEP, "maLoaiVacXin"))
                .map(mapper::toResponse));
    }

    @Override
    public LoaiVacXinResponse tao(LuuLoaiVacXinRequest yeuCau) {
        LoaiVacXin l = loaiVacXin.save(new LoaiVacXin(yeuCau.tenLoaiVacXin().strip()));
        ghiNgay();
        log.info("Tạo loại vắc xin maLoaiVacXin={}", l.getMaLoaiVacXin());
        return mapper.toResponse(l);
    }

    @Override
    public LoaiVacXinResponse doiTen(UUID ma, LuuLoaiVacXinRequest yeuCau) {
        LoaiVacXin l = layDeSua(ma);
        l.doiTen(yeuCau.tenLoaiVacXin().strip());
        ghiNgay();
        log.info("Đổi tên loại vắc xin maLoaiVacXin={}", ma);
        return mapper.toResponse(l);
    }

    @Override
    public void xoa(UUID ma) {
        loaiVacXin.delete(layDeSua(ma));
        ghiNgay();
        log.info("Xóa loại vắc xin maLoaiVacXin={}", ma);
    }

    /** Để ràng buộc của database quyết định, nên vẫn đúng khi nhiều người cùng sửa một lúc. */
    private void ghiNgay() {
        try {
            loaiVacXin.flush();
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "uq_loai_vac_xin_ten")) {
                throw new AppException(ErrorCode.TEN_LOAI_VAC_XIN_DA_DUNG, "tenLoaiVacXin");
            }
            if (RangBuoc.biViPham(e, "fk_vac_xin_loai")) {
                throw new AppException(ErrorCode.LOAI_VAC_XIN_DANG_DUNG);
            }
            throw e;
        }
    }

    /** Khóa dòng, để hai người cùng xóa hay đổi tên thì người sau nhận 404 thay vì lỗi hệ thống. */
    private LoaiVacXin layDeSua(UUID ma) {
        return loaiVacXin.timDeSua(ma).orElseThrow(() -> new AppException(ErrorCode.LOAI_VAC_XIN_KHONG_TON_TAI));
    }
}
