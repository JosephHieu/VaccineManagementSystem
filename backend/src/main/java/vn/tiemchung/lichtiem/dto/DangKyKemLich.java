package vn.tiemchung.lichtiem.dto;

import vn.tiemchung.benhnhan.entity.BenhNhan;
import vn.tiemchung.lichtiem.entity.ChiTietDkTiem;
import vn.tiemchung.lichtiem.entity.LichTiemChung;

/** Kết quả truy vấn, chỉ dùng trong service. */
public record DangKyKemLich(ChiTietDkTiem dangKy, LichTiemChung lich, BenhNhan benhNhan, String tenVacXin) {
}
