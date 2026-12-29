package vn.tiemchung.kho.controller;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

/** Dữ liệu ở đây là số bịa để thử, không phải số liệu y tế. */
abstract class KiemThuKho extends KiemThuApi {

    static final String NCC = "/api/v1/nha-cung-cap";
    static final String LO = "/api/v1/lo-vac-xin";
    static final String TON = "/api/v1/ton-kho";
    static final String NUOC = "/api/v1/nuoc-san-xuat";
    static final String VAC_XIN = "/api/v1/quan-ly/vac-xin";

    @Autowired
    Clock clock;

    LocalDate homNay() {
        return LocalDate.now(clock);
    }

    static TrinhDuyet.PhanHoi canThanhCong(TrinhDuyet.PhanHoi kq) {
        if (kq.ma() >= 300) {
            throw new AssertionError(kq.noiDung());
        }
        return kq;
    }

    static String taoNcc(TrinhDuyet kho) {
        return canThanhCong(kho.post(NCC, Map.of("tenNhaCungCap", "NCC " + tenMoi())))
                .data().get("maNhaCungCap").asString();
    }

    String taoLoai() {
        return canThanhCong(dangNhapMoi(VaiTro.TAI_CHINH)
                .post("/api/v1/loai-vac-xin", Map.of("tenLoaiVacXin", "Loại " + tenMoi())))
                .data().get("maLoaiVacXin").asString();
    }

    String taoVacXin(String ten) {
        return taoVacXin(ten, taoLoai(), 1, null);
    }

    String taoVacXin(String ten, String maLoai, int tuThang, Integer denThang) {
        Map<String, Object> m = new HashMap<>();
        m.put("tenVacXin", ten);
        m.put("maLoaiVacXin", maLoai);
        m.put("phongNguaBenh", "Bệnh thử");
        m.put("tuoiToiThieuThang", tuThang);
        m.put("tuoiToiDaThang", denThang);
        m.put("donGia", 1000);
        return canThanhCong(dangNhapMoi(VaiTro.TAI_CHINH).post(VAC_XIN, m)).data().get("maVacXin").asString();
    }

    void ngungSuDung(String maVacXin) {
        canThanhCong(dangNhapMoi(VaiTro.TAI_CHINH)
                .put(VAC_XIN + "/" + maVacXin + "/trang-thai", Map.of("trangThai", false)));
    }

    /** Lô 100 liều, nhận hôm nay, còn hạn một năm. */
    Map<String, Object> lo(String maVacXin, String maNcc) {
        Map<String, Object> m = new HashMap<>();
        m.put("maVacXin", maVacXin);
        m.put("maNhaCungCap", maNcc);
        m.put("soLo", "LO-" + tenMoi());
        m.put("soLuong", 100);
        m.put("hanSuDung", homNay().plusYears(1).toString());
        m.put("ngayNhan", homNay().toString());
        m.put("giayPhep", "GP thử");
        m.put("nuocSanXuat", "Nước thử");
        m.put("giaNhap", 500);
        return m;
    }

    /** @return đường dẫn của lô vừa nhập */
    static String nhap(TrinhDuyet kho, Map<String, Object> yeuCau) {
        return LO + "/" + canThanhCong(kho.post(LO, yeuCau)).data().get("maLo").asString();
    }

    /** Thời gian trôi qua: API không cho nhập lô đã hết hạn. */
    void lamHetHan(String duongDanLo) {
        jdbc.sql("UPDATE lo_vac_xin SET ngay_nhan = ?, han_su_dung = ? WHERE ma_lo = ?::uuid")
                .params(homNay().minusDays(30), homNay().minusDays(1), duongDanLo.substring(LO.length() + 1))
                .update();
    }

    static Map<String, Object> dieuChinh(int hienTai, int moi) {
        return new HashMap<>(Map.of("soLuongHienTai", hienTai, "soLuongMoi", moi, "lyDo", " Gõ nhầm "));
    }
}
