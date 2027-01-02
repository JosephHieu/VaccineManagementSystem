package vn.tiemchung.lichtiem.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.sql.DataSource;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import tools.jackson.databind.JsonNode;
import vn.tiemchung.KiemThuApi;
import vn.tiemchung.TrinhDuyet;
import vn.tiemchung.common.security.VaiTro;
import vn.tiemchung.lichtiem.repository.ChiTietDkTiemRepository;

/** Vắc xin, độ tuổi và bệnh nhân ở đây đều là bịa. */
@ExtendWith(OutputCaptureExtension.class)
class DangKyTiemControllerTest extends KiemThuApi {

    private static final String DOT = "/api/v1/dot-tiem";
    private static final String DANG_KY = "/api/v1/dang-ky-tiem";
    private static final String LICH = "/api/v1/lich-tiem/";

    @Autowired
    private Clock clock;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ChiTietDkTiemRepository cacDangKy;

    private Nguoi nguoi;
    private TrinhDuyet khach;
    private String be;

    @BeforeEach
    void chuanBi() {
        nguoi = taoNguoi(VaiTro.KHACH_HANG);
        khach = dangNhap(nguoi);
        be = hoSo(nguoi, homNay().minusMonths(6));
    }

    private LocalDate homNay() {
        return LocalDate.now(clock);
    }

    private String hoSo(Nguoi chu, LocalDate ngaySinh) {
        UUID ma = UUID.randomUUID();
        jdbc.sql("""
                INSERT INTO benh_nhan (ma_benh_nhan, ma_hien_thi, ma_tai_khoan, ten_benh_nhan, ngay_sinh, gioi_tinh,
                    nguoi_giam_ho, dia_chi, sdt)
                VALUES (?, ?, ?, ?, ?, 'NU', 'Người giám hộ thử', 'Địa chỉ thử', '0000000000')""")
                .params(ma, tenMoi(), chu.ma(), "Bé " + tenMoi(), ngaySinh).update();
        return ma.toString();
    }

    private String vacXin() {
        UUID loai = UUID.randomUUID();
        UUID ma = UUID.randomUUID();
        jdbc.sql("INSERT INTO loai_vac_xin VALUES (?, ?)").params(loai, "Loại " + tenMoi()).update();
        jdbc.sql("""
                INSERT INTO vac_xin (ma_vac_xin, ma_hien_thi, ma_loai_vac_xin, ten_vac_xin, phong_ngua_benh,
                    tuoi_toi_thieu_thang, don_gia)
                VALUES (?, ?, ?, ?, 'Bệnh thử', 0, 120000)""").params(ma, "T" + tenMoi(), loai, tenMoi()).update();
        return ma.toString();
    }

    /** Đợt 2 đến 24 tháng, 8:00 đến 10:00. */
    private String dot(String maVacXin, int conNgay, int soCho) {
        UUID ma = UUID.randomUUID();
        jdbc.sql("""
                INSERT INTO lich_tiem_chung (ma_lich_tiem, ma_vac_xin, ngay_tiem, gio_bat_dau, gio_ket_thuc,
                    so_luong_nguoi_tiem, tuoi_toi_thieu_thang, tuoi_toi_da_thang, dia_diem, ghi_chu)
                VALUES (?, ?::uuid, ?, '08:00', '10:00', ?, 2, 24, 'Trạm thử', 'Ghi chú nội bộ')""")
                .params(ma, maVacXin, homNay().plusDays(conNgay), soCho).update();
        return ma.toString();
    }

    private String dot(int soCho) {
        return dot(vacXin(), 10, soCho);
    }

    private static TrinhDuyet.PhanHoi dangKy(TrinhDuyet t, String maLich, String maBenhNhan) {
        return t.post(DANG_KY, Map.of("maLichTiem", maLich, "maBenhNhan", maBenhNhan, "phienBan", 0));
    }

    /** @return mã của đăng ký */
    private static String dangKyDuoc(TrinhDuyet t, String maLich, String maBenhNhan) {
        var kq = dangKy(t, maLich, maBenhNhan);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(201);
        return kq.data().get("maChiTietDkTiem").asString();
    }

    private static TrinhDuyet.PhanHoi huy(TrinhDuyet t, String maDangKy) {
        return t.put(DANG_KY + "/" + maDangKy + "/trang-thai", Map.of("trangThai", "DA_HUY"));
    }

