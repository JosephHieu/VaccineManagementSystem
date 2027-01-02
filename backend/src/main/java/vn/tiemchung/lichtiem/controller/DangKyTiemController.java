package vn.tiemchung.lichtiem.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.security.CurrentUser;
import vn.tiemchung.lichtiem.dto.NhomLichHen;
import vn.tiemchung.lichtiem.dto.request.DangKyTiemRequest;
import vn.tiemchung.lichtiem.dto.request.DoiTrangThaiDangKyRequest;
import vn.tiemchung.lichtiem.dto.response.LichHenResponse;
import vn.tiemchung.lichtiem.service.DangKyTiemService;

/** KH-02. Chỉ thấy lịch hẹn của hồ sơ thuộc tài khoản đang đăng nhập (QT-09). */
@RestController
@RequestMapping("/api/v1/dang-ky-tiem")
@PreAuthorize("hasRole('KHACH_HANG')")
@RequiredArgsConstructor
class DangKyTiemController {

    private final DangKyTiemService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<LichHenResponse>>> lichHen(
            @RequestParam(defaultValue = "SAP_TOI") NhomLichHen nhom,
            @ParameterObject @PageableDefault(size = 20) Pageable trang,
            @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.ok(ApiResponse.ok(service.lichHen(nguoi.maTaiKhoan(), nhom, trang)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<LichHenResponse>> dangKy(
            @Valid @RequestBody DangKyTiemRequest yeuCau, @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.dangKy(nguoi.maTaiKhoan(), yeuCau)));
    }

    /** Khách chỉ đổi được sang đã hủy. */
    @PutMapping("/{ma}/trang-thai")
    ResponseEntity<ApiResponse<LichHenResponse>> huy(@PathVariable UUID ma,
            @Valid @RequestBody DoiTrangThaiDangKyRequest yeuCau, @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.ok(ApiResponse.ok(service.doiTrangThai(nguoi.maTaiKhoan(), ma, yeuCau)));
    }
}
