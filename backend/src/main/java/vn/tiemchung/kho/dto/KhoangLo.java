package vn.tiemchung.kho.dto;

import java.time.LocalDate;

/** Điều kiện truy vấn tương ứng với một tình trạng lô; tính cả hai đầu. */
public record KhoangLo(int itNhat, int nhieuNhat, LocalDate tuNgay, LocalDate denNgay) {

    private static final LocalDate DAU = LocalDate.of(1, 1, 1);
    private static final LocalDate CUOI = LocalDate.of(9999, 12, 31);

    /** @param tinhTrang null là mọi lô */
    public static KhoangLo cua(TinhTrangLo tinhTrang, LocalDate homNay) {
        LocalDate nguong = homNay.plusDays(TinhTrangLo.NGUONG_SAP_HET_HAN);
        return switch (tinhTrang) {
            case null -> new KhoangLo(0, Integer.MAX_VALUE, DAU, CUOI);
            case HET_HANG -> new KhoangLo(0, 0, DAU, CUOI);
            case HET_HAN -> new KhoangLo(1, Integer.MAX_VALUE, DAU, homNay.minusDays(1));
            case SAP_HET_HAN -> new KhoangLo(1, Integer.MAX_VALUE, homNay, nguong);
            case CON_HAN -> new KhoangLo(1, Integer.MAX_VALUE, nguong.plusDays(1), CUOI);
        };
    }
}
