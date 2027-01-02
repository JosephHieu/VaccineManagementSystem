package vn.tiemchung.lichtiem.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;

/** Vắc xin, số liều, độ tuổi và bệnh nhân ở đây đều là bịa. */
class LichTiemControllerTest extends KiemThuApi {

    private static final String LICH = "/api/v1/lich-tiem";

    @Autowired
    private Clock clock;

    @Autowired
    private DataSource dataSource;

    private TrinhDuyet admin;
    private Nguoi bacSi;
    private String maNhanVien;

    @BeforeEach
    void chuanBi() {
        admin = dangNhapMoi(VaiTro.ADMIN);
        bacSi = taoNguoi(VaiTro.Y_TE);
        maNhanVien = maNhanVien(bacSi);
    }

    private LocalDate homNay() {
        return LocalDate.now(clock);
    }

    private String maNhanVien(Nguoi nguoi) {
        return jdbc.sql("SELECT ma_nhan_vien FROM nhan_vien WHERE ma_tai_khoan = ?").param(nguoi.ma())
                .query(UUID.class).single().toString();
    }

    private String vacXin(int tuThang, Integer denThang) {
        return vacXin(tenMoi(), tuThang, denThang);
    }

    private String vacXin(String ten, int tuThang, Integer denThang) {
        UUID loai = UUID.randomUUID();
        UUID ma = UUID.randomUUID();
        jdbc.sql("INSERT INTO loai_vac_xin VALUES (?, ?)").params(loai, "Loại " + tenMoi()).update();
        jdbc.sql("""
                INSERT INTO vac_xin (ma_vac_xin, ma_hien_thi, ma_loai_vac_xin, ten_vac_xin, phong_ngua_benh,
                    tuoi_toi_thieu_thang, tuoi_toi_da_thang, don_gia)
                VALUES (?, ?, ?, ?, 'Bệnh thử', ?, ?::integer, 0)""")
                .param(ma).param("T" + tenMoi()).param(loai).param(ten).param(tuThang).param(denThang).update();
        return ma.toString();
    }

    private void lo(String maVacXin, int soLieu, LocalDate han) {
        UUID ncc = UUID.randomUUID();
        jdbc.sql("INSERT INTO nha_cung_cap (ma_nha_cung_cap, ten_nha_cung_cap) VALUES (?, ?)")
                .params(ncc, tenMoi()).update();
        jdbc.sql("""
                INSERT INTO lo_vac_xin (ma_lo, ma_vac_xin, ma_nha_cung_cap, so_lo, so_luong_nhap, so_luong,
                    han_su_dung, ngay_nhan, giay_phep, nuoc_san_xuat, gia_nhap)
                VALUES (gen_random_uuid(), ?::uuid, ?, ?, 1000, ?, ?, ?, 'GP', 'Nước thử', 0)""")
                .params(maVacXin, ncc, tenMoi(), soLieu, han, homNay().minusDays(60)).update();
    }

    /** Mười ngày nữa, 8:00 đến 10:00, 50 người, đúng độ tuổi của vắc xin 2 đến 24 tháng. */
    private Map<String, Object> dot(String maVacXin) {
        Map<String, Object> m = new HashMap<>();
        m.put("maVacXin", maVacXin);
        m.put("ngayTiem", homNay().plusDays(10).toString());
        m.put("gioBatDau", "08:00");
        m.put("gioKetThuc", "10:00");
        m.put("soLuongNguoiTiem", 50);
        m.put("tuoiToiThieuThang", 2);
        m.put("tuoiToiDaThang", 24);
        m.put("diaDiem", " Trạm thử ");
        m.put("maNhanVien", List.of(maNhanVien));
        m.put("ghiChu", " ");
        return m;
    }

    private Map<String, Object> dot() {
        return dot(vacXin(2, 24));
    }

    private static Map<String, Object> voi(Map<String, Object> goc, String o, Object giaTri) {
        Map<String, Object> m = new HashMap<>(goc);
        m.put(o, giaTri);
        return m;
    }

    /** @return đường dẫn của đợt vừa tạo */
    private String tao(Map<String, Object> yeuCau) {
        var kq = admin.post(LICH, yeuCau);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(201);
        return LICH + "/" + kq.data().get("maLichTiem").asString();
    }

