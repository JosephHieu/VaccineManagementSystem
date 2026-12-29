package vn.tiemchung.kho.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

class TonKhoControllerTest extends KiemThuKho {

    private static List<String> cot(TrinhDuyet.PhanHoi kq, String ten) {
        return canThanhCong(kq).data().get("items").valueStream().map(v -> v.get(ten).asString()).toList();
    }

    private String nhapLo(TrinhDuyet kho, String maVacXin, String maNcc, String soLo, int soLuong, int conNgay) {
        var yeuCau = lo(maVacXin, maNcc);
        yeuCau.putAll(Map.of("soLo", soLo, "soLuong", soLuong, "hanSuDung", homNay().plusDays(conNgay).toString()));
        return nhap(kho, yeuCau);
    }

    @Test
    void KHO01_tongChiCongLoConHanVaDanhDauTungLo() {
        var t = dangNhapMoi(VaiTro.KHO);
        String ten = tenMoi();
        String vx = taoVacXin(ten);
        String ncc = taoNcc(t);
        String het = nhapLo(t, vx, ncc, "DA-HET-" + ten, 7, 5);
        lamHetHan(het);
        nhapLo(t, vx, ncc, "CON-" + ten, 100, 91);
        nhapLo(t, vx, ncc, "SAP-" + ten, 20, 90);
        String rong = nhapLo(t, vx, ncc, "RONG-" + ten, 3, 1);
        canThanhCong(t.post(rong + "/dieu-chinh", dieuChinh(3, 0)));

        var v = t.get(TON + "?tuKhoa=" + ten).data().get("items").get(0);
        assertThat(v.get("tongConHan").asInt()).isEqualTo(120);
        var cacLo = v.get("cacLo");
        assertThat(cacLo.valueStream().map(l -> l.get("tinhTrang").asString()))
                .containsExactly("HET_HAN", "SAP_HET_HAN", "CON_HAN", "HET_HANG");
        assertThat(cacLo.get(0).get("soNgayCon").asInt()).isEqualTo(-1);
        assertThat(cacLo.get(1).get("soNgayCon").asInt()).isEqualTo(90);

        assertThat(cot(t.get(LO + "?tinhTrang=HET_HAN&size=100"), "soLo"))
                .contains("DA-HET-" + ten).doesNotContain("SAP-" + ten, "CON-" + ten, "RONG-" + ten);
        assertThat(cot(t.get(LO + "?tinhTrang=SAP_HET_HAN&size=100"), "soLo"))
                .contains("SAP-" + ten).doesNotContain("DA-HET-" + ten, "CON-" + ten, "RONG-" + ten);
        assertThat(cot(t.get(LO + "?tinhTrang=HET_HANG&size=100"), "soLo")).contains("RONG-" + ten);
        var han = cot(t.get(LO + "?size=100&sort=giaNhap"), "hanSuDung");
        assertThat(han).isSorted();
    }

    @Test
    void KHO01_timTheoTenKhongDauMaBenhVaSoLo() {
        var t = dangNhapMoi(VaiTro.KHO);
        String duoi = tenMoi();
        String ten = "Sởi thử " + duoi;
        String vx = taoVacXin(ten);
        nhapLo(t, vx, taoNcc(t), "Lo_" + duoi, 5, 100);
        String ma = t.get(TON + "?tuKhoa=soi%20thu%20" + duoi).data().get("items").get(0).get("maHienThi").asString();
        assertThat(cot(t.get(TON + "?tuKhoa=" + ma), "tenVacXin")).contains(ten);
        assertThat(cot(t.get(TON + "?tuKhoa=lo_" + duoi), "tenVacXin")).containsExactly(ten);
        assertThat(t.get(TON + "?tuKhoa=lo%25" + duoi).data().get("totalItems").asInt()).isZero();
    }

