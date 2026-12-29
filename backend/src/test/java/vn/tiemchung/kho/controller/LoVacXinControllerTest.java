package vn.tiemchung.kho.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

class LoVacXinControllerTest extends KiemThuKho {

    @Autowired
    private TransactionTemplate giaoDich;

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = {"ADMIN", "KHO"})
    void KHO02_vaiTroKhacKhongDungDuocKho(VaiTro vaiTro) {
        var kho = dangNhapMoi(VaiTro.KHO);
        String maNcc = taoNcc(kho);
        var yeuCau = lo(taoVacXin(tenMoi()), maNcc);
        String goc = nhap(kho, yeuCau);
        yeuCau.put("phienBan", 0);
        var t = dangNhapMoi(vaiTro);
        for (String d : new String[] {LO, goc, goc + "/dieu-chinh", TON, NUOC, NCC, NCC + "/" + maNcc}) {
            assertThat(t.get(d).ma()).as(d).isEqualTo(403);
            assertThat(new TrinhDuyet(cong).get(d).ma()).as(d).isEqualTo(401);
        }
        assertThat(t.post(LO, yeuCau).ma()).isEqualTo(403);
        assertThat(t.put(goc, yeuCau).ma()).isEqualTo(403);
        assertThat(t.post(goc + "/dieu-chinh", dieuChinh(100, 1)).ma()).isEqualTo(403);
        assertThat(t.post(NCC, Map.of("tenNhaCungCap", tenMoi())).ma()).isEqualTo(403);
        assertThat(t.put(NCC + "/" + maNcc, Map.of("tenNhaCungCap", tenMoi(), "phienBan", 0)).ma()).isEqualTo(403);
    }

    @Test
    void KHO02_khachTraCuuKhongThayGiaNhap() {
        var kho = dangNhapMoi(VaiTro.KHO);
        String ten = tenMoi();
        nhap(kho, lo(taoVacXin(ten), taoNcc(kho)));
        var kq = dangNhapMoi(VaiTro.KHACH_HANG).get("/api/v1/vac-xin?tuKhoa=" + ten);
        assertThat(kq.data().get("totalItems").asInt()).isEqualTo(1);
        assertThat(kq.noiDung()).doesNotContain("giaNhap").doesNotContain("soLuong");
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"ADMIN", "KHO"})
    void KHO02_nhapVaXemLo(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String ten = tenMoi();
        String maNcc = taoNcc(t);
        var yeuCau = lo(taoVacXin(ten), maNcc);
        yeuCau.put("soLo", " L-1 ");
        yeuCau.put("giaNhap", 0);
        var l = t.get(nhap(t, yeuCau)).data();
        assertThat(l.get("tenVacXin").asString()).isEqualTo(ten);
        assertThat(l.get("maNhaCungCap").asString()).isEqualTo(maNcc);
        assertThat(l.get("tenNhaCungCap").asString()).startsWith("NCC");
        assertThat(l.get("soLo").asString()).isEqualTo("L-1");
        assertThat(l.get("soLuong").asInt()).isEqualTo(100);
        assertThat(l.get("soLuongNhap").asInt()).isEqualTo(100);
        assertThat(l.get("hanSuDung").asString()).isEqualTo(yeuCau.get("hanSuDung"));
        assertThat(l.get("ngayNhan").asString()).isEqualTo(yeuCau.get("ngayNhan"));
        assertThat(l.get("giayPhep").asString()).isEqualTo("GP thử");
        assertThat(l.get("nuocSanXuat").asString()).isEqualTo("Nước thử");
        assertThat(l.get("giaNhap").decimalValue()).isZero();
        assertThat(l.get("tinhTrang").asString()).isEqualTo("CON_HAN");
    }

    @ParameterizedTest
    @ValueSource(strings = {"maVacXin", "maNhaCungCap", "soLo", "soLuong", "hanSuDung", "ngayNhan", "giayPhep",
            "nuocSanXuat", "giaNhap"})
    void KHO02_thieuTruongBatBuocBiTuChoi(String o) {
        var yeuCau = lo(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        yeuCau.remove(o);
        var kq = dangNhapMoi(VaiTro.KHO).post(LO, yeuCau);
        assertThat(kq.ma()).isEqualTo(400);
        assertThat(kq.oLoi()).containsExactly(o);
    }

    @ParameterizedTest
    @CsvSource({"soLuong,0", "soLuong,-1", "soLuong,10000000", "giaNhap,-1", "giaNhap,1.5"})
    void KHO02_soKhongHopLeBiTuChoi(String o, java.math.BigDecimal sai) {
        var yeuCau = lo(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        yeuCau.put(o, sai);
        assertThat(dangNhapMoi(VaiTro.KHO).post(LO, yeuCau).oLoi()).containsExactly(o);
    }

    @Test
    void KHO02_ngayKhongHopLeBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHO);
        var yeuCau = lo(taoVacXin(tenMoi()), taoNcc(t));
        yeuCau.put("hanSuDung", homNay().minusDays(1).toString());
        assertThat(t.post(LO, yeuCau).code()).isEqualTo("LO_DA_HET_HAN");
        assertThat(t.post(LO, yeuCau).oLoi()).containsExactly("hanSuDung");

        yeuCau.put("hanSuDung", homNay().plusDays(9).toString());
        yeuCau.put("ngayNhan", homNay().plusDays(1).toString());
        assertThat(t.post(LO, yeuCau).oLoi()).containsExactly("ngayNhan");

        // Lô vẫn dùng được trong ngày ghi trên hạn dùng
        yeuCau.put("ngayNhan", homNay().toString());
        yeuCau.put("hanSuDung", homNay().toString());
        String goc = nhap(t, yeuCau);
        assertThat(t.get(goc).data().get("tinhTrang").asString()).isEqualTo("SAP_HET_HAN");
        assertThat(t.get(goc).data().get("soNgayCon").asInt()).isZero();

        yeuCau.put("hanSuDung", homNay().minusDays(1).toString());
        var kq = sua(t, goc, yeuCau);
        assertThat(kq.code()).isEqualTo("HAN_TRUOC_NGAY_NHAN");
        assertThat(kq.oLoi()).containsExactly("hanSuDung");
    }

    @Test
    void KHO02_goNhamNamBiTuChoiKhiNhapVaSua() {
        var t = dangNhapMoi(VaiTro.KHO);
        var yeuCau = lo(taoVacXin(tenMoi()), taoNcc(t));
        var xaNhat = homNay().minusYears(10);
        yeuCau.put("ngayNhan", xaNhat.toString());
        yeuCau.put("hanSuDung", xaNhat.plusYears(10).plusDays(1).toString());
        var kq = t.post(LO, yeuCau);
        assertThat(kq.code()).isEqualTo("HAN_QUA_XA");
        assertThat(kq.oLoi()).containsExactly("hanSuDung");

        yeuCau.put("ngayNhan", xaNhat.minusDays(1).toString());
        yeuCau.put("hanSuDung", homNay().toString());
        kq = t.post(LO, yeuCau);
        assertThat(kq.code()).isEqualTo("NGAY_NHAN_QUA_XA");
        assertThat(kq.oLoi()).containsExactly("ngayNhan");

        // Đúng 10 năm thì vẫn nhận
        yeuCau.put("ngayNhan", homNay().toString());
        yeuCau.put("hanSuDung", homNay().plusYears(10).toString());
        String goc = nhap(t, yeuCau);
        yeuCau.put("hanSuDung", homNay().plusYears(10).plusDays(1).toString());
        assertThat(sua(t, goc, yeuCau).code()).isEqualTo("HAN_QUA_XA");
        yeuCau.put("ngayNhan", xaNhat.minusDays(1).toString());
        assertThat(sua(t, goc, yeuCau).code()).isEqualTo("NGAY_NHAN_QUA_XA");
        yeuCau.put("ngayNhan", xaNhat.toString());
        yeuCau.put("hanSuDung", homNay().minusDays(1).toString());
        assertThat(sua(t, goc, yeuCau).ma()).isEqualTo(200);
    }

    @Test
    void KHO02_nhapLoPhaiChoViecNgungVacXinDangDo() throws Exception {
        var t = dangNhapMoi(VaiTro.KHO);
        String maVacXin = taoVacXin(tenMoi());
        var yeuCau = lo(maVacXin, taoNcc(t));
        CompletableFuture<TrinhDuyet.PhanHoi> dangNhap = giaoDich.execute(tt -> {
            jdbc.sql("UPDATE vac_xin SET trang_thai = false WHERE ma_vac_xin = ?::uuid").param(maVacXin).update();
            var viec = CompletableFuture.supplyAsync(() -> t.post(LO, yeuCau));
            choDenKhiBiKhoa(viec);
            return viec;
        });
        assertThat(dangNhap.get(20, TimeUnit.SECONDS).code()).isEqualTo("VAC_XIN_NGUNG_SU_DUNG");
    }

    private void choDenKhiBiKhoa(CompletableFuture<?> viec) {
        long hetGio = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (jdbc.sql("SELECT count(*) FROM pg_locks WHERE NOT granted").query(Integer.class).single() == 0) {
            assertThat(viec).as("Nhập lô không chờ").isNotDone();
            assertThat(System.nanoTime()).as("Chờ quá lâu").isLessThan(hetGio);
            Thread.onSpinWait();
        }
    }

    @Test
    void KHO02_vacXinHayNhaCungCapKhongDungBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHO);
        String maNcc = taoNcc(t);
        assertThat(t.post(LO, lo(UUID.randomUUID().toString(), maNcc)).oLoi()).containsExactly("maVacXin");
        String maVacXin = taoVacXin(tenMoi());
        assertThat(t.post(LO, lo(maVacXin, UUID.randomUUID().toString())).oLoi()).containsExactly("maNhaCungCap");
        ngungSuDung(maVacXin);
        assertThat(t.post(LO, lo(maVacXin, maNcc)).code()).isEqualTo("VAC_XIN_NGUNG_SU_DUNG");
    }

    @Test
    void KHO02_trungDotNhapBiTuChoiConKhacNgayNhanThiDuoc() {
        var t = dangNhapMoi(VaiTro.KHO);
        var yeuCau = lo(taoVacXin(tenMoi()), taoNcc(t));
        nhap(t, yeuCau);
        yeuCau.put("soLo", yeuCau.get("soLo").toString().toLowerCase());
        var kq = t.post(LO, yeuCau);
        assertThat(kq.ma()).isEqualTo(409);
        assertThat(kq.code()).isEqualTo("LO_DA_NHAP");
        assertThat(kq.oLoi()).containsExactly("soLo");

        yeuCau.put("ngayNhan", homNay().minusDays(1).toString());
        String dotHai = nhap(t, yeuCau);
        yeuCau.put("ngayNhan", homNay().toString());
        assertThat(sua(t, dotHai, yeuCau).code()).isEqualTo("LO_DA_NHAP");
    }

    @RepeatedTest(5)
    void KHO02_haiNguoiNhapCungDotThiMotNguoiBiTuChoi() throws Exception {
        var a = dangNhapMoi(VaiTro.KHO);
        var b = dangNhapMoi(VaiTro.KHO);
        var yeuCau = lo(taoVacXin(tenMoi()), taoNcc(a));
        assertThat(dongThoi(() -> a.post(LO, yeuCau).ma(), () -> b.post(LO, yeuCau).ma()))
                .containsExactlyInAnyOrder(201, 409);
    }

    @Test
    void KHO02_suaLoKhongDoiDuocSoLuongVaVacXin() {
        var t = dangNhapMoi(VaiTro.KHO);
        String maVacXin = taoVacXin(tenMoi());
        var yeuCau = lo(maVacXin, taoNcc(t));
        String goc = nhap(t, yeuCau);
        String nccMoi = taoNcc(t);
        yeuCau.putAll(Map.of("soLuong", 9, "soLuongNhap", 9, "maVacXin", taoVacXin(tenMoi()), "giayPhep", "GP mới",
                "nuocSanXuat", "Nước mới", "giaNhap", 700, "maNhaCungCap", nccMoi, "soLo", "MOI"));
        assertThat(sua(t, goc, yeuCau).ma()).isEqualTo(200);
        var l = t.get(goc).data();
        assertThat(l.get("soLuong").asInt()).isEqualTo(100);
        assertThat(l.get("soLuongNhap").asInt()).isEqualTo(100);
        assertThat(l.get("maVacXin").asString()).isEqualTo(maVacXin);
        assertThat(l.get("maNhaCungCap").asString()).isEqualTo(nccMoi);
        assertThat(l.get("soLo").asString()).isEqualTo("MOI");
        assertThat(l.get("giayPhep").asString()).isEqualTo("GP mới");
        assertThat(l.get("nuocSanXuat").asString()).isEqualTo("Nước mới");
        assertThat(l.get("giaNhap").asInt()).isEqualTo(700);
        assertThat(t.get(goc + "/dieu-chinh").data().get("totalItems").asInt()).isZero();
    }

    @Test
    void KHO02_suaLoTuFormCuBiTuChoiVaLoHetHanVanSuaDuoc() {
        var t = dangNhapMoi(VaiTro.KHO);
        var yeuCau = lo(taoVacXin(tenMoi()), taoNcc(t));
        String goc = nhap(t, yeuCau);
        yeuCau.put("phienBan", 0);
        assertThat(t.put(goc, yeuCau).ma()).isEqualTo(200);
        assertThat(t.put(goc, yeuCau).code()).isEqualTo("DU_LIEU_DA_THAY_DOI");

        lamHetHan(goc);
        yeuCau.put("ngayNhan", homNay().minusDays(30).toString());
        yeuCau.put("hanSuDung", homNay().minusDays(1).toString());
        assertThat(sua(t, goc, yeuCau).data().get("tinhTrang").asString()).isEqualTo("HET_HAN");
    }

    @Test
    void QT03_dieuChinhGhiLichSuVaTuChoiSoAm() {
        var nguoi = taoNguoi(VaiTro.KHO);
        var t = dangNhap(nguoi);
        String goc = nhap(t, lo(taoVacXin(tenMoi()), taoNcc(t)));
        String duongDan = goc + "/dieu-chinh";
        assertThat(t.post(duongDan, dieuChinh(100, -1)).oLoi()).containsExactly("soLuongMoi");
        assertThat(t.post(duongDan, dieuChinh(100, 100)).code()).isEqualTo("SO_LUONG_KHONG_DOI");
        assertThat(t.post(duongDan, dieuChinh(99, 50)).code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        var thieuLyDo = dieuChinh(100, 50);
        thieuLyDo.put("lyDo", " ");
        assertThat(t.post(duongDan, thieuLyDo).oLoi()).containsExactly("lyDo");
        assertThat(t.get(duongDan).data().get("totalItems").asInt()).isZero();

        var kq = t.post(duongDan, dieuChinh(100, 250));
        assertThat(kq.ma()).isEqualTo(201);
        assertThat(kq.data().get("soLuong").asInt()).isEqualTo(250);
        assertThat(kq.data().get("soLuongNhap").asInt()).isEqualTo(100);
        assertThat(t.post(duongDan, dieuChinh(250, 0)).data().get("tinhTrang").asString()).isEqualTo("HET_HANG");

        var lichSu = t.get(duongDan).data().get("items");
        assertThat(lichSu.size()).isEqualTo(2);
        assertThat(lichSu.get(0).get("soLuongMoi").asInt()).isZero();
        assertThat(lichSu.get(1).get("soLuongCu").asInt()).isEqualTo(100);
        assertThat(lichSu.get(1).get("soLuongMoi").asInt()).isEqualTo(250);
        assertThat(lichSu.get(1).get("lyDo").asString()).isEqualTo("Gõ nhầm");
        assertThat(lichSu.get(1).get("nguoiDieuChinh").asString()).isEqualTo("Người Thử");
        assertThat(jdbc.sql("SELECT DISTINCT ma_tai_khoan FROM dieu_chinh_ton WHERE ma_lo = ?::uuid")
                .param(goc.substring(LO.length() + 1)).query(UUID.class).list()).containsExactly(nguoi.ma());
    }

    @RepeatedTest(5)
    void QT03_haiNguoiDieuChinhCungLucThiChiMotNguoiDuoc() throws Exception {
        var a = dangNhapMoi(VaiTro.KHO);
        var b = dangNhapMoi(VaiTro.KHO);
        String goc = nhap(a, lo(taoVacXin(tenMoi()), taoNcc(a)));
        assertThat(dongThoi(() -> a.post(goc + "/dieu-chinh", dieuChinh(100, 40)).ma(),
                () -> b.post(goc + "/dieu-chinh", dieuChinh(100, 30)).ma())).containsExactlyInAnyOrder(201, 409);
        assertThat(a.get(goc + "/dieu-chinh").data().get("totalItems").asInt()).isEqualTo(1);
    }

    @Test
    void QT03_databaseTuChoiTonAm() {
        var t = dangNhapMoi(VaiTro.KHO);
        String ma = nhap(t, lo(taoVacXin(tenMoi()), taoNcc(t))).substring(LO.length() + 1);
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                        jdbc.sql("UPDATE lo_vac_xin SET so_luong = -1 WHERE ma_lo = ?::uuid").param(ma).update())
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void KHO02_khongTimThayVaSaiDinhDang() {
        var t = dangNhapMoi(VaiTro.KHO);
        String la = LO + "/" + UUID.randomUUID();
        var yeuCau = new HashMap<>(lo(UUID.randomUUID().toString(), UUID.randomUUID().toString()));
        yeuCau.put("phienBan", 0);
        assertThat(t.get(la).ma()).isEqualTo(404);
        assertThat(t.put(la, yeuCau).ma()).isEqualTo(404);
        assertThat(t.get(la + "/dieu-chinh").ma()).isEqualTo(404);
        assertThat(t.post(la + "/dieu-chinh", dieuChinh(1, 2)).ma()).isEqualTo(404);
        assertThat(t.get(LO + "?tinhTrang=LA").ma()).isEqualTo(400);
        assertThat(t.delete(la).ma()).isEqualTo(405);
        yeuCau.put("hanSuDung", "31/12/2027");
        assertThat(t.post(LO, yeuCau).ma()).isEqualTo(400);
    }
}