    private static String ma(String duongDan) {
        return duongDan.substring(LICH.length() + 1);
    }

    /** Chưa có API đăng ký (KH-02) nên ghi thẳng vào database. */
    private String dangKy(String duongDan, String trangThai, LocalDate ngaySinh) {
        UUID benhNhan = UUID.randomUUID();
        String ten = "Bé " + tenMoi();
        jdbc.sql("""
                INSERT INTO benh_nhan (ma_benh_nhan, ma_hien_thi, ten_benh_nhan, ngay_sinh, gioi_tinh, nguoi_giam_ho,
                    dia_chi, sdt) VALUES (?, ?, ?, ?, 'NU', 'Người giám hộ thử', 'Địa chỉ thử', '0000000000')""")
                .params(benhNhan, tenMoi(), ten, ngaySinh).update();
        jdbc.sql("""
                INSERT INTO chi_tiet_dk_tiem (ma_chi_tiet_dk_tiem, ma_benh_nhan, ma_vac_xin, ma_lich_tiem, trang_thai)
                SELECT gen_random_uuid(), ?, ma_vac_xin, ma_lich_tiem, ? FROM lich_tiem_chung
                WHERE ma_lich_tiem = ?::uuid""").params(benhNhan, trangThai, ma(duongDan)).update();
        return ten;
    }

    private void dangKy(String duongDan, int soNguoi) {
        for (int i = 0; i < soNguoi; i++) {
            dangKy(duongDan, "DA_DANG_KY", homNay().minusMonths(6));
        }
    }

    private List<String> trangThaiDangKy(String duongDan) {
        return jdbc.sql("SELECT trang_thai FROM chi_tiet_dk_tiem WHERE ma_lich_tiem = ?::uuid ORDER BY trang_thai")
                .param(ma(duongDan)).query(String.class).list();
    }

    /** Thời gian trôi qua: API không cho tạo đợt đã bắt đầu. */
    private void chuyenSangHomQua(String duongDan) {
        jdbc.sql("UPDATE lich_tiem_chung SET ngay_tiem = ? WHERE ma_lich_tiem = ?::uuid")
                .params(homNay().minusDays(1), ma(duongDan)).update();
    }

    /** Ngày hôm nay, giờ phủ cả ngày: đang diễn ra dù test chạy lúc nào. */
    private void choDienRa(String duongDan) {
        jdbc.sql("""
                UPDATE lich_tiem_chung SET ngay_tiem = ?, gio_bat_dau = '00:00', gio_ket_thuc = '23:59:59.999999'
                WHERE ma_lich_tiem = ?::uuid""").params(homNay(), ma(duongDan)).update();
    }

    private static TrinhDuyet.PhanHoi huy(TrinhDuyet t, String duongDan, String lyDo) {
        var d = t.get(duongDan).data();
        return t.put(duongDan + "/trang-thai", Map.of("lyDoHuy", lyDo, "phienBan", d.get("phienBan").asInt(),
                "soDangKy", d.get("soDangKy").asInt()));
    }

    private static String ketQua(TrinhDuyet.PhanHoi kq) {
        return kq.ma() < 300 ? "" + kq.ma() : kq.ma() + " " + kq.code() + " " + kq.oLoi();
    }

    private static List<String> cacMa(TrinhDuyet.PhanHoi kq) {
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        return kq.data().get("items").valueStream().map(l -> l.get("maLichTiem").asString()).toList();
    }

