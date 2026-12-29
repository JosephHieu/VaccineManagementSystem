package vn.tiemchung.auth.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.auth.dto.PhienMoi;
import vn.tiemchung.auth.dto.request.DangNhapRequest;
import vn.tiemchung.auth.dto.request.DatLaiMatKhauRequest;
import vn.tiemchung.auth.dto.request.DoiMatKhauRequest;
import vn.tiemchung.auth.dto.response.NguoiDungResponse;
import vn.tiemchung.auth.dto.response.PhienResponse;
import vn.tiemchung.auth.mapper.NguoiDungMapper;
import vn.tiemchung.auth.repository.RefreshTokenRepository;
import vn.tiemchung.auth.service.PhienService;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.security.OpaqueToken;
import vn.tiemchung.common.security.service.GioiHanThuService;
import vn.tiemchung.common.security.service.JwtService;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;
import vn.tiemchung.taikhoan.service.MatKhauService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class PhienServiceImpl implements PhienService {

    private final MatKhauService matKhau;
    private final GioiHanThuService gioiHan;
    private final RefreshTokenRepository refreshToken;
    private final JwtService jwt;
    private final AppProperties properties;
    private final NguoiDungMapper mapper;

    @Override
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

    @Override
    public PhienResponse lamMoi(String token) {
        if (token == null) {
            throw phienHetHan();
        }
        return refreshToken.giaHan(OpaqueToken.hash(token), properties.refreshToken().hanDung())
                .flatMap(c -> matKhau.tim(c.maTaiKhoan(), c.phienBanPhien()))
                .map(this::phien)
                .orElseThrow(PhienServiceImpl::phienHetHan);
    }

    @Override
    public void dangXuat(String token) {
        if (token != null) {
            refreshToken.xoa(OpaqueToken.hash(token));
        }
    }

    @Override
    public PhienMoi doiMatKhau(UUID maTaiKhoan, DoiMatKhauRequest yeuCau) {
        TaiKhoanDangNhap t = matKhau.doiMatKhau(maTaiKhoan, yeuCau.matKhauHienTai(), yeuCau.matKhauMoi());
        refreshToken.xoaCua(maTaiKhoan);
        return moPhien(t);
    }

    @Override
    public void datLaiMatKhau(DatLaiMatKhauRequest yeuCau, String token) {
        matKhau.datLai(yeuCau.token(), yeuCau.matKhauMoi());
        dangXuat(token);
    }

    @Override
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
