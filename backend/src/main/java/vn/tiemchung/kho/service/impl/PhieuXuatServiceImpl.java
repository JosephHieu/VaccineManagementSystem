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
import vn.tiemchung.common.util.Chuoi;
import vn.tiemchung.common.util.RangBuoc;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.kho.dto.LyDoXuat;
import vn.tiemchung.kho.dto.request.XuatKhoRequest;
import vn.tiemchung.kho.dto.response.PhieuXuatResponse;
import vn.tiemchung.kho.dto.response.XuatKhoResponse;
import vn.tiemchung.kho.entity.LoVacXin;
import vn.tiemchung.kho.entity.PhieuXuat;
import vn.tiemchung.kho.repository.LoVacXinRepository;
import vn.tiemchung.kho.repository.PhieuXuatRepository;
import vn.tiemchung.kho.service.PhieuXuatService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class PhieuXuatServiceImpl implements PhieuXuatService {

    private final PhieuXuatRepository phieuXuat;
    private final LoVacXinRepository loVacXin;
    private final LoResponses responses;

    @Override
    public XuatKhoResponse xuat(XuatKhoRequest yeuCau, UUID maNguoi) {
        // Khóa dòng, nên người xuất sau đọc được số liều còn lại sau người trước
        LoVacXin lo = loVacXin.timDeSua(yeuCau.maLo())
                .orElseThrow(() -> new AppException(ErrorCode.LO_KHONG_TON_TAI));
        PhieuXuat phieu = new PhieuXuat(phieuXuat.soTiepTheo(), yeuCau.maYeuCau(), lo.getMaLo(), maNguoi,
                yeuCau.soLuong());
        datLyDo(phieu, lo, yeuCau);
        // Lưu phiếu trước khi trừ: yêu cầu gửi lại phải nhận PHIEU_DA_LAP, không phải KHONG_DU_TON
        phieuXuat.save(phieu);
        ghiNgay();
        lo.truTon(yeuCau.soLuong());
        log.info("Xuất kho thành công soPhieu={} maLo={} soLuong={} lyDo={}", phieu.getSoPhieu(), lo.getMaLo(),
                phieu.getSoLuong(), phieu.getLyDo());
        return new XuatKhoResponse(phieu.getMaPhieuXuat(), phieu.getSoPhieu(), lo.getMaLo(), lo.getSoLo(),
                phieu.getSoLuong(), lo.getSoLuong());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PhieuXuatResponse> tim(String tuKhoa, LyDoXuat lyDo, Pageable trang) {
        return PageResponse.from(
                phieuXuat.tim(TimKiem.mauChua(tuKhoa), lyDo, TimKiem.trangKhongSapXep(trang)));
    }

    @Override
    @Transactional(readOnly = true)
    public PhieuXuatResponse xemTheoYeuCau(UUID maYeuCau) {
        return phieuXuat.timTheoYeuCau(maYeuCau)
                .orElseThrow(() -> new AppException(ErrorCode.PHIEU_XUAT_KHONG_TON_TAI));
    }

    private void datLyDo(PhieuXuat phieu, LoVacXin lo, XuatKhoRequest yeuCau) {
        String noiNhan = Chuoi.boTrong(yeuCau.noiNhan());
        String ghiChu = Chuoi.boTrong(yeuCau.ghiChu());
        switch (yeuCau.lyDo()) {
            case CHUYEN_DI -> {
                if (lo.getHanSuDung().isBefore(responses.homNay())) {
                    throw new AppException(ErrorCode.LO_HET_HAN_KHONG_CHUYEN, "lyDo");
                }
                if (noiNhan == null) {
                    throw new AppException(ErrorCode.THIEU_NOI_NHAN, "noiNhan");
                }
            }
            case TRA_NHA_CUNG_CAP -> {
                if (yeuCau.maNhaCungCap() == null) {
                    throw new AppException(ErrorCode.VALIDATION_ERROR, "maNhaCungCap");
                }
                if (!yeuCau.maNhaCungCap().equals(lo.getNhaCungCap().getMaNhaCungCap())) {
                    throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
                }
                // Chép tên lại, để sau này đổi tên nhà cung cấp thì phiếu cũ không đổi
                noiNhan = lo.getNhaCungCap().getTenNhaCungCap();
            }
            case HUY -> {
                if (ghiChu == null) {
                    throw new AppException(ErrorCode.THIEU_GHI_CHU, "ghiChu");
                }
            }
        }
        phieu.datLyDo(yeuCau.lyDo(), noiNhan, ghiChu);
    }

    private void ghiNgay() {
        try {
            phieuXuat.flush();
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "uq_phieu_xuat_yeu_cau")) {
                throw new AppException(ErrorCode.PHIEU_DA_LAP);
            }
            throw e;
        }
    }
}
