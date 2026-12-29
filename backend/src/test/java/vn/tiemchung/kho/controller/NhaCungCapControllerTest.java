package vn.tiemchung.kho.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import vn.tiemchung.common.security.VaiTro;

class NhaCungCapControllerTest extends KiemThuKho {

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"ADMIN", "KHO"})
    void KHO02_themSuaTimNhaCungCap(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String ten = "Đơn vị " + tenMoi();
        var n = canThanhCong(t.post(NCC, Map.of("tenNhaCungCap", " " + ten + " ", "sdt", "", "email", "",
                "diaChi", " "))).data();
        assertThat(n.get("tenNhaCungCap").asString()).isEqualTo(ten);
        assertThat(n.path("sdt").asString("")).isEmpty();
        String goc = NCC + "/" + n.get("maNhaCungCap").asString();

        assertThat(sua(t, goc, Map.of("tenNhaCungCap", ten + " mới", "sdt", "0000 000 001",
                "email", "ncc@example.com", "diaChi", "Địa chỉ thử")).ma()).isEqualTo(200);
        n = t.get(goc).data();
        assertThat(n.get("tenNhaCungCap").asString()).isEqualTo(ten + " mới");
        assertThat(n.get("sdt").asString()).isEqualTo("0000 000 001");
        assertThat(n.get("email").asString()).isEqualTo("ncc@example.com");
        assertThat(n.get("diaChi").asString()).isEqualTo("Địa chỉ thử");

        String khongDau = ten.replace("Đơn vị ", "don%20vi%20");
        assertThat(t.get(NCC + "?tuKhoa=" + khongDau).data().get("totalItems").asInt()).isEqualTo(1);
        assertThat(t.get(NCC + "?sort=email").oLoi()).containsExactly("sort");
    }

    @ParameterizedTest
    @CsvSource({"tenNhaCungCap,' '", "sdt,abc", "email,khong-phai-email"})
    void KHO02_nhaCungCapSaiBiTuChoi(String o, String sai) {
        var yeuCau = new java.util.HashMap<String, Object>(Map.of("tenNhaCungCap", tenMoi()));
        yeuCau.put(o, sai);
        var kq = dangNhapMoi(VaiTro.KHO).post(NCC, yeuCau);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly(o);
    }

    @Test
    void KHO02_trungTenNhaCungCapBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHO);
        String ten = tenMoi();
        canThanhCong(t.post(NCC, Map.of("tenNhaCungCap", ten)));
        var kq = t.post(NCC, Map.of("tenNhaCungCap", ten.toUpperCase()));
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.oLoi()).containsExactly("tenNhaCungCap");
        assertThat(sua(t, NCC + "/" + taoNcc(t), Map.of("tenNhaCungCap", ten)).ma()).isEqualTo(409);
    }

    @RepeatedTest(5)
    void KHO02_haiNguoiThemCungNhaCungCapThiMotNguoiBiTuChoi() throws Exception {
        var a = dangNhapMoi(VaiTro.KHO);
        var b = dangNhapMoi(VaiTro.ADMIN);
        var yeuCau = Map.of("tenNhaCungCap", tenMoi());
        assertThat(dongThoi(() -> a.post(NCC, yeuCau).ma(), () -> b.post(NCC, yeuCau).ma()))
                .containsExactlyInAnyOrder(201, 409);
    }

    @Test
    void KHO02_suaNhaCungCapTuFormCuBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = NCC + "/" + taoNcc(t);
        var formCu = Map.of("tenNhaCungCap", tenMoi(), "phienBan", 0);
        assertThat(t.put(goc, formCu).ma()).isEqualTo(200);
        assertThat(t.put(goc, formCu).code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        assertThat(t.get(NCC + "/" + UUID.randomUUID()).ma()).isEqualTo(404);
        assertThat(t.put(NCC + "/" + UUID.randomUUID(), formCu).ma()).isEqualTo(404);
    }
}
