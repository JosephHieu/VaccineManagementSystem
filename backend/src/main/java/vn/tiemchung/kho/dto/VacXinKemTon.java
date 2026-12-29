package vn.tiemchung.kho.dto;

import vn.tiemchung.vacxin.entity.VacXin;

/** Kết quả truy vấn, chỉ dùng trong service. */
public record VacXinKemTon(VacXin vacXin, long tongConHan) {
}