    @Test
    void LT01_taoRoiXemDuThongTin() {
        String maVacXin = vacXin(2, 24);
        lo(maVacXin, 30, homNay().plusYears(1));
        String goc = tao(dot(maVacXin));
        // Nhân viên y tế xem được
        var d = dangNhap(bacSi).get(goc).data();
        assertThat(d.get("maVacXin").asString()).isEqualTo(maVacXin);
        assertThat(d.get("ngayTiem").asString()).isEqualTo(homNay().plusDays(10).toString());
        assertThat(d.get("gioBatDau").asString()).isEqualTo("08:00");
        assertThat(d.get("gioKetThuc").asString()).isEqualTo("10:00");
        assertThat(d.get("soLuongNguoiTiem").asInt()).isEqualTo(50);
        assertThat(d.get("soDangKy").asInt()).isZero();
        assertThat(d.get("soLieuConHan").asInt()).isEqualTo(30);
        assertThat(d.get("tuoiToiThieuThang").asInt()).isEqualTo(2);
        assertThat(d.get("tuoiToiDaThang").asInt()).isEqualTo(24);
        assertThat(d.get("diaDiem").asString()).isEqualTo("Trạm thử");
        assertThat(d.hasNonNull("ghiChu")).isFalse();
        assertThat(d.get("tinhTrang").asString()).isEqualTo("SAP_TOI");
        assertThat(d.get("vacXinDangDung").asBoolean()).isTrue();
        assertThat(d.get("cacNhanVien")).hasSize(1);
        assertThat(d.get("cacNhanVien").get(0).get("maNhanVien").asString()).isEqualTo(maNhanVien);
        assertThat(d.get("cacNhanVien").get(0).get("dangHoatDong").asBoolean()).isTrue();
    }

    @Test
    void LT01_suaMoiThongTinKhiChuaCoDangKy() {
        String goc = tao(dot());
        String nguoiKhac = maNhanVien(taoNguoi(VaiTro.Y_TE, VaiTro.ADMIN));
        var moi = dot(vacXin(0, null));
        moi.putAll(Map.of("ngayTiem", homNay().plusYears(1).toString(), "gioBatDau", "13:30", "gioKetThuc", "14:00",
                "soLuongNguoiTiem", 5, "tuoiToiThieuThang", 0, "diaDiem", "Nơi khác", "ghiChu", " Mang sổ tiêm ",
                "maNhanVien", List.of(nguoiKhac)));
        moi.put("tuoiToiDaThang", null);
        var kq = sua(admin, goc, moi);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        var d = admin.get(goc).data();
        assertThat(d.get("maVacXin").asString()).isEqualTo(moi.get("maVacXin"));
        assertThat(d.get("gioBatDau").asString()).isEqualTo("13:30");
        assertThat(d.hasNonNull("tuoiToiDaThang")).isFalse();
        assertThat(d.get("ghiChu").asString()).isEqualTo("Mang sổ tiêm");
        assertThat(d.get("cacNhanVien")).hasSize(1);
        assertThat(d.get("cacNhanVien").get(0).get("maNhanVien").asString()).isEqualTo(nguoiKhac);
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, mode = EnumSource.Mode.EXCLUDE, names = {"ADMIN", "Y_TE"})
    void LT01_LT02_vaiTroKhacBiTuChoi(VaiTro vaiTro) {
        String goc = tao(dot());
        var t = dangNhapMoi(vaiTro);
        for (String d : List.of(LICH, goc, goc + "/dang-ky", LICH + "/canh-bao", "/api/v1/nhan-vien-y-te")) {
            assertThat(t.get(d).ma()).as(d).isEqualTo(403);
            assertThat(new TrinhDuyet(cong).get(d).ma()).as(d).isEqualTo(401);
        }
        assertThat(t.post(LICH, dot()).ma()).isEqualTo(403);
    }

    @Test
    void LT01_nhanVienYTeKhongTaoSuaHuyDuoc() {
        String goc = tao(dot());
        var t = dangNhap(bacSi);
        assertThat(t.post(LICH, dot()).ma()).isEqualTo(403);
        assertThat(sua(t, goc, dot()).ma()).isEqualTo(403);
        assertThat(huy(t, goc, "Thử").ma()).isEqualTo(403);
        assertThat(t.get("/api/v1/nhan-vien-y-te").ma()).isEqualTo(403);
        assertThat(t.get(goc).data().get("tinhTrang").asString()).isEqualTo("SAP_TOI");
    }

