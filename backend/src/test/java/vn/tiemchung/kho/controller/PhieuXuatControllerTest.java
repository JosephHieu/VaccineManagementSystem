package vn.tiemchung.kho.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

class PhieuXuatControllerTest extends KiemThuKho {

    private static final String XUAT = "/api/v1/phieu-xuat";

    private static String maLo(String duongDanLo) {
        return duongDanLo.substring(LO.length() + 1);
    }

    /** Điền đủ mọi ô nên hợp lệ với mọi lý do. */
    private static Map<String, Object> phieu(String duongDanLo, int soLuong, String lyDo) {
        return new HashMap<>(Map.of("maYeuCau", UUID.randomUUID().toString(), "maLo", maLo(duongDanLo),
                "soLuong", soLuong, "lyDo", lyDo, "noiNhan", " Trạm thử ", "ghiChu", " Ghi chú thử "));
    }

    /** Kèm nhà cung cấp mà form đang hiện. */
    private static Map<String, Object> phieuTra(TrinhDuyet t, String duongDanLo, int soLuong) {
        var m = phieu(duongDanLo, soLuong, "TRA_NHA_CUNG_CAP");
        m.put("maNhaCungCap", t.get(duongDanLo).data().get("maNhaCungCap").asString());
        return m;
    }

    private String loMoi(TrinhDuyet kho) {
        return nhap(kho, lo(taoVacXin(tenMoi()), taoNcc(kho)));
    }

    private static int ton(TrinhDuyet t, String duongDanLo) {
        return t.get(duongDanLo).data().get("soLuong").asInt();
    }

    private int soPhieu(String duongDanLo) {
        return jdbc.sql("SELECT count(*) FROM phieu_xuat WHERE ma_lo = ?::uuid").param(maLo(duongDanLo))
                .query(Integer.class).single();
    }

    private static String ketQua(TrinhDuyet.PhanHoi kq) {
        return kq.ma() == 201 ? "201" : kq.ma() + " " + kq.code();
    }

    @RepeatedTest(5)
    void QT03_con100LieuHaiNguoiCungXuat80ThiChiMotNguoiDuoc() throws Exception {
        var a = dangNhapMoi(VaiTro.KHO);
        var b = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(a);
        assertThat(ton(a, goc)).isEqualTo(100);
        assertThat(dongThoi(() -> ketQua(a.post(XUAT, phieu(goc, 80, "HUY"))),
                () -> ketQua(b.post(XUAT, phieu(goc, 80, "CHUYEN_DI")))))
                .containsExactlyInAnyOrder("201", "409 KHONG_DU_TON");
        assertThat(ton(a, goc)).isEqualTo(20);
        assertThat(soPhieu(goc)).isEqualTo(1);
    }

    @RepeatedTest(3)
    void KHO03_haiNguoiCungXuatMaDuLieuThiCaHaiDuoc() throws Exception {
        var a = dangNhapMoi(VaiTro.KHO);
        var b = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(a);
        assertThat(dongThoi(() -> ketQua(a.post(XUAT, phieu(goc, 40, "HUY"))),
                () -> ketQua(b.post(XUAT, phieu(goc, 40, "HUY"))))).containsExactly("201", "201");
        assertThat(ton(a, goc)).isEqualTo(20);
        assertThat(soPhieu(goc)).isEqualTo(2);
    }

    @RepeatedTest(3)
    void QT03_xuatCungLucVoiDieuChinhThiKhongMatThayDoiNao() throws Exception {
        var a = dangNhapMoi(VaiTro.KHO);
        var b = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(a);
        var kq = dongThoi(() -> ketQua(a.post(XUAT, phieu(goc, 30, "HUY"))),
                () -> ketQua(b.post(goc + "/dieu-chinh", dieuChinh(100, 50))));
        assertThat(kq.getFirst()).isEqualTo("201");
        // Xuất trước thì điều chỉnh bị từ chối vì tồn đã đổi; điều chỉnh trước thì xuất từ số mới
        assertThat(kq.getLast()).isIn("201", "409 DU_LIEU_DA_THAY_DOI");
        assertThat(ton(a, goc)).isEqualTo(kq.getLast().equals("201") ? 20 : 70);
    }

    @Test
    void QT03_xuatVuotTonBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        var kq = t.post(XUAT, phieu(goc, 101, "HUY"));
        assertThat(ketQua(kq)).isEqualTo("409 KHONG_DU_TON");
        assertThat(kq.oLoi()).containsExactly("soLuong");
        assertThat(ton(t, goc)).isEqualTo(100);
        assertThat(soPhieu(goc)).isZero();

