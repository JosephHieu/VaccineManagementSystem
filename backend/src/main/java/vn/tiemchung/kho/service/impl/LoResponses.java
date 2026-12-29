package vn.tiemchung.kho.service.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.tiemchung.kho.dto.LoKemVacXin;
import vn.tiemchung.kho.dto.TinhTrangLo;
import vn.tiemchung.kho.dto.response.LoVacXinResponse;
import vn.tiemchung.kho.mapper.KhoMapper;

/** Đổi lô sang response kèm tình trạng tính theo hôm nay. */
@Component
@RequiredArgsConstructor
class LoResponses {

    private final KhoMapper mapper;
    private final Clock clock;

    LocalDate homNay() {
        return LocalDate.now(clock);
    }

    LoVacXinResponse tu(LoKemVacXin l) {
        LocalDate homNay = homNay();
        LocalDate han = l.lo().getHanSuDung();
        return mapper.toResponse(l, TinhTrangLo.cua(l.lo().getSoLuong(), han, homNay),
                ChronoUnit.DAYS.between(homNay, han));
    }
}