    @Test
    void LT01_duLieuSaiBiTuChoi() {
        assertThat(admin.post(LICH, Map.of()).oLoi()).containsExactlyInAnyOrder("maVacXin", "ngayTiem", "gioBatDau",
                "gioKetThuc", "soLuongNguoiTiem", "tuoiToiThieuThang", "diaDiem", "maNhanVien");
        var d = dot();
        for (int so : new int[] {0, -1, 100_000}) {
            assertThat(admin.post(LICH, voi(d, "soLuongNguoiTiem", so)).oLoi()).containsExactly("soLuongNguoiTiem");
        }
        assertThat(admin.post(LICH, voi(d, "maNhanVien", List.of())).oLoi()).containsExactly("maNhanVien");
        assertThat(admin.post(LICH, voi(d, "diaDiem", "a".repeat(256))).oLoi()).containsExactly("diaDiem");
        assertThat(admin.post(LICH, voi(d, "ghiChu", "a".repeat(501))).oLoi()).containsExactly("ghiChu");
        assertThat(admin.post(LICH, voi(d, "gioBatDau", "25:00")).ma()).isEqualTo(400);
        assertThat(ketQua(admin.post(LICH, voi(d, "gioKetThuc", "08:00"))))
                .isEqualTo("400 GIO_KET_THUC_CHUA_DUNG [gioKetThuc]");
        assertThat(admin.get(LICH + "?nhom=KHAC").ma()).isEqualTo(400);
        assertThat(ketQua(admin.get(LICH + "/" + UUID.randomUUID()))).startsWith("404 LICH_TIEM_KHONG_TON_TAI");
        assertThat(ketQua(admin.get(LICH + "/" + UUID.randomUUID() + "/dang-ky")))
                .startsWith("404 LICH_TIEM_KHONG_TON_TAI");
    }

    @Test
    void LT01_thoiGianNgoaiGioiHanBiTuChoi() {
        var d = dot();
        assertThat(ketQua(admin.post(LICH, voi(d, "ngayTiem", homNay().minusDays(1).toString()))))
                .isEqualTo("400 LICH_TIEM_TRONG_QUA_KHU [ngayTiem]");
        assertThat(ketQua(admin.post(LICH, voi(voi(d, "ngayTiem", homNay().toString()), "gioBatDau", "00:00"))))
                .isEqualTo("400 LICH_TIEM_TRONG_QUA_KHU [gioBatDau]");
        assertThat(ketQua(admin.post(LICH, voi(d, "ngayTiem", homNay().plusYears(1).plusDays(1).toString()))))
                .isEqualTo("400 NGAY_TIEM_QUA_XA [ngayTiem]");
        assertThat(admin.post(LICH, voi(d, "ngayTiem", homNay().plusYears(1).toString())).ma()).isEqualTo(201);
    }

    /** Vắc xin từ 2 đến 24 tháng. */
    @ParameterizedTest
    @CsvSource({"2, 24, 201", "5, 12, 201", "6, 6, 201", "1, 24, 400 TUOI_NGOAI_VAC_XIN [tuoiToiThieuThang]",
            "2, 25, 400 TUOI_NGOAI_VAC_XIN [tuoiToiDaThang]", "2, , 400 TUOI_NGOAI_VAC_XIN [tuoiToiDaThang]",
            "12, 11, 400 TUOI_TOI_DA_CHUA_DUNG [tuoiToiDaThang]"})
    void LT01_doTuoiChiDuocThuHep(int tu, Integer den, String mongDoi) {
        var d = dot();
        d.put("tuoiToiThieuThang", tu);
        d.put("tuoiToiDaThang", den);
        assertThat(ketQua(admin.post(LICH, d))).isEqualTo(mongDoi);
        String goc = tao(voi(voi(d, "tuoiToiThieuThang", 3), "tuoiToiDaThang", 20));
        assertThat(ketQua(sua(admin, goc, d))).isEqualTo(mongDoi.replace("201", "200"));
    }

    @Test
    void LT01_vacXinNgungSuDungKhongTaoDuocNhungDotCuVanSuaDuoc() {
        String maVacXin = vacXin(2, 24);
        String goc = tao(dot(maVacXin));
        String dotKhac = tao(dot());
        jdbc.sql("UPDATE vac_xin SET trang_thai = false WHERE ma_vac_xin = ?::uuid").param(maVacXin).update();
        assertThat(ketQua(admin.post(LICH, dot(maVacXin)))).isEqualTo("400 VAC_XIN_NGUNG_SU_DUNG [maVacXin]");
        assertThat(ketQua(sua(admin, dotKhac, dot(maVacXin)))).isEqualTo("400 VAC_XIN_NGUNG_SU_DUNG [maVacXin]");
        assertThat(sua(admin, goc, voi(dot(maVacXin), "diaDiem", "Nơi khác")).ma()).isEqualTo(200);
        assertThat(admin.get(goc).data().get("vacXinDangDung").asBoolean()).isFalse();
    }

