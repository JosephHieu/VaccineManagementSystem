package vn.tiemchung.lichtiem.dto;

import java.time.LocalTime;
import java.util.List;

/**
 * Phát trong transaction, xử lý sau khi commit.
 *
 * @param cu giờ và địa điểm trước khi sửa, chỉ có với {@link LoaiThu#DOI_LICH}
 */
public record ThuDangKyEvent(LoaiThu loai, List<ThuCanGui> cacThu, NoiHen cu) {

    public record NoiHen(LocalTime gioBatDau, LocalTime gioKetThuc, String diaDiem) {
    }
}
