package vn.tiemchung.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.auth.dto.PhienMoi;
import vn.tiemchung.auth.dto.request.DangNhapRequest;
import vn.tiemchung.auth.dto.request.DatLaiMatKhauRequest;
import vn.tiemchung.auth.dto.request.DoiMatKhauRequest;
import vn.tiemchung.auth.dto.request.QuenMatKhauRequest;
import vn.tiemchung.auth.dto.response.NguoiDungResponse;
import vn.tiemchung.auth.dto.response.PhienResponse;
import vn.tiemchung.auth.service.PhienService;
import vn.tiemchung.auth.service.QuenMatKhauService;
import vn.tiemchung.common.config.AppProperties;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.security.CurrentUser;
import vn.tiemchung.common.security.service.GioiHanThuService;

/** TK-01 và TK-02. */
@RestController
@RequestMapping(AuthController.DUONG_DAN)
@RequiredArgsConstructor
class AuthController {

    static final String DUONG_DAN = "/api/v1/auth";
    private static final String COOKIE = "refresh_token";

    private final PhienService phien;
    private final QuenMatKhauService quenMatKhau;
    private final GioiHanThuService gioiHan;
    private final AppProperties properties;

    /** Đăng nhập. */
    @PostMapping("/phien")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<PhienResponse>> dangNhap(@Valid @RequestBody DangNhapRequest yeuCau,
            @CookieValue(name = COOKIE, required = false) String refreshToken) {
        return kemCookie(HttpStatus.CREATED, phien.dangNhap(yeuCau, refreshToken));
    }

    /** Đăng xuất. */
    @DeleteMapping("/phien")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", useReturnTypeSchema = true)
    ResponseEntity<Void> dangXuat(@CookieValue(name = COOKIE, required = false) String refreshToken) {
        phien.dangXuat(refreshToken);
        return xoaCookie();
    }

    /** Cấp access token mới từ refresh token trong cookie. */
    @PostMapping("/access-token")
    ResponseEntity<ApiResponse<PhienResponse>> lamMoi(@CookieValue(name = COOKIE, required = false) String refreshToken) {
        return ResponseEntity.ok(ApiResponse.ok(phien.lamMoi(refreshToken)));
    }

    @GetMapping("/nguoi-dung")
    ResponseEntity<ApiResponse<NguoiDungResponse>> nguoiDung(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(ApiResponse.ok(phien.nguoiDung(user.maTaiKhoan())));
    }

    @PutMapping("/mat-khau")
    ResponseEntity<ApiResponse<PhienResponse>> doiMatKhau(
            @Valid @RequestBody DoiMatKhauRequest yeuCau, @AuthenticationPrincipal CurrentUser user) {
        return kemCookie(HttpStatus.OK, phien.doiMatKhau(user.maTaiKhoan(), yeuCau));
    }

    /** Luôn trả lời như nhau, ngay lập tức, để không lộ email nào có tài khoản. */
    @PostMapping("/yeu-cau-dat-lai-mat-khau")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<Void>> quenMatKhau(@Valid @RequestBody QuenMatKhauRequest yeuCau) {
        gioiHan.demYeuCauDatLai(yeuCau.email());
        quenMatKhau.guiLienKet(yeuCau.email());
        return ResponseEntity.accepted().body(
                ApiResponse.message("Nếu email thuộc một tài khoản đang hoạt động, liên kết sẽ được gửi đến"));
    }

    /** Đặt lại mật khẩu bằng token trong email; thành công thì trình duyệt này cũng bị đăng xuất. */
    @PostMapping("/mat-khau-moi")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", useReturnTypeSchema = true)
    ResponseEntity<Void> datLaiMatKhau(@Valid @RequestBody DatLaiMatKhauRequest yeuCau,
            @CookieValue(name = COOKIE, required = false) String refreshToken) {
        phien.datLaiMatKhau(yeuCau, refreshToken);
        return xoaCookie();
    }

    private ResponseEntity<Void> xoaCookie() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("").maxAge(0).build().toString()).build();
    }

    private ResponseEntity<ApiResponse<PhienResponse>> kemCookie(HttpStatus status, PhienMoi moi) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie(moi.refreshToken()).build().toString())
                .body(ApiResponse.ok(moi.phien()));
    }

    /** Không đặt Max-Age khi đăng nhập, nên đóng trình duyệt là hết phiên; hạn thật do database giữ. */
    private ResponseCookie.ResponseCookieBuilder cookie(String giaTri) {
        return ResponseCookie.from(COOKIE, giaTri).path(DUONG_DAN).httpOnly(true).sameSite("Strict")
                .secure(properties.refreshToken().cookieSecure());
    }
}
