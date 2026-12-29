package vn.tiemchung.kho.service.impl;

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
import vn.tiemchung.common.util.Chuoi;
import vn.tiemchung.common.util.RangBuoc;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.kho.dto.request.SuaNhaCungCapRequest;
import vn.tiemchung.kho.dto.request.TaoNhaCungCapRequest;
import vn.tiemchung.kho.dto.response.NhaCungCapResponse;
import vn.tiemchung.kho.entity.NhaCungCap;
import vn.tiemchung.kho.mapper.KhoMapper;
import vn.tiemchung.kho.repository.NhaCungCapRepository;
import vn.tiemchung.kho.service.NhaCungCapService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class NhaCungCapServiceImpl implements NhaCungCapService {

    private static final Set<String> COT_SAP_XEP = Set.of("tenNhaCungCap");

    private final NhaCungCapRepository nhaCungCap;
    private final KhoMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NhaCungCapResponse> tim(String tuKhoa, Pageable trang) {
        return PageResponse.from(nhaCungCap.tim(TimKiem.mauChua(tuKhoa),
                TimKiem.trang(trang, COT_SAP_XEP, "maNhaCungCap")).map(mapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public NhaCungCapResponse xem(UUID ma) {
        return mapper.toResponse(nhaCungCap.findById(ma).orElseThrow(NhaCungCapServiceImpl::khongTimThay));
    }

    @Override
    public NhaCungCapResponse tao(TaoNhaCungCapRequest r) {
        NhaCungCap n = nhaCungCap.save(new NhaCungCap(r.tenNhaCungCap().strip(), Chuoi.boTrong(r.sdt()),
                Chuoi.boTrong(r.email()), Chuoi.boTrong(r.diaChi())));
        ghiNgay();
        log.info("Tạo nhà cung cấp maNhaCungCap={}", n.getMaNhaCungCap());
        return mapper.toResponse(n);
    }

    @Override
    public NhaCungCapResponse sua(UUID ma, SuaNhaCungCapRequest r) {
        NhaCungCap n = nhaCungCap.timDeSua(ma).orElseThrow(NhaCungCapServiceImpl::khongTimThay);
        if (n.getPhienBan() != r.phienBan()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        n.capNhatThongTin(r.tenNhaCungCap().strip(), Chuoi.boTrong(r.sdt()), Chuoi.boTrong(r.email()),
                Chuoi.boTrong(r.diaChi()));
        ghiNgay();
        log.info("Cập nhật nhà cung cấp maNhaCungCap={}", ma);
        return mapper.toResponse(n);
    }

    /** Để ràng buộc của database quyết định, nên vẫn đúng khi nhiều người cùng sửa một lúc. */
    private void ghiNgay() {
        try {
            nhaCungCap.flush();
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "uq_nha_cung_cap_ten")) {
                throw new AppException(ErrorCode.TEN_NHA_CUNG_CAP_DA_DUNG, "tenNhaCungCap");
            }
            throw e;
        }
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.NHA_CUNG_CAP_KHONG_TON_TAI);
    }
}
