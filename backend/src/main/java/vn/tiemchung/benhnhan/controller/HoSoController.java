package vn.tiemchung.benhnhan.controller;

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
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.benhnhan.dto.request.SuaLienHeRequest;
import vn.tiemchung.benhnhan.dto.request.ThemHoSoRequest;
import vn.tiemchung.benhnhan.dto.response.HoSoResponse;
import vn.tiemchung.benhnhan.service.HoSoService;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.security.CurrentUser;

/** KH-03. Chỉ thấy hồ sơ thuộc tài khoản đang đăng nhập (QT-09). */
@RestController
@RequestMapping("/api/v1/ho-so")
@PreAuthorize("hasRole('KHACH_HANG')")
@RequiredArgsConstructor
class HoSoController {

    private final HoSoService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<HoSoResponse>>> danhSach(
            @ParameterObject @PageableDefault(size = 20, sort = "maHienThi") Pageable trang,
            @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.ok(ApiResponse.ok(service.danhSach(nguoi.maTaiKhoan(), trang)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<HoSoResponse>> xem(@PathVariable UUID ma, @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.ok(ApiResponse.ok(service.xem(nguoi.maTaiKhoan(), ma)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<HoSoResponse>> them(
            @Valid @RequestBody ThemHoSoRequest yeuCau, @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.them(nguoi.maTaiKhoan(), yeuCau)));
    }

    @PutMapping("/{ma}/lien-he")
    ResponseEntity<ApiResponse<HoSoResponse>> suaLienHe(@PathVariable UUID ma,
            @Valid @RequestBody SuaLienHeRequest yeuCau, @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.ok(ApiResponse.ok(service.suaLienHe(nguoi.maTaiKhoan(), ma, yeuCau)));
    }
}
