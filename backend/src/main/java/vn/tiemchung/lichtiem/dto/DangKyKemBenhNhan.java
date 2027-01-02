package vn.tiemchung.lichtiem.dto;

import vn.tiemchung.benhnhan.entity.BenhNhan;
import vn.tiemchung.lichtiem.entity.ChiTietDkTiem;

/** Kết quả truy vấn, chỉ dùng trong service. */
public record DangKyKemBenhNhan(ChiTietDkTiem dangKy, BenhNhan benhNhan) {
}