    @Test
    void KHO01_locTheoLoaiVaNoiSanXuatVanHienDuLo() {
        var t = dangNhapMoi(VaiTro.KHO);
        String ten = tenMoi();
        String loai = taoLoai();
        String vx = taoVacXin(ten, loai, 0, null);
        taoVacXin(ten + " khác loại");
        String ncc = taoNcc(t);
        String nuoc = "Nước " + ten;
        var mot = lo(vx, ncc);
        mot.put("nuocSanXuat", nuoc);
        nhap(t, mot);
        nhapLo(t, vx, ncc, "KHAC", 50, 200);

        assertThat(cot(t.get(TON + "?tuKhoa=" + ten), "tenVacXin")).hasSize(2);
        assertThat(cot(t.get(TON + "?maLoai=" + loai), "tenVacXin")).containsExactly(ten);
        var kq = t.get(TON + "?nuocSanXuat=N%C6%B0%E1%BB%9Bc%20" + ten.toUpperCase());
        assertThat(cot(kq, "tenVacXin")).containsExactly(ten);
        assertThat(kq.data().get("items").get(0).get("tongConHan").asInt()).isEqualTo(150);
        assertThat(kq.data().get("items").get(0).get("cacLo").size()).isEqualTo(2);

        mot.putAll(Map.of("nuocSanXuat", nuoc.toUpperCase(), "soLo", "LAP-NUOC"));
        nhap(t, mot);
        assertThat(canThanhCong(t.get(NUOC + "?size=100")).data().get("items").valueStream()
                .filter(n -> n.asString().equalsIgnoreCase(nuoc))).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource({"1,0", "2,1", "24,1", "25,0"})
    void KHO01_locTheoTuoiTinhCaHaiDau(int tuoi, int soKetQua) {
        String ten = tenMoi();
        taoVacXin(ten, taoLoai(), 2, 24);
        assertThat(dangNhapMoi(VaiTro.KHO).get(TON + "?tuKhoa=" + ten + "&tuoiThang=" + tuoi)
                .data().get("totalItems").asInt()).isEqualTo(soKetQua);
    }

    @Test
    void KHO01_chuaCoLoVanHienConNgungDungChiHienKhiConLieu() {
        var t = dangNhapMoi(VaiTro.ADMIN);
        String ten = tenMoi();
        String vx = taoVacXin(ten);
        var v = t.get(TON + "?tuKhoa=" + ten).data().get("items").get(0);
        assertThat(v.get("tongConHan").asInt()).isZero();
        assertThat(v.get("cacLo").size()).isZero();

        String goc = nhapLo(t, vx, taoNcc(t), "L1", 5, 100);
        ngungSuDung(vx);
        v = t.get(TON + "?tuKhoa=" + ten).data().get("items").get(0);
        assertThat(v.get("trangThai").asBoolean()).isFalse();
        assertThat(v.get("tongConHan").asInt()).isEqualTo(5);
        canThanhCong(t.post(goc + "/dieu-chinh", dieuChinh(5, 0)));
        assertThat(t.get(TON + "?tuKhoa=" + ten).data().get("totalItems").asInt()).isZero();
    }

    @Test
    void KHO01_phanTrangVaSapXep() {
        var t = dangNhapMoi(VaiTro.KHO);
        String ten = tenMoi();
        String loai = taoLoai();
        for (String c : List.of("c", "a", "b")) {
            taoVacXin(ten + c, loai, 0, null);
        }
        assertThat(cot(t.get(TON + "?size=2&maLoai=" + loai), "tenVacXin")).containsExactly(ten + "a", ten + "b");
        assertThat(cot(t.get(TON + "?size=2&page=1&maLoai=" + loai), "tenVacXin")).containsExactly(ten + "c");
        assertThat(cot(t.get(TON + "?sort=tenVacXin,desc&maLoai=" + loai), "tenVacXin")).startsWith(ten + "c");
        assertThat(t.get(TON + "?sort=donGia").oLoi()).containsExactly("sort");
    }
}
