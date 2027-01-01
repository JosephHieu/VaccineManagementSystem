package vn.tiemchung.benhnhan.dto;

import java.time.LocalDate;

/** Phần chung của request tạo và sửa. Chỉ dùng trong service. */
public record ThongTinBenhNhan(
        String tenBenhNhan, LocalDate ngaySinh, GioiTinh gioiTinh, String nguoiGiamHo, String diaChi, String sdt) {
}
