package vn.tiemchung;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import vn.tiemchung.common.security.OpaqueToken;
import vn.tiemchung.common.security.VaiTro;
import vn.tiemchung.taikhoan.dto.request.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.service.MatKhauService;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "tiem-chung.admin-dau-tien.ten-dang-nhap=admin.dau.tien",
        "tiem-chung.admin-dau-tien.email=admin.dau.tien@example.com",
        "tiem-chung.admin-dau-tien.mat-khau=" + KiemThuApi.MAT_KHAU_ADMIN_DAU_TIEN})
@Import(PostgresTestConfig.class)
public abstract class KiemThuApi {

    protected static final String MAT_KHAU_ADMIN_DAU_TIEN = "admin-dau-tien-123";
    protected static final String MAT_KHAU = "mat-khau-thu-1";

    protected record Nguoi(UUID ma, String ten) {

        public String email() {
            return ten + "@example.com";
        }
    }

    @LocalServerPort
    protected int cong;

    @Autowired
    protected JdbcClient jdbc;

    @Autowired
    protected TaiKhoanService taiKhoanService;

    @Autowired
    protected MatKhauService matKhauService;

    @MockitoBean
    protected JavaMailSender mail;

    protected static String tenMoi() {
        return "u" + UUID.randomUUID().toString().substring(0, 12);
    }

    protected static Map<String, Object> thongTin(String ten, VaiTro... vaiTro) {
        Map<String, Object> m = new HashMap<>();
        m.put("tenDangNhap", ten);
        m.put("hoTen", "Người Thử");
        m.put("email", ten + "@example.com");
        m.put("vaiTro", vaiTro);
        return m;
    }

    /** Tài khoản đã đổi mật khẩu tạm thành MAT_KHAU. */
    protected Nguoi taoNguoi(VaiTro... vaiTro) {
        String ten = tenMoi();
        var tam = taiKhoanService.tao(new TaoTaiKhoanRequest(ten, "Người Thử", ten + "@example.com", null, null,
                null, null, null, Set.of(vaiTro)));
        matKhauService.doiMatKhau(tam.maTaiKhoan(), tam.matKhauTam(), MAT_KHAU);
        return new Nguoi(tam.maTaiKhoan(), ten);
    }

    protected TrinhDuyet dangNhap(Nguoi nguoi) {
        var t = new TrinhDuyet(cong);
        if (t.dangNhap(nguoi.ten(), MAT_KHAU).ma() != 201) {
            throw new AssertionError("Không đăng nhập được " + nguoi.ten());
        }
        return t;
    }

    protected TrinhDuyet dangNhapMoi(VaiTro... vaiTro) {
        return dangNhap(taoNguoi(vaiTro));
    }

    /** Mở form rồi lưu ngay: gửi kèm số phiên bản vừa đọc được. */
    protected static TrinhDuyet.PhanHoi sua(TrinhDuyet t, String duongDan, Map<String, Object> yeuCau) {
        Map<String, Object> m = new HashMap<>(yeuCau);
        m.put("phienBan", t.get(duongDan).data().get("phienBan").asInt());
        return t.put(duongDan, m);
    }

    /** @param khoa ví dụ "DANG_NHAP:ten" hoặc "DAT_LAI:email" */
    protected void choHetGioiHan(String khoa) {
        int so = jdbc.sql("UPDATE gioi_han_thu SET het_han = now() - interval '1 second' WHERE khoa = ?")
                .param(OpaqueToken.hash(khoa)).update();
        if (so != 1) {
            throw new AssertionError("Chưa đếm " + khoa);
        }
    }

    /** Chạy hai việc cùng xuất phát một lúc. */
    protected static <T> List<T> dongThoi(Callable<T> a, Callable<T> b) throws Exception {
        var vach = new CyclicBarrier(2);
        try (var luong = Executors.newFixedThreadPool(2)) {
            var fa = luong.submit(() -> {
                vach.await();
                return a.call();
            });
            var fb = luong.submit(() -> {
                vach.await();
                return b.call();
            });
            return List.of(fa.get(), fb.get());
        }
    }
}