    @Test
    void LT01_chiPhanCongNhanVienYTeDangHoatDong() {
        String keToan = maNhanVien(taoNguoi(VaiTro.TAI_CHINH));
        String loi = "400 NHAN_VIEN_CHUA_DUNG [maNhanVien]";
        assertThat(ketQua(admin.post(LICH, voi(dot(), "maNhanVien", List.of(maNhanVien, keToan))))).isEqualTo(loi);
        assertThat(ketQua(admin.post(LICH, voi(dot(), "maNhanVien", List.of(UUID.randomUUID()))))).isEqualTo(loi);

        var yeuCau = dot();
        String goc = tao(yeuCau);
        assertThat(admin.get("/api/v1/nhan-vien-y-te?size=100").noiDung()).contains(maNhanVien)
                .doesNotContain(keToan).doesNotContain("@example.com");
        taiKhoanService.khoa(bacSi.ma());
        assertThat(admin.get("/api/v1/nhan-vien-y-te?size=100").noiDung()).doesNotContain(maNhanVien);
        assertThat(admin.get(goc).data().get("cacNhanVien").get(0).get("dangHoatDong").asBoolean()).isFalse();
        assertThat(ketQua(sua(admin, goc, yeuCau))).isEqualTo(loi);
    }

    @Test
    void LT01_formMoTuTruocBiTuChoi() {
        var d = dot();
        String goc = tao(d);
        assertThat(sua(admin, goc, d).ma()).isEqualTo(200);
        assertThat(admin.put(goc, voi(d, "phienBan", 0)).code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        assertThat(admin.put(goc + "/trang-thai", Map.of("lyDoHuy", "Thử", "phienBan", 0, "soDangKy", 0)).code())
                .isEqualTo("DU_LIEU_DA_THAY_DOI");
    }

    @Test
    void QT11_khongGiamSoLuongXuongDuoiSoDangKy() {
        var d = dot();
        String goc = tao(d);
        dangKy(goc, 2);
        dangKy(goc, "DA_HUY", homNay().minusMonths(6));
        assertThat(admin.get(goc).data().get("soDangKy").asInt()).isEqualTo(2);
        assertThat(ketQua(sua(admin, goc, voi(d, "soLuongNguoiTiem", 1))))
                .isEqualTo("409 SO_LUONG_DUOI_DANG_KY [soLuongNguoiTiem]");
        assertThat(admin.get(goc).data().get("soLuongNguoiTiem").asInt()).isEqualTo(50);
        assertThat(sua(admin, goc, voi(d, "soLuongNguoiTiem", 2)).ma()).isEqualTo(200);
    }

    /** Người đăng ký giữ khóa dòng đợt tiêm, đúng như KH-02 sẽ làm. */
    @Test
    void QT11_suaPhaiChoNguoiDangDangKy() throws Exception {
        var d = dot();
        String goc = tao(d);
        try (var ketNoi = dataSource.getConnection()) {
            ketNoi.setAutoCommit(false);
            try (var lenh = ketNoi.createStatement()) {
                lenh.execute("SELECT 1 FROM lich_tiem_chung WHERE ma_lich_tiem = '" + ma(goc) + "' FOR UPDATE");
                var dangSua = CompletableFuture
                        .supplyAsync(() -> ketQua(sua(admin, goc, voi(d, "soLuongNguoiTiem", 1))));
                Thread.sleep(500);
                assertThat(dangSua).isNotDone();
                lenh.execute("""
                        WITH b AS (INSERT INTO benh_nhan (ma_benh_nhan, ma_hien_thi, ten_benh_nhan, ngay_sinh,
                                gioi_tinh, dia_chi, sdt)
                            SELECT gen_random_uuid(), '%s' || i, 'Bé thử', current_date, 'NU', 'x', '0'
                            FROM generate_series(1, 2) i RETURNING ma_benh_nhan)
                        INSERT INTO chi_tiet_dk_tiem (ma_chi_tiet_dk_tiem, ma_benh_nhan, ma_vac_xin, ma_lich_tiem,
                            trang_thai)
                        SELECT gen_random_uuid(), b.ma_benh_nhan, l.ma_vac_xin, l.ma_lich_tiem, 'DA_DANG_KY'
                        FROM b, lich_tiem_chung l WHERE l.ma_lich_tiem = '%s'""".formatted(tenMoi(), ma(goc)));
                ketNoi.commit();
                assertThat(dangSua.get()).isEqualTo("409 SO_LUONG_DUOI_DANG_KY [soLuongNguoiTiem]");
            }
        }
    }

    @Test
    void LT01_coDangKyThiKhoaVacXinNgayVaDoTuoi() {
        var d = dot();
        String goc = tao(d);
        dangKy(goc, 1);
        Map<String, Object> cacO = Map.of("maVacXin", vacXin(2, 24), "ngayTiem", homNay().plusDays(11).toString(),
                "tuoiToiThieuThang", 3, "tuoiToiDaThang", 23);
        cacO.forEach((o, giaTri) -> assertThat(ketQua(sua(admin, goc, voi(d, o, giaTri))))
                .isEqualTo("409 LICH_TIEM_DA_CO_DANG_KY [" + o + "]"));
        d.putAll(Map.of("gioBatDau", "09:00", "gioKetThuc", "11:00", "diaDiem", "Nơi khác", "ghiChu", "Đổi phòng",
                "soLuongNguoiTiem", 60));
        assertThat(ketQua(sua(admin, goc, d))).isEqualTo("200");
    }

    @Test
    void LT01_huyDotHuyCaDangKyVaKhongMoLaiDuoc() {
        var d = dot();
        String goc = tao(d);
        dangKy(goc, 2);
        assertThat(huy(admin, goc, " ").oLoi()).containsExactly("lyDoHuy");
        // Có người vừa đăng ký thêm sau khi mở hộp thoại
        int phienBan = admin.get(goc).data().get("phienBan").asInt();
        assertThat(admin.put(goc + "/trang-thai", Map.of("lyDoHuy", "Thử", "phienBan", phienBan, "soDangKy", 1))
                .code()).isEqualTo("DU_LIEU_DA_THAY_DOI");
        assertThat(trangThaiDangKy(goc)).containsExactly("DA_DANG_KY", "DA_DANG_KY");

        var kq = huy(admin, goc, " Hỏng tủ lạnh ");
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        assertThat(kq.data().get("tinhTrang").asString()).isEqualTo("DA_HUY");
        assertThat(kq.data().get("lyDoHuy").asString()).isEqualTo("Hỏng tủ lạnh");
        assertThat(kq.data().get("soDangKy").asInt()).isZero();
        assertThat(trangThaiDangKy(goc)).containsExactly("DA_HUY", "DA_HUY");

        assertThat(huy(admin, goc, "Lại").code()).isEqualTo("LICH_TIEM_DA_HUY");
        assertThat(sua(admin, goc, d).code()).isEqualTo("LICH_TIEM_DA_HUY");
        assertThat(admin.delete(goc).ma()).isIn(404, 405);
    }

    @Test
    void LT01_daBatDauThiKhongSuaKhongHuyDuoc() {
        var d = dot();
        String goc = tao(d);
        choDienRa(goc);
        assertThat(admin.get(goc).data().get("tinhTrang").asString()).isEqualTo("DANG_DIEN_RA");
        assertThat(sua(admin, goc, d).code()).isEqualTo("LICH_TIEM_DA_BAT_DAU");
        assertThat(huy(admin, goc, "Thử").code()).isEqualTo("LICH_TIEM_DA_BAT_DAU");
        chuyenSangHomQua(goc);
        assertThat(admin.get(goc).data().get("tinhTrang").asString()).isEqualTo("DA_KET_THUC");
        assertThat(huy(admin, goc, "Thử").code()).isEqualTo("LICH_TIEM_DA_BAT_DAU");
    }

    @RepeatedTest(3)
    void LT01_haiNguoiCungSuaVaHuyThiChiMotViecThanhCong() throws Exception {
        var b = dangNhapMoi(VaiTro.ADMIN);
        var d = dot();
        String goc = tao(d);
        d.put("phienBan", 0);
        var kq = dongThoi(() -> ketQua(admin.put(goc, d)), () -> ketQua(
                b.put(goc + "/trang-thai", Map.of("lyDoHuy", "Thử", "phienBan", 0, "soDangKy", 0))));
        assertThat(kq).filteredOn("200"::equals).hasSize(1);
        assertThat(kq).filteredOn(k -> k.startsWith("409")).hasSize(1);
    }

    @Test
    void LT01_danhSachTheoNhomVaTuKhoa() {
        String ten = tenMoi();
        String maVacXin = vacXin("Vắc xin Đỏ " + ten, 2, 24);
        String xa = tao(voi(dot(maVacXin), "ngayTiem", homNay().plusDays(20).toString()));
        String gan = tao(dot(maVacXin));
        String dangDienRa = tao(dot(maVacXin));
        choDienRa(dangDienRa);
        String daQua = tao(dot(maVacXin));
        chuyenSangHomQua(daQua);
        String daHuy = tao(dot(maVacXin));
        assertThat(huy(admin, daHuy, "Thử").ma()).isEqualTo(200);

        String loc = LICH + "?tuKhoa=" + URLEncoder.encode("vac xin do " + ten, StandardCharsets.UTF_8);
        assertThat(cacMa(admin.get(loc))).containsExactly(ma(dangDienRa), ma(gan), ma(xa));
        assertThat(cacMa(admin.get(loc + "&size=1&page=1"))).containsExactly(ma(gan));
        assertThat(cacMa(admin.get(loc + "&nhom=DA_KET_THUC"))).containsExactly(ma(daQua));
        assertThat(cacMa(admin.get(loc + "&nhom=DA_HUY"))).containsExactly(ma(daHuy));
        var dong = admin.get(loc).data().get("items").get(1);
        assertThat(dong.get("cacNhanVien").get(0).get("maNhanVien").asString()).isEqualTo(maNhanVien);

        String noi = "Trạm Đồi " + tenMoi();
        String oNoi = tao(voi(dot(maVacXin), "diaDiem", noi));
        assertThat(cacMa(admin.get(LICH + "?tuKhoa="
                + URLEncoder.encode(noi.replace("Trạm Đồi", "tram doi"), StandardCharsets.UTF_8))))
                .containsExactly(ma(oNoi));
    }

    @Test
    void LT01_thieuLieuVanLuuDuocVaNamTrongDanhSachThieuLieu() {
        String ten = tenMoi();
        String maVacXin = vacXin(ten, 2, 24);
        lo(maVacXin, 40, homNay().plusDays(10));
        lo(maVacXin, 100, homNay().plusDays(9));
        String thieu = tao(voi(dot(maVacXin), "soLuongNguoiTiem", 41));
        String vuaDu = tao(voi(dot(maVacXin), "soLuongNguoiTiem", 40));
        // Một ngày trước thì lô kia còn hạn nên đủ liều
        tao(voi(voi(dot(maVacXin), "soLuongNguoiTiem", 140), "ngayTiem", homNay().plusDays(9).toString()));
        String daBatDau = tao(voi(dot(maVacXin), "soLuongNguoiTiem", 999));
        choDienRa(daBatDau);

        assertThat(cacMa(admin.get(LICH + "?thieuLieu=true&tuKhoa=" + ten))).containsExactly(ma(thieu));
        assertThat(admin.get(vuaDu).data().get("soLieuConHan").asInt()).isEqualTo(40);
    }

    @Test
    void LT01_canhBaoSoLieuVaCacDotKhac() {
        String maVacXin = vacXin(2, 24);
        lo(maVacXin, 40, homNay().plusDays(10));
        lo(maVacXin, 100, homNay().plusDays(9));
        String a = tao(voi(dot(maVacXin), "soLuongNguoiTiem", 7));
        tao(voi(dot(maVacXin), "soLuongNguoiTiem", 5));
        String daQua = tao(voi(dot(maVacXin), "soLuongNguoiTiem", 1000));
        chuyenSangHomQua(daQua);
        String daHuy = tao(voi(dot(maVacXin), "soLuongNguoiTiem", 1000));
        huy(admin, daHuy, "Thử");

        String hoi = LICH + "/canh-bao?maVacXin=" + maVacXin + "&ngayTiem=" + homNay().plusDays(10);
        var kq = admin.get(hoi);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        assertThat(kq.data().get("soLieuConHan").asInt()).isEqualTo(40);
        assertThat(kq.data().get("soChoDotKhac").asInt()).isEqualTo(12);
        assertThat(kq.data().get("trungGio")).isEmpty();
        assertThat(admin.get(hoi + "&truLich=" + ma(a)).data().get("soChoDotKhac").asInt()).isEqualTo(5);

        var chuaDienGi = admin.get(LICH + "/canh-bao").data();
        assertThat(chuaDienGi.hasNonNull("soLieuConHan")).isFalse();
        assertThat(chuaDienGi.get("trungGio")).isEmpty();
        assertThat(admin.get(LICH + "/canh-bao?ngayTiem=sai").ma()).isEqualTo(400);
    }

    @ParameterizedTest
    @CsvSource({"07:00, 08:00, 0", "10:00, 11:00, 0", "07:00, 08:01, 1", "09:59, 11:00, 1", "08:30, 09:00, 1",
            "07:00, 11:00, 1"})
    void LT01_canhBaoNhanVienTrungGio(String batDau, String ketThuc, int soTrung) {
        String goc = tao(dot());
        String hoi = LICH + "/canh-bao?ngayTiem=" + homNay().plusDays(10) + "&gioBatDau=" + batDau + "&gioKetThuc="
                + ketThuc + "&maNhanVien=" + maNhanVien + "&maNhanVien=" + UUID.randomUUID();
        var kq = admin.get(hoi);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        assertThat(kq.data().get("trungGio")).hasSize(soTrung);
        if (soTrung == 1) {
            assertThat(kq.data().get("trungGio").get(0).get("maLichTiem").asString()).isEqualTo(ma(goc));
        }
        // Không trùng với chính đợt đang sửa, và vẫn lưu được khi trùng
        assertThat(admin.get(hoi + "&truLich=" + ma(goc)).data().get("trungGio")).isEmpty();
        var trung = dot();
        trung.put("gioBatDau", batDau);
        trung.put("gioKetThuc", ketThuc);
        assertThat(admin.post(LICH, trung).ma()).isEqualTo(201);
    }

    @Test
    void LT02_xemNguoiDangKyCuaDungDot() {
        String goc = tao(dot());
        String dotKhac = tao(dot());
        LocalDate ngayTiem = homNay().plusDays(10);
        String daHuy = dangKy(goc, "DA_HUY", ngayTiem.minusMonths(8));
        // Hôm nay chưa tròn 6 tháng, đến ngày tiêm thì tròn
        String dau = dangKy(goc, "DA_DANG_KY", ngayTiem.minusMonths(6));
        String sau = dangKy(goc, "DA_DANG_KY", ngayTiem.minusMonths(7).plusDays(1));
        dangKy(dotKhac, 1);

        var t = dangNhap(bacSi);
        var kq = t.get(goc + "/dang-ky").data();
        assertThat(kq.get("totalItems").asInt()).isEqualTo(3);
        assertThat(kq.get("items").valueStream().map(n -> n.get("tenBenhNhan").asString()))
                .containsExactly(dau, sau, daHuy);
        var n = kq.get("items").get(0);
        assertThat(n.get("tuoiThang").asInt()).isEqualTo(6);
        assertThat(n.get("nguoiGiamHo").asString()).isEqualTo("Người giám hộ thử");
        assertThat(n.get("sdt").asString()).isEqualTo("0000000000");
        assertThat(n.get("trangThai").asString()).isEqualTo("DA_DANG_KY");
        assertThat(n.hasNonNull("maBenhNhan")).isTrue();
        assertThat(kq.get("items").get(1).get("tuoiThang").asInt()).isEqualTo(6);
        var trangHai = t.get(goc + "/dang-ky?size=2&page=1").data();
        assertThat(trangHai.get("items")).hasSize(1);
        assertThat(trangHai.get("totalPages").asInt()).isEqualTo(2);
    }
}