        assertThat(t.post(XUAT, phieu(goc, 100, "HUY")).data().get("soLuongCon").asInt()).isZero();
        assertThat(t.get(goc).data().get("tinhTrang").asString()).isEqualTo("HET_HANG");
        assertThat(ketQua(t.post(XUAT, phieu(goc, 1, "HUY")))).isEqualTo("409 KHONG_DU_TON");
        assertThat(soPhieu(goc)).isEqualTo(1);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = {"ADMIN", "KHO"})
    void KHO03_xuatGhiDuThongTin(VaiTro vaiTro) {
        var nguoi = taoNguoi(vaiTro);
        var t = dangNhap(nguoi);
        String goc = loMoi(t);
        var yeuCau = phieu(goc, 30, "CHUYEN_DI");
        // Người xuất lấy từ phiên đăng nhập, không theo request
        yeuCau.put("maTaiKhoan", UUID.randomUUID().toString());
        var kq = t.post(XUAT, yeuCau);
        assertThat(kq.ma()).isEqualTo(201);
        assertThat(kq.data().get("soPhieu").asString()).matches("PX-\\d{4,}");
        assertThat(kq.data().get("soLuongCon").asInt()).isEqualTo(70);

        var lo = t.get(goc).data();
        assertThat(lo.get("soLuong").asInt()).isEqualTo(70);
        assertThat(lo.get("soLuongNhap").asInt()).isEqualTo(100);
        var lichSu = t.get(XUAT + "?tuKhoa=" + lo.get("soLo").asString());
        assertThat(lichSu.data().get("totalItems").asInt()).isEqualTo(1);
        var p = lichSu.data().get("items").get(0);
        assertThat(p.get("soPhieu")).isEqualTo(kq.data().get("soPhieu"));
        assertThat(p.get("maLo").asString()).isEqualTo(maLo(goc));
        assertThat(p.get("soLo")).isEqualTo(lo.get("soLo"));
        assertThat(p.get("maHienThi")).isEqualTo(lo.get("maHienThi"));
        assertThat(p.get("tenVacXin")).isEqualTo(lo.get("tenVacXin"));
        assertThat(p.get("soLuong").asInt()).isEqualTo(30);
        assertThat(p.get("lyDo").asString()).isEqualTo("CHUYEN_DI");
        assertThat(p.get("noiNhan").asString()).isEqualTo("Trạm thử");
        assertThat(p.get("ghiChu").asString()).isEqualTo("Ghi chú thử");
        assertThat(p.get("nguoiXuat").asString()).isEqualTo("Người Thử");
        assertThat(p.hasNonNull("ngayXuat")).isTrue();
        assertThat(lichSu.noiDung()).doesNotContain("giaNhap");
        assertThat(jdbc.sql("SELECT ma_tai_khoan FROM phieu_xuat WHERE ma_lo = ?::uuid").param(maLo(goc))
                .query(UUID.class).single()).isEqualTo(nguoi.ma());
    }

    @Test
    void KHO03_oBatBuocTheoLyDo() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        var chuyen = phieu(goc, 1, "CHUYEN_DI");
        chuyen.put("noiNhan", " ");
        var kq = t.post(XUAT, chuyen);
        assertThat(ketQua(kq)).isEqualTo("400 THIEU_NOI_NHAN");
        assertThat(kq.oLoi()).containsExactly("noiNhan");
        var huy = phieu(goc, 1, "HUY");
        huy.remove("ghiChu");
        kq = t.post(XUAT, huy);
        assertThat(ketQua(kq)).isEqualTo("400 THIEU_GHI_CHU");
        assertThat(kq.oLoi()).containsExactly("ghiChu");
        assertThat(ton(t, goc)).isEqualTo(100);

        chuyen.put("noiNhan", "Trạm thử");
        chuyen.remove("ghiChu");
        assertThat(t.post(XUAT, chuyen).ma()).isEqualTo(201);
        huy.put("ghiChu", "Vỡ lọ");
        huy.remove("noiNhan");
        assertThat(t.post(XUAT, huy).ma()).isEqualTo(201);
    }

    @Test
    void KHO03_traNhaCungCapGhiTenTaiLucTra() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        String tenCu = t.get(goc).data().get("tenNhaCungCap").asString();
        assertThat(t.post(XUAT, phieuTra(t, goc, 1)).ma()).isEqualTo(201);
        String ncc = NCC + "/" + t.get(goc).data().get("maNhaCungCap").asString();
        canThanhCong(sua(t, ncc, Map.of("tenNhaCungCap", "Đổi tên " + tenMoi())));
        assertThat(jdbc.sql("SELECT noi_nhan FROM phieu_xuat WHERE ma_lo = ?::uuid").param(maLo(goc))
                .query(String.class).single()).isEqualTo(tenCu);
    }

    @Test
    void KHO03_nhaCungCapVuaDoiThiKhongTraNham() {
        var t = dangNhapMoi(VaiTro.KHO);
        var yeuCauLo = lo(taoVacXin(tenMoi()), taoNcc(t));
        String goc = nhap(t, yeuCauLo);
        var dangMo = phieuTra(t, goc, 10);
        yeuCauLo.put("maNhaCungCap", taoNcc(t));
        canThanhCong(sua(t, goc, yeuCauLo));

        assertThat(ketQua(t.post(XUAT, dangMo))).isEqualTo("409 DU_LIEU_DA_THAY_DOI");
        assertThat(ton(t, goc)).isEqualTo(100);
        assertThat(soPhieu(goc)).isZero();
        assertThat(t.post(XUAT, phieu(goc, 10, "TRA_NHA_CUNG_CAP")).oLoi()).containsExactly("maNhaCungCap");
        assertThat(t.post(XUAT, phieuTra(t, goc, 10)).ma()).isEqualTo(201);
    }

    @Test
    void KHO03_xemLaiPhieuTheoMaYeuCau() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        var yeuCau = phieu(goc, 80, "HUY");
        String duongDan = XUAT + "/theo-yeu-cau/" + yeuCau.get("maYeuCau");
        assertThat(ketQua(t.get(duongDan))).isEqualTo("404 PHIEU_XUAT_KHONG_TON_TAI");
        String soPhieu = t.post(XUAT, yeuCau).data().get("soPhieu").asString();
        var p = t.get(duongDan);
        assertThat(p.ma()).isEqualTo(200);
        assertThat(p.data().get("soPhieu").asString()).isEqualTo(soPhieu);
        assertThat(p.data().get("soLuong").asInt()).isEqualTo(80);
        assertThat(p.data().get("lyDo").asString()).isEqualTo("HUY");
        assertThat(dangNhapMoi(VaiTro.KHACH_HANG).get(duongDan).ma()).isEqualTo(403);
        assertThat(new TrinhDuyet(cong).get(duongDan).ma()).isEqualTo(401);
    }

    @Test
    void KHO03_loHetHanChiDuocHuyHoacTra() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        lamHetHan(goc);
        var kq = t.post(XUAT, phieu(goc, 10, "CHUYEN_DI"));
        assertThat(ketQua(kq)).isEqualTo("400 LO_HET_HAN_KHONG_CHUYEN");
        assertThat(kq.oLoi()).containsExactly("lyDo");
        assertThat(ton(t, goc)).isEqualTo(100);
        assertThat(t.post(XUAT, phieuTra(t, goc, 10)).ma()).isEqualTo(201);
        assertThat(t.post(XUAT, phieu(goc, 90, "HUY")).ma()).isEqualTo(201);
        assertThat(ton(t, goc)).isZero();
    }

    @Test
    void KHO03_hanDungHomNayVanChuyenDuoc() {
        var t = dangNhapMoi(VaiTro.KHO);
        var yeuCau = lo(taoVacXin(tenMoi()), taoNcc(t));
        yeuCau.put("hanSuDung", homNay().toString());
        assertThat(t.post(XUAT, phieu(nhap(t, yeuCau), 1, "CHUYEN_DI")).ma()).isEqualTo(201);
    }

    @Test
    void KHO03_vacXinNgungSuDungVanXuatDuoc() {
        var t = dangNhapMoi(VaiTro.KHO);
        String maVacXin = taoVacXin(tenMoi());
        String goc = nhap(t, lo(maVacXin, taoNcc(t)));
        ngungSuDung(maVacXin);
        assertThat(t.post(XUAT, phieu(goc, 1, "HUY")).ma()).isEqualTo(201);
    }

    @Test
    void KHO03_guiLaiCungYeuCauChiTruMotLan() throws Exception {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        // Hết sạch tồn, nên gửi lại phải báo đã lập chứ không báo thiếu liều
        var yeuCau = phieu(goc, 100, "HUY");
        assertThat(dongThoi(() -> ketQua(t.post(XUAT, yeuCau)), () -> ketQua(t.post(XUAT, yeuCau))))
                .containsExactlyInAnyOrder("201", "409 PHIEU_DA_LAP");
        assertThat(ketQua(t.post(XUAT, yeuCau))).isEqualTo("409 PHIEU_DA_LAP");
        assertThat(soPhieu(goc)).isEqualTo(1);
        assertThat(ton(t, goc)).isZero();
    }

    @Test
    void KHO03_duLieuSaiBiTuChoi() {
        var t = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(t);
        for (int so : new int[] {0, -1, 10_000_000}) {
            assertThat(t.post(XUAT, phieu(goc, so, "HUY")).oLoi()).as("" + so).containsExactly("soLuong");
        }
        assertThat(t.post(XUAT, Map.of()).oLoi()).containsExactlyInAnyOrder("maYeuCau", "maLo", "soLuong", "lyDo");
        var dai = phieu(goc, 1, "HUY");
        dai.put("noiNhan", "a".repeat(256));
        dai.put("ghiChu", "a".repeat(501));
        assertThat(t.post(XUAT, dai).oLoi()).containsExactlyInAnyOrder("noiNhan", "ghiChu");
        assertThat(t.post(XUAT, phieu(goc, 1, "TIEM")).ma()).isEqualTo(400);
        assertThat(t.get(XUAT + "?lyDo=TIEM").ma()).isEqualTo(400);
        assertThat(ketQua(t.post(XUAT, phieu(LO + "/" + UUID.randomUUID(), 1, "HUY"))))
                .isEqualTo("404 LO_KHONG_TON_TAI");
        assertThat(ton(t, goc)).isEqualTo(100);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = {"ADMIN", "KHO"})
    void KHO03_vaiTroKhacKhongXuatDuoc(VaiTro vaiTro) {
        var kho = dangNhapMoi(VaiTro.KHO);
        String goc = loMoi(kho);
        var t = dangNhapMoi(vaiTro);
        var chuaDangNhap = new TrinhDuyet(cong);
        assertThat(t.get(XUAT).ma()).isEqualTo(403);
        assertThat(t.post(XUAT, phieu(goc, 1, "HUY")).ma()).isEqualTo(403);
        assertThat(chuaDangNhap.get(XUAT).ma()).isEqualTo(401);
        assertThat(chuaDangNhap.post(XUAT, phieu(goc, 1, "HUY")).ma()).isEqualTo(401);
        assertThat(ton(kho, goc)).isEqualTo(100);
    }

    @Test
    void KHO03_phieuDaLapKhongSuaKhongXoaDuoc() {
        var t = dangNhapMoi(VaiTro.ADMIN);
        String goc = loMoi(t);
        var yeuCau = phieu(goc, 1, "HUY");
        String ma = t.post(XUAT, yeuCau).data().get("maPhieuXuat").asString();
        for (String d : List.of(XUAT, XUAT + "/" + ma)) {
            assertThat(t.put(d, yeuCau).ma()).as(d).isIn(404, 405);
            assertThat(t.delete(d).ma()).as(d).isIn(404, 405);
        }
        assertThat(soPhieu(goc)).isEqualTo(1);
    }

    @Test
    void KHO03_lichSuMoiNhatTruocVaTimDuoc() {
        var t = dangNhapMoi(VaiTro.KHO);
        String ma = tenMoi();
        String goc = nhap(t, lo(taoVacXin("Vắc xin Đỏ " + ma), taoNcc(t)));
        String dau = t.post(XUAT, phieu(goc, 1, "HUY")).data().get("soPhieu").asString();
        var chuyen = phieu(goc, 2, "CHUYEN_DI");
        chuyen.put("noiNhan", "Trạm Đồi " + ma);
        String sau = t.post(XUAT, chuyen).data().get("soPhieu").asString();

        assertThat(cacPhieu(t, "?tuKhoa=vac%20xin%20do%20" + ma)).containsExactly(sau, dau);
        assertThat(cacPhieu(t, "?size=1&tuKhoa=" + ma)).containsExactly(sau);
        assertThat(cacPhieu(t, "?size=1&page=1&tuKhoa=" + ma)).containsExactly(dau);
        assertThat(cacPhieu(t, "?lyDo=HUY&tuKhoa=" + ma)).containsExactly(dau);
        assertThat(cacPhieu(t, "?lyDo=TRA_NHA_CUNG_CAP&tuKhoa=" + ma)).isEmpty();
        assertThat(cacPhieu(t, "?tuKhoa=tram%20doi%20" + ma)).containsExactly(sau);
        assertThat(cacPhieu(t, "?tuKhoa=" + dau.toLowerCase())).contains(dau);
        assertThat(cacPhieu(t, "?tuKhoa=%25" + ma)).isEmpty();
    }

    private static List<String> cacPhieu(TrinhDuyet t, String loc) {
        return t.get(XUAT + loc).data().get("items").valueStream().map(p -> p.get("soPhieu").asString()).toList();
    }
}