    private static String ketQua(TrinhDuyet.PhanHoi kq) {
        return kq.ma() < 300 ? "" + kq.ma() : kq.ma() + " " + kq.code();
    }

    private int soConHieuLuc(String maLich) {
        return jdbc.sql("SELECT count(*) FROM chi_tiet_dk_tiem WHERE ma_lich_tiem = ?::uuid AND trang_thai <> 'DA_HUY'")
                .param(maLich).query(Integer.class).single();
    }

    private void doiNgay(String maLich, LocalDate ngay) {
        jdbc.sql("UPDATE lich_tiem_chung SET ngay_tiem = ? WHERE ma_lich_tiem = ?::uuid").params(ngay, maLich).update();
    }

    private static List<JsonNode> cacDong(TrinhDuyet.PhanHoi kq) {
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        return kq.data().get("items").valueStream().toList();
    }

    private JsonNode hoSoChoDot(String maLich, String maBenhNhan) {
        return cacDong(khach.get(DOT + "/" + maLich + "/ho-so")).stream()
                .filter(h -> h.get("maBenhNhan").asString().equals(maBenhNhan)).findFirst().orElseThrow();
    }

    private SimpleMailMessage thuVuaGui() {
        var thu = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, timeout(5000)).send(thu.capture());
        clearInvocations(mail);
        return thu.getValue();
    }

    /** Chờ kết quả gửi được ghi lại. */
    private void choThu(String maDangKy, String trangThai) {
        Awaitility.await().atMost(Duration.ofSeconds(5)).until(() -> jdbc
                .sql("SELECT trang_thai_thu FROM chi_tiet_dk_tiem WHERE ma_chi_tiet_dk_tiem = ?::uuid").param(maDangKy)
                .query(String.class).single().equals(trangThai));
    }

    @Test
    void KH02_xemDotRoiDangKy() {
        String vacXin = vacXin();
        String xa = dot(vacXin, 12, 5);
        String gan = dot(vacXin, 3, 1);
        dot(5);
        var cacDot = cacDong(khach.get(DOT + "?maVacXin=" + vacXin));
        assertThat(cacDot).extracting(d -> d.get("maLichTiem").asString()).containsExactly(gan, xa);
        assertThat(cacDot.getFirst().get("soChoConLai").asInt()).isEqualTo(1);
        assertThat(cacDot.getFirst().get("donGia").asInt()).isEqualTo(120000);
        assertThat(khach.get(DOT + "/" + gan).noiDung()).doesNotContain("Ghi chú nội bộ");

        var kq = dangKy(khach, gan, be);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(201);
        assertThat(kq.data().get("trangThai").asString()).isEqualTo("DA_DANG_KY");
        assertThat(kq.data().get("huyDuoc").asBoolean()).isTrue();
        assertThat(khach.get(DOT + "/" + gan).data().get("tinhTrang").asString()).isEqualTo("HET_CHO");
        // Hết chỗ vẫn hiện, để khách biết là có đợt này
        assertThat(cacDong(khach.get(DOT + "?maVacXin=" + vacXin))).hasSize(2);
        assertThat(cacDong(khach.get(DANG_KY))).singleElement()
                .satisfies(l -> assertThat(l.get("maLichTiem").asString()).isEqualTo(gan));
    }

    @ParameterizedTest
    @EnumSource(value = VaiTro.class, names = "KHACH_HANG", mode = EnumSource.Mode.EXCLUDE)
    void KH02_vaiTroKhacBiTuChoi(VaiTro vaiTro) {
        var t = dangNhapMoi(vaiTro);
        String lich = dot(5);
        assertThat(t.get(DOT).ma()).isEqualTo(403);
        assertThat(t.get(DOT + "/" + lich + "/ho-so").ma()).isEqualTo(403);
        assertThat(t.get(DANG_KY).ma()).isEqualTo(403);
        assertThat(dangKy(t, lich, be).ma()).isEqualTo(403);
        assertThat(huy(t, UUID.randomUUID().toString()).ma()).isEqualTo(403);
        assertThat(new TrinhDuyet(cong).get(DOT).ma()).isEqualTo(401);
    }

    @Test
    void KH02_duLieuSaiBiTuChoi() {
        assertThat(khach.post(DANG_KY, Map.of()).oLoi()).containsExactlyInAnyOrder("maLichTiem", "maBenhNhan",
                "phienBan");
        assertThat(ketQua(dangKy(khach, UUID.randomUUID().toString(), be))).isEqualTo("404 LICH_TIEM_KHONG_TON_TAI");
        String ma = dangKyDuoc(khach, dot(5), be);
        for (String trangThai : List.of("DA_TIEM", "VANG_MAT", "CHO_DAT_LICH", "DA_DANG_KY")) {
            assertThat(khach.put(DANG_KY + "/" + ma + "/trang-thai", Map.of("trangThai", trangThai)).ma())
                    .isEqualTo(400);
        }
    }

    /** Đợt còn một chỗ, hai người cùng đăng ký: đúng một người được. */
    @RepeatedTest(10)
    void QT01_conMotChoHaiNguoiCungDangKyThiChiMotNguoiDuoc() throws Exception {
        var nguoiHai = taoNguoi(VaiTro.KHACH_HANG);
        var khachHai = dangNhap(nguoiHai);
        String beHai = hoSo(nguoiHai, homNay().minusMonths(7));
        String lich = dot(1);
        var kq = dongThoi(() -> ketQua(dangKy(khach, lich, be)), () -> ketQua(dangKy(khachHai, lich, beHai)));
        assertThat(kq).containsExactlyInAnyOrder("201", "409 DOT_TIEM_HET_CHO");
        assertThat(soConHieuLuc(lich)).isEqualTo(1);
    }

    /** Người đến sau phải chờ người trước lưu xong rồi mới đếm chỗ. */
    @Test
    void QT01_phaiChoNguoiDangGiuKhoaDotTiem() throws Exception {
        String lich = dot(1);
        String beHai = hoSo(nguoi, homNay().minusMonths(7));
        try (var ketNoi = dataSource.getConnection()) {
            ketNoi.setAutoCommit(false);
            try (var lenh = ketNoi.createStatement()) {
                lenh.execute("SELECT 1 FROM lich_tiem_chung WHERE ma_lich_tiem = '" + lich + "' FOR UPDATE");
                var dangCho = CompletableFuture.supplyAsync(() -> ketQua(dangKy(khach, lich, be)));
                Thread.sleep(500);
                assertThat(dangCho).isNotDone();
                lenh.execute("""
                        INSERT INTO chi_tiet_dk_tiem (ma_chi_tiet_dk_tiem, ma_benh_nhan, ma_vac_xin, ma_lich_tiem,
                            trang_thai)
                        SELECT gen_random_uuid(), '%s', ma_vac_xin, ma_lich_tiem, 'DA_DANG_KY' FROM lich_tiem_chung
                        WHERE ma_lich_tiem = '%s'""".formatted(beHai, lich));
                ketNoi.commit();
                assertThat(dangCho.get()).isEqualTo("409 DOT_TIEM_HET_CHO");
            }
        }
    }

    @Test
    void QT01_hetChoBiTuChoiVaHuyThiTraLaiCho() {
        String lich = dot(1);
        String beHai = hoSo(nguoi, homNay().minusMonths(7));
        String ma = dangKyDuoc(khach, lich, be);
        assertThat(ketQua(dangKy(khach, lich, beHai))).isEqualTo("409 DOT_TIEM_HET_CHO");

        var kq = huy(khach, ma);
        assertThat(kq.ma()).as(kq.noiDung()).isEqualTo(200);
        assertThat(kq.data().get("trangThai").asString()).isEqualTo("DA_HUY");
        assertThat(kq.data().get("trungTamHuy").asBoolean()).isFalse();
        assertThat(khach.get(DOT + "/" + lich).data().get("soChoConLai").asInt()).isEqualTo(1);
        dangKyDuoc(khach, lich, beHai);
        assertThat(ketQua(huy(khach, ma))).isEqualTo("409 DANG_KY_DA_HUY");
        assertThat(soConHieuLuc(lich)).isEqualTo(1);
    }

    @Test
    void QT02_khongDangKyHaiLanTrongCungDotNhungHuyRoiThiDuoc() {
        String lich = dot(5);
        String ma = dangKyDuoc(khach, lich, be);
        assertThat(ketQua(dangKy(khach, lich, be))).isEqualTo("409 DA_DANG_KY_DOT_NAY");
        assertThat(hoSoChoDot(lich, be).get("lyDoKhongChon").asString()).isEqualTo("DA_DANG_KY");
        huy(khach, ma);
        assertThat(hoSoChoDot(lich, be).hasNonNull("lyDoKhongChon")).isFalse();
        dangKyDuoc(khach, lich, be);
    }

    /** Bấm hai lần vào chỗ cuối: phải được báo là đã đăng ký, không phải hết chỗ. */
    @RepeatedTest(3)
    void QT02_bamHaiLanCungLuc() throws Exception {
        String lich = dot(1);
        var kq = dongThoi(() -> ketQua(dangKy(khach, lich, be)), () -> ketQua(dangKy(khach, lich, be)));
        assertThat(kq).containsExactlyInAnyOrder("201", "409 DA_DANG_KY_DOT_NAY");
        assertThat(soConHieuLuc(lich)).isEqualTo(1);
    }

    /** Đợt 2 đến 24 tháng; tính cả tháng thứ 24. */
    @ParameterizedTest
    @CsvSource({"2, 1, CHUA_DU_TUOI", "2, 0,", "25, 1,", "25, 0, QUA_TUOI"})
    void QT05_tuoiTaiNgayTiem(int soThang, int treHonNgay, String lyDo) {
        String lich = dot(5);
        String maBe = hoSo(nguoi, homNay().plusDays(10).minusMonths(soThang).plusDays(treHonNgay));
        var h = hoSoChoDot(lich, maBe);
        assertThat(h.hasNonNull("lyDoKhongChon") ? h.get("lyDoKhongChon").asString() : null).isEqualTo(lyDo);
        var kq = dangKy(khach, lich, maBe);
        assertThat(ketQua(kq)).isEqualTo(lyDo == null ? "201" : "400 TUOI_KHONG_PHU_HOP");
        if (lyDo != null) {
            assertThat(kq.oLoi()).containsExactly("maBenhNhan");
            assertThat(soConHieuLuc(lich)).isZero();
        }
    }

    @Test
    void QT05_khongGioiHanTuoiToiDa() {
        String lich = dot(5);
        jdbc.sql("UPDATE lich_tiem_chung SET tuoi_toi_da_thang = NULL WHERE ma_lich_tiem = ?::uuid").param(lich)
                .update();
        dangKyDuoc(khach, lich, hoSo(nguoi, homNay().minusYears(70)));
    }

    @Test
    void QT09_khongDungDuocHoSoVaLichHenCuaNguoiKhac() {
        String lich = dot(5);
        String ma = dangKyDuoc(khach, lich, be);
        var khac = dangNhapMoi(VaiTro.KHACH_HANG);
        assertThat(ketQua(dangKy(khac, dot(5), be))).isEqualTo("404 HO_SO_KHONG_TON_TAI");
        assertThat(ketQua(huy(khac, ma))).isEqualTo("404 DANG_KY_KHONG_TON_TAI");
        assertThat(cacDong(khac.get(DANG_KY))).isEmpty();
        assertThat(cacDong(khac.get(DOT + "/" + lich + "/ho-so"))).isEmpty();
        assertThat(soConHieuLuc(lich)).isEqualTo(1);
        // Hồ sơ bị gỡ khỏi tài khoản thì lịch hẹn cũng không còn thấy được
        jdbc.sql("UPDATE benh_nhan SET ma_tai_khoan = NULL WHERE ma_benh_nhan = ?::uuid").param(be).update();
        assertThat(cacDong(khach.get(DANG_KY))).isEmpty();
        assertThat(ketQua(huy(khach, ma))).isEqualTo("404 DANG_KY_KHONG_TON_TAI");
    }

    @Test
    void KH02_dangKyVaHuyDenHetNgayHomTruoc() {
        String ngayMai = dot(vacXin(), 1, 5);
        String ma = dangKyDuoc(khach, ngayMai, be);
        huy(khach, ma);
        String lai = dangKyDuoc(khach, ngayMai, be);

        doiNgay(ngayMai, homNay());
        assertThat(ketQua(huy(khach, lai))).isEqualTo("409 HET_HAN_HUY_DANG_KY");
        assertThat(ketQua(dangKy(khach, ngayMai, hoSo(nguoi, homNay().minusMonths(6)))))
                .isEqualTo("409 HET_HAN_DANG_KY");
        assertThat(khach.get(DOT + "/" + ngayMai).data().get("tinhTrang").asString()).isEqualTo("NGUNG_NHAN");
        assertThat(cacDong(khach.get(DANG_KY))).singleElement()
                .satisfies(l -> assertThat(l.get("huyDuoc").asBoolean()).isFalse());
        doiNgay(ngayMai, homNay().minusDays(1));
        assertThat(cacDong(khach.get(DANG_KY))).isEmpty();
        assertThat(cacDong(khach.get(DANG_KY + "?nhom=DA_QUA"))).hasSize(2);
    }

    @Test
    void KH02_vacXinNgungSuDungKhongNhanDangKyMoi() {
        String vacXin = vacXin();
        String lich = dot(vacXin, 10, 5);
        jdbc.sql("UPDATE vac_xin SET trang_thai = false WHERE ma_vac_xin = ?::uuid").param(vacXin).update();
        assertThat(cacDong(khach.get(DOT + "?maVacXin=" + vacXin))).isEmpty();
        assertThat(ketQua(dangKy(khach, lich, be))).isEqualTo("400 VAC_XIN_NGUNG_SU_DUNG");
    }

    /** Chưa ai đăng ký thì Admin đổi được cả vắc xin và ngày; khách đang mở bản cũ không được đăng ký nhầm. */
    @Test
    void KH02_dotVuaDuocSuaThiPhaiXemLai() {
        String lich = dot(5);
        assertThat(khach.get(DOT + "/" + lich).data().get("phienBan").asInt()).isZero();
        jdbc.sql("UPDATE lich_tiem_chung SET ma_vac_xin = ?::uuid, phien_ban = 1 WHERE ma_lich_tiem = ?::uuid")
                .params(vacXin(), lich).update();
        assertThat(ketQua(dangKy(khach, lich, be))).isEqualTo("409 DU_LIEU_DA_THAY_DOI");
        assertThat(soConHieuLuc(lich)).isZero();
        int moi = khach.get(DOT + "/" + lich).data().get("phienBan").asInt();
        assertThat(khach.post(DANG_KY, Map.of("maLichTiem", lich, "maBenhNhan", be, "phienBan", moi)).ma())
                .isEqualTo(201);
    }

    @Test
    void KH02_lichKhacCungVacXinThiPhaiXacNhan() {
        String vacXin = vacXin();
        dangKyDuoc(khach, dot(vacXin, 5, 5), be);
        String sau = dot(vacXin, 20, 5);
        assertThat(hoSoChoDot(sau, be).get("ngayCungVacXin").valueStream().map(JsonNode::asString))
                .containsExactly(homNay().plusDays(5).toString());
        assertThat(ketQua(dangKy(khach, sau, be))).isEqualTo("409 CO_LICH_CUNG_VAC_XIN");
        assertThat(soConHieuLuc(sau)).isZero();
        assertThat(khach.post(DANG_KY, Map.of("maLichTiem", sau, "maBenhNhan", be, "phienBan", 0,
                "xacNhanTrungVacXin", true)).ma())
                .isEqualTo(201);
    }

    private static TrinhDuyet.PhanHoi huyDot(TrinhDuyet admin, String lich, int soDangKy) {
        return admin.put(LICH + lich + "/trang-thai", Map.of("lyDoHuy", "Tủ lạnh hỏng", "phienBan", 0, "soDangKy",
                soDangKy));
    }

    @RepeatedTest(3)
    void KH02_dangKyCungLucVoiHuyDotKhongDeSotDangKy() throws Exception {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        String lich = dot(5);
        var kq = dongThoi(() -> ketQua(dangKy(khach, lich, be)), () -> ketQua(huyDot(admin, lich, 0)));
        // Ai khóa được đợt trước thì người đó thành công
        assertThat(kq).isIn(List.of("201", "409 DU_LIEU_DA_THAY_DOI"), List.of("409 LICH_TIEM_DA_HUY", "200"));
        assertThat(soConHieuLuc(lich)).isEqualTo(kq.getFirst().equals("201") ? 1 : 0);
    }

    @Test
    void KH02_emailKhiDangKyVaKhiHuy() {
        String lich = dot(5);
        String ma = dangKyDuoc(khach, lich, be);
        var thu = thuVuaGui();
        String ten = jdbc.sql("SELECT ten_benh_nhan FROM benh_nhan WHERE ma_benh_nhan = ?::uuid").param(be)
                .query(String.class).single();
        assertThat(thu.getTo()).containsExactly(nguoi.email());
        assertThat(thu.getSubject()).startsWith("Đã đăng ký lịch tiêm ngày ").doesNotContain(ten);
        assertThat(thu.getText()).contains(ten, "08:00 đến 10:00", "Trạm thử", "http://localhost:5173/lich-hen")
                .doesNotContain("Ghi chú nội bộ");
        choThu(ma, "DA_GUI");

        huy(khach, ma);
        assertThat(thuVuaGui().getSubject()).startsWith("Đã hủy lịch tiêm ngày ");
        choThu(ma, "DA_GUI");

        // Bị từ chối thì không gửi gì
        huy(khach, ma);
        dangKy(khach, lich, hoSo(nguoi, homNay().minusYears(5)));
        verify(mail, after(500).never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void KH02_trungTamHuyDotThiBaoNguoiDangKy() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        String lich = dot(5);
        String tuHuy = dangKyDuoc(khach, lich, hoSo(nguoi, homNay().minusMonths(8)));
        thuVuaGui();
        huy(khach, tuHuy);
        thuVuaGui();
        String ma = dangKyDuoc(khach, lich, be);
        thuVuaGui();

        assertThat(ketQua(huyDot(admin, lich, 1))).isEqualTo("200");
        var thu = thuVuaGui();
        assertThat(thu.getTo()).containsExactly(nguoi.email());
        assertThat(thu.getText()).contains("Tủ lạnh hỏng");
        choThu(ma, "DA_GUI");
        // Vẫn ở phần sắp tới, để khách thấy dù bỏ sót email
        assertThat(cacDong(khach.get(DANG_KY))).singleElement().satisfies(l -> {
            assertThat(l.get("maChiTietDkTiem").asString()).isEqualTo(ma);
            assertThat(l.get("trungTamHuy").asBoolean()).isTrue();
            assertThat(l.get("lyDoHuy").asString()).isEqualTo("Tủ lạnh hỏng");
            assertThat(l.get("huyDuoc").asBoolean()).isFalse();
        });
        assertThat(cacDong(khach.get(DANG_KY + "?nhom=DA_QUA"))).singleElement().satisfies(l -> {
            assertThat(l.get("maChiTietDkTiem").asString()).isEqualTo(tuHuy);
            assertThat(l.get("trungTamHuy").asBoolean()).isFalse();
        });
        assertThat(ketQua(huy(khach, ma))).isEqualTo("409 DANG_KY_DA_HUY");
        assertThat(ketQua(dangKy(khach, lich, be))).isEqualTo("409 LICH_TIEM_DA_HUY");
    }

    @Test
    void KH02_doiGioHoacDiaDiemThiBaoConDoiSoLuongThiKhong() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        var bacSi = taoNguoi(VaiTro.Y_TE);
        String lich = dot(5);
        String ma = dangKyDuoc(khach, lich, be);
        thuVuaGui();
        choThu(ma, "DA_GUI");

        var l = admin.get(LICH + lich).data();
        Map<String, Object> m = new HashMap<>();
        m.put("maVacXin", l.get("maVacXin").asString());
        m.put("ngayTiem", l.get("ngayTiem").asString());
        m.put("gioBatDau", "08:00");
        m.put("gioKetThuc", "10:00");
        m.put("soLuongNguoiTiem", 9);
        m.put("tuoiToiThieuThang", 2);
        m.put("tuoiToiDaThang", 24);
        m.put("diaDiem", "Trạm thử");
        m.put("ghiChu", "Khác");
        m.put("maNhanVien", List.of(jdbc.sql("SELECT ma_nhan_vien FROM nhan_vien WHERE ma_tai_khoan = ?")
                .param(bacSi.ma()).query(UUID.class).single()));
        assertThat(ketQua(sua(admin, LICH + lich, m))).isEqualTo("200");
        verify(mail, after(500).never()).send(any(SimpleMailMessage.class));

        m.put("gioBatDau", "09:30");
        m.put("gioKetThuc", "11:30");
        m.put("diaDiem", "Nhà văn hóa");
        assertThat(ketQua(sua(admin, LICH + lich, m))).isEqualTo("200");
        var thu = thuVuaGui();
        assertThat(thu.getTo()).containsExactly(nguoi.email());
        assertThat(thu.getText()).contains("09:30 đến 11:30", "Nhà văn hóa", "08:00 đến 10:00", "Trạm thử");
        choThu(ma, "DA_GUI");
    }

    @Test
    void QT10_emailLoiThiDangKyVanConVaNhanVienBietDeGoi(CapturedOutput output) {
        doThrow(new MailSendException("550 <" + nguoi.email() + "> bị từ chối")).when(mail)
                .send(any(SimpleMailMessage.class));
        String lich = dot(5);
        String ma = dangKyDuoc(khach, lich, be);
        choThu(ma, "LOI");
        assertThat(soConHieuLuc(lich)).isEqualTo(1);
        assertThat(cacDong(khach.get(DANG_KY))).hasSize(1);
        assertThat(output.getAll()).contains("maTaiKhoan=" + nguoi.ma()).doesNotContain(nguoi.email());

        var bacSi = dangNhapMoi(VaiTro.Y_TE);
        assertThat(cacDong(bacSi.get(LICH + lich + "/dang-ky?chuaBao=true"))).singleElement()
                .satisfies(n -> assertThat(n.get("chuaBaoDuoc").asBoolean()).isTrue());
    }

    @Test
    void QT10_hoSoDaGoTaiKhoanVaThuChoQuaLauCungLaChuaBaoDuoc() {
        var admin = dangNhapMoi(VaiTro.ADMIN);
        String lich = dot(5);
        String ma = dangKyDuoc(khach, lich, be);
        choThu(ma, "DA_GUI");
        String chuaBao = LICH + lich + "/dang-ky?chuaBao=true";
        assertThat(cacDong(admin.get(chuaBao))).isEmpty();
        // Máy chủ tắt giữa chừng
        String cho = "UPDATE chi_tiet_dk_tiem SET trang_thai_thu = 'CHO_GUI', thoi_diem_thu = now() - ?::interval"
                + " WHERE ma_chi_tiet_dk_tiem = ?::uuid";
        String dangGui = LICH + lich + "/dang-ky?dangGui=true";
        assertThat(cacDong(admin.get(dangGui))).isEmpty();
        jdbc.sql(cho).params("1 minute", ma).update();
        assertThat(cacDong(admin.get(chuaBao))).isEmpty();
        assertThat(cacDong(admin.get(dangGui))).hasSize(1);
        jdbc.sql(cho).params("11 minutes", ma).update();
        assertThat(cacDong(admin.get(chuaBao))).hasSize(1);
        assertThat(cacDong(admin.get(dangGui))).isEmpty();

        // Đợt đông người còn đang gửi: email chờ đến lượt được làm mới, email đã bị thay thì không
        UUID maDangKy = UUID.fromString(ma);
        UUID maThu = jdbc.sql("SELECT ma_thu FROM chi_tiet_dk_tiem WHERE ma_chi_tiet_dk_tiem = ?").param(maDangKy)
                .query(UUID.class).single();
        cacDangKy.lamMoiThuDangCho(List.of(maDangKy), List.of(UUID.randomUUID()), Instant.now());
        assertThat(cacDong(admin.get(chuaBao))).hasSize(1);
        cacDangKy.lamMoiThuDangCho(List.of(maDangKy), List.of(maThu), Instant.now());
        assertThat(cacDong(admin.get(chuaBao))).isEmpty();
        assertThat(cacDong(admin.get(dangGui))).hasSize(1);

        clearInvocations(mail);
        jdbc.sql("UPDATE benh_nhan SET ma_tai_khoan = NULL WHERE ma_benh_nhan = ?::uuid").param(be).update();
        assertThat(ketQua(huyDot(admin, lich, 1))).isEqualTo("200");
        choThu(ma, "LOI");
        assertThat(cacDong(admin.get(chuaBao))).hasSize(1);
        verify(mail, never()).send(any(SimpleMailMessage.class));
    }
}
