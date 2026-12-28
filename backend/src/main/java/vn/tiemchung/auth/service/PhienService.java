package vn.tiemchung.auth.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.auth.dto.PhienMoi;
import vn.tiemchung.auth.dto.request.DangNhapRequest;
import vn.tiemchung.auth.dto.request.DoiMatKhauRequest;
import vn.tiemchung.auth.dto.response.NguoiDungResponse;
import vn.tiemchung.auth.dto.response.PhienResponse;
import vn.tiemchung.auth.mapper.NguoiDungMapper;
import vn.tiemchung.auth.repository.RefreshTokenRepository;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.security.GioiHanThu;
import vn.tiemchung.common.security.JwtService;
import vn.tiemchung.common.security.OpaqueToken;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;
import vn.tiemchung.taikhoan.service.MatKhauService;

/**
 * TK-01. Refresh token mang phiên bản của tài khoản lúc đăng nhập, nên khóa tài khoản, đổi quyền hay
 * đổi mật khẩu cũng làm nó mất hiệu lực. Token không đổi sau mỗi lần làm mới, để nhiều tab mở cùng lúc
 * không làm mất phiên của nhau.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class PhienService {

    private final MatKhauService matKhau;
    private final GioiHanThu gioiHan;
    private final RefreshTokenRepository refreshToken;
    private final JwtService jwt;
    private final AppProperties properties;
    private final NguoiDungMapper mapper;

    /** @param tokenCu refresh token trình duyệt đang giữ, hoặc null */
    @Transactional(noRollbackFor = AppException.class) // giữ lại số lần sai đã đếm
    public PhienMoi dangNhap(DangNhapRequest yeuCau, String tokenCu) {
        gioiHan.demDangNhap(yeuCau.tenDangNhap());
        TaiKhoanDangNhap t = matKhau.xacThuc(yeuCau.tenDangNhap(), yeuCau.matKhau())
                .orElseThrow(() -> new AppException(ErrorCode.SAI_THONG_TIN_DANG_NHAP));
        gioiHan.xoaDangNhap(yeuCau.tenDangNhap());
        dangXuat(tokenCu);
        refreshToken.xoaHetHan(t.maTaiKhoan());
        PhienMoi moi = moPhien(t);
        log.info("Đăng nhập thành công maTaiKhoan={}", t.maTaiKhoan());
        return moi;
    }

    /** @param token refresh token trong cookie, hoặc null */
    public PhienResponse lamMoi(String token) {
        if (token == null) {
            throw phienHetHan();
        }
        return refreshToken.giaHan(OpaqueToken.hash(token), properties.refreshToken().hanDung())
                .flatMap(c -> matKhau.tim(c.maTaiKhoan(), c.phienBanPhien()))
                .map(this::phien)
                .orElseThrow(PhienService::phienHetHan);
    }

    /** @param token refresh token trong cookie, hoặc null */
    public void dangXuat(String token) {
        if (token != null) {
            refreshToken.xoa(OpaqueToken.hash(token));
        }
    }

    /** Kết thúc mọi phiên của tài khoản rồi mở lại một phiên cho người đang đổi. */
    public PhienMoi doiMatKhau(UUID maTaiKhoan, DoiMatKhauRequest yeuCau) {
        TaiKhoanDangNhap t = matKhau.doiMatKhau(maTaiKhoan, yeuCau.matKhauHienTai(), yeuCau.matKhauMoi());
        refreshToken.xoaCua(maTaiKhoan);
        return moPhien(t);
    }

    @Transactional(readOnly = true)
    public NguoiDungResponse nguoiDung(UUID maTaiKhoan) {
        return mapper.toResponse(matKhau.tim(maTaiKhoan)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED)));
    }

    private PhienMoi moPhien(TaiKhoanDangNhap t) {
        String token = OpaqueToken.generate();
        refreshToken.them(OpaqueToken.hash(token), t.maTaiKhoan(), t.phienBanPhien(),
                properties.refreshToken().hanDung());
        return new PhienMoi(token, phien(t));
    }

    private PhienResponse phien(TaiKhoanDangNhap t) {
        return new PhienResponse(jwt.issue(t.maTaiKhoan(), t.phienBanPhien()), mapper.toResponse(t));
    }

    private static AppException phienHetHan() {
        return new AppException(ErrorCode.PHIEN_HET_HAN);
    }
}
