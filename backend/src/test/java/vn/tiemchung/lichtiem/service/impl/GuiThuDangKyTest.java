package vn.tiemchung.lichtiem.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.QueryTimeoutException;
import vn.tiemchung.lichtiem.dto.LoaiThu;
import vn.tiemchung.lichtiem.dto.ThuCanGui;
import vn.tiemchung.lichtiem.dto.ThuDangKyEvent;
import vn.tiemchung.lichtiem.repository.ChiTietDkTiemRepository;

/** Nội dung và người nhận được kiểm tra ở DangKyTiemControllerTest; ở đây chỉ xét cách chạy hết một đợt đông người. */
class GuiThuDangKyTest {

    private static final Instant DAU = Instant.parse("2027-01-02T00:00:00Z");

    private final ChiTietDkTiemRepository dangKy = mock();
    private final Clock clock = mock();
    private final GuiThuDangKy guiThu = new GuiThuDangKy(dangKy, mock(), mock(), mock(), clock);

    private final ThuCanGui mot = thu();
    private final ThuCanGui hai = thu();
    private final ThuCanGui ba = thu();

    private static ThuCanGui thu() {
        return new ThuCanGui(UUID.randomUUID(), UUID.randomUUID());
    }

    private void gui() {
        guiThu.gui(new ThuDangKyEvent(LoaiThu.HUY_DOT, List.of(mot, hai, ba), null));
    }

    @Test
    void QT10_loiOMotNguoiThiNguoiSauVanDuocXuLy() {
        when(clock.instant()).thenReturn(DAU);
        when(dangKy.timKemLich(any())).thenReturn(Optional.empty());
        when(dangKy.timKemLich(mot.maDangKy())).thenThrow(new QueryTimeoutException("thử"));
        gui();
        verify(dangKy).timKemLich(hai.maDangKy());
        verify(dangKy).timKemLich(ba.maDangKy());
        verify(dangKy, never()).lamMoiThuDangCho(any(), any(), any());
    }

    /** Q43: gửi lâu thì người chưa đến lượt không bị coi là chưa báo được; làm mới lỗi thì vẫn gửi tiếp. */
    @Test
    void QT10_guiLauThiLamMoiCacEmailConCho() {
        Instant sau = DAU.plusSeconds(60);
        when(clock.instant()).thenReturn(DAU, DAU, sau, sau.plusSeconds(59));
        when(dangKy.timKemLich(any())).thenReturn(Optional.empty());
        doThrow(new QueryTimeoutException("thử")).when(dangKy).lamMoiThuDangCho(any(), any(), any());
        gui();
        verify(dangKy).lamMoiThuDangCho(List.of(hai.maDangKy(), ba.maDangKy()), List.of(hai.maThu(), ba.maThu()), sau);
        verify(dangKy).timKemLich(hai.maDangKy());
        verify(dangKy).timKemLich(ba.maDangKy());
    }
}
