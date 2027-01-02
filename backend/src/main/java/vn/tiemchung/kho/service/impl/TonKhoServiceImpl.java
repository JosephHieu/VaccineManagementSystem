package vn.tiemchung.kho.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.kho.dto.VacXinKemTon;
import vn.tiemchung.kho.dto.response.LoVacXinResponse;
import vn.tiemchung.kho.dto.response.TonKhoResponse;
import vn.tiemchung.kho.mapper.KhoMapper;
import vn.tiemchung.kho.repository.LoVacXinRepository;
import vn.tiemchung.kho.service.TonKhoService;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class TonKhoServiceImpl implements TonKhoService {

    private static final Set<String> COT_SAP_XEP = Set.of("maHienThi", "tenVacXin");

    private final LoVacXinRepository loVacXin;
    private final KhoMapper mapper;
    private final LoResponses responses;

    @Override
    public PageResponse<TonKhoResponse> tim(String tuKhoa, UUID maLoai, String nuocSanXuat, Integer tuoiThang,
            Pageable trang) {
        Page<VacXinKemTon> cacVacXin = loVacXin.tonKho(TimKiem.mauChua(tuKhoa), maLoai,
                nuocSanXuat.strip().toLowerCase(Locale.ROOT), tuoiThang, responses.homNay(),
                TimKiem.trang(trang, COT_SAP_XEP, "maVacXin"));
        List<UUID> cacMa = cacVacXin.stream().map(v -> v.vacXin().getMaVacXin()).toList();
        Map<UUID, List<LoVacXinResponse>> loTheoVacXin = loVacXin.cuaCacVacXin(cacMa).stream()
                .map(responses::tu).collect(Collectors.groupingBy(LoVacXinResponse::maVacXin));
        return PageResponse.from(cacVacXin.map(v ->
                mapper.toResponse(v, loTheoVacXin.getOrDefault(v.vacXin().getMaVacXin(), List.of()))));
    }

    @Override
    public PageResponse<String> nuocSanXuat(Pageable trang) {
        return PageResponse.from(loVacXin.cacNuocSanXuat(TimKiem.trangKhongSapXep(trang)));
    }

    @Override
    public long soLieuConHanDen(UUID maVacXin, LocalDate ngay) {
        return loVacXin.soLieuConHanDen(maVacXin, ngay);
    }
}
