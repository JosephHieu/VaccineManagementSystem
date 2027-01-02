package vn.tiemchung.lichtiem.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.security.CurrentUser;
import vn.tiemchung.lichtiem.dto.response.DotTiemResponse;
import vn.tiemchung.lichtiem.dto.response.HoSoDangKyResponse;
import vn.tiemchung.lichtiem.service.DangKyTiemService;

/** KH-02: đợt tiêm theo cách nhìn của khách. Nhân viên dùng {@link LichTiemController}. */
@RestController
@RequestMapping("/api/v1/dot-tiem")
@PreAuthorize("hasRole('KHACH_HANG')")
@RequiredArgsConstructor
class DotTiemController {

    private final DangKyTiemService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<DotTiemResponse>>> sapToi(
            @RequestParam(required = false) UUID maVacXin,
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.dotSapToi(maVacXin, trang)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<DotTiemResponse>> xem(@PathVariable UUID ma) {
        return ResponseEntity.ok(ApiResponse.ok(service.xemDot(ma)));
    }

    @GetMapping("/{ma}/ho-so")
    ResponseEntity<ApiResponse<PageResponse<HoSoDangKyResponse>>> hoSo(
            @PathVariable UUID ma, @ParameterObject @PageableDefault(size = 20, sort = "maHienThi") Pageable trang,
            @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.ok(ApiResponse.ok(service.hoSoChoDot(nguoi.maTaiKhoan(), ma, trang)));
    }
}
