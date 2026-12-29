package vn.tiemchung.vacxin.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.TrinhDuyet;

/** Dữ liệu ở đây là số bịa để thử, không phải số liệu y tế. */
abstract class KiemThuVacXin extends KiemThuApi {

    static final String LOAI = "/api/v1/loai-vac-xin";
    static final String QUAN_LY = "/api/v1/quan-ly/vac-xin";
    static final String TRA_CUU = "/api/v1/vac-xin";

    static String taoLoai(TrinhDuyet t) {
        return t.post(LOAI, Map.of("tenLoaiVacXin", "Loại " + tenMoi())).data().get("maLoaiVacXin").asString();
    }

    static Map<String, Object> vacXin(String ten, String maLoai) {
        Map<String, Object> m = new HashMap<>();
        m.put("tenVacXin", ten);
        m.put("maLoaiVacXin", maLoai);
        m.put("phongNguaBenh", "Bệnh thử");
        m.put("tuoiToiThieuThang", 1);
        m.put("donGia", 1000);
        return m;
    }

    /** @return đường dẫn quản lý của vắc xin vừa tạo */
    static String tao(TrinhDuyet t, Map<String, Object> yeuCau) {
        var kq = t.post(QUAN_LY, yeuCau);
        if (kq.ma() != 201) {
            throw new AssertionError(kq.noiDung());
        }
        return QUAN_LY + "/" + kq.data().get("maVacXin").asString();
    }

    static List<String> ten(TrinhDuyet.PhanHoi kq) {
        return kq.data().get("items").valueStream().map(v -> v.get("tenVacXin").asString()).toList();
    }
}
