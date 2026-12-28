package vn.tiemchung.taikhoan.service;

import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.security.GioiHanThu;
import vn.tiemchung.common.security.OpaqueToken;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;
import vn.tiemchung.taikhoan.dto.YeuCauDatLai;
import vn.tiemchung.taikhoan.entity.TaiKhoan;
import vn.tiemchung.taikhoan.mapper.TaiKhoanMapper;
import vn.tiemchung.taikhoan.repository.TaiKhoanRepository;
import vn.tiemchung.taikhoan.repository.TokenDatLaiRepository;

/** Phần tài khoản mà tính năng auth cần: tra cứu, đổi và đặt lại mật khẩu. */
@Service
@Transactional
@Slf4j
public class MatKhauService {

    private final TaiKhoanRepository taiKhoan;
    private final TokenDatLaiRepository token;
    private final PasswordEncoder bam;
    private final AppProperties properties;
    private final TaiKhoanMapper mapper;
    private final GioiHanThu gioiHan;
    /** So với giá trị này khi tên không tồn tại, để thời gian trả lời không tiết lộ điều đó. */
    private final String bamGia;

    // Viết tay vì bamGia phải được tính một lần lúc khởi tạo
    MatKhauService(TaiKhoanRepository taiKhoan, TokenDatLaiRepository token, PasswordEncoder bam,
            AppProperties properties, TaiKhoanMapper mapper, GioiHanThu gioiHan) {
        this.taiKhoan = taiKhoan;
        this.token = token;
        this.bam = bam;
        this.properties = properties;
        this.mapper = mapper;
        this.gioiHan = gioiHan;
        this.bamGia = bam.encode(MatKhau.sinhTam());
    }

    /** Rỗng khi sai tên, sai mật khẩu hoặc bị khóa; không cho biết lý do nào (TK-01). */
    @Transactional(readOnly = true)
    public Optional<TaiKhoanDangNhap> xacThuc(String tenDangNhap, String matKhau) {
        Optional<TaiKhoan> t = taiKhoan.timTheoTenDangNhap(TaiKhoanService.chuanHoa(tenDangNhap));
        boolean dung = bam.matches(matKhau, t.map(TaiKhoan::getMatKhau).orElse(bamGia));
        return t.filter(x -> dung && x.isTrangThai()).map(mapper::toDangNhap);
    }

    /** Rỗng khi tài khoản bị khóa hoặc phiên bản đã cũ. */
    @Transactional(readOnly = true)
    public Optional<TaiKhoanDangNhap> tim(UUID ma, int phienBanPhien) {
        return tim(ma).filter(t -> t.phienBanPhien() == phienBanPhien);
    }

    /** Rỗng khi không có tài khoản hoặc tài khoản bị khóa. */
    @Transactional(readOnly = true)
    public Optional<TaiKhoanDangNhap> tim(UUID ma) {
        return taiKhoan.timKemQuyen(ma).filter(TaiKhoan::isTrangThai).map(mapper::toDangNhap);
    }

    /** Mọi phiên cũ hết hiệu lực; kết quả mang phiên bản mới để mở lại phiên đang dùng. */
    public TaiKhoanDangNhap doiMatKhau(UUID ma, String hienTai, String moi) {
        TaiKhoan t = taiKhoan.timDeSua(ma).orElseThrow();
        if (!bam.matches(hienTai, t.getMatKhau())) {
            throw new AppException(ErrorCode.MAT_KHAU_HIEN_TAI_SAI, "matKhauHienTai");
        }
        MatKhau.kiemTra(moi);
        if (moi.equals(hienTai)) {
            throw MatKhau.loi(ErrorCode.MAT_KHAU_MOI_TRUNG_CU);
        }
        t.datMatKhau(bam.encode(moi), false);
        token.xoaCua(ma);
        log.info("Đổi mật khẩu thành công maTaiKhoan={}", ma);
        return mapper.toDangNhap(t);
    }

    /** Rỗng khi email không thuộc tài khoản nào đang hoạt động. Liên kết cũ mất hiệu lực. */
    public Optional<YeuCauDatLai> taoToken(String email) {
        return taiKhoan.timMaTheoEmail(TaiKhoanService.chuanHoa(email))
                .flatMap(taiKhoan::timDeSua)
                .filter(TaiKhoan::isTrangThai)
                .map(t -> {
                    String goc = OpaqueToken.generate();
                    token.xoaCua(t.getMaTaiKhoan());
                    token.them(t.getMaTaiKhoan(), OpaqueToken.hash(goc), properties.hanDatLaiMatKhau());
                    return new YeuCauDatLai(t.getMaTaiKhoan(), t.getEmail(), t.getHoTen(), goc);
                });
    }

    public void datLai(String tokenGoc, String moi) {
        MatKhau.kiemTra(moi);
        String tokenBam = OpaqueToken.hash(tokenGoc);
        TaiKhoan t = token.timTaiKhoan(tokenBam).flatMap(taiKhoan::timDeSua).orElseThrow(MatKhauService::lienKetHong);
        if (!t.isTrangThai() || !token.suDung(tokenBam)) {
            throw lienKetHong();
        }
        t.datMatKhau(bam.encode(moi), false);
        gioiHan.xoaDangNhap(t.getTenDangNhap());
        log.info("Đặt lại mật khẩu thành công maTaiKhoan={}", t.getMaTaiKhoan());
    }

    private static AppException lienKetHong() {
        return new AppException(ErrorCode.LIEN_KET_DAT_LAI_KHONG_HOP_LE);
    }
}
