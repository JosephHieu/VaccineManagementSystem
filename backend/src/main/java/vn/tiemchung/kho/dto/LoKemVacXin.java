package vn.tiemchung.kho.dto;

import vn.tiemchung.kho.entity.LoVacXin;

/** Kết quả truy vấn, chỉ dùng trong service. */
public record LoKemVacXin(LoVacXin lo, String maHienThi, String tenVacXin) {
}
