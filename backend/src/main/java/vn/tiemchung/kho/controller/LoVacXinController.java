package vn.tiemchung.kho.controller;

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
import vn.tiemchung.kho.dto.TinhTrangLo;
import vn.tiemchung.kho.dto.request.DieuChinhTonRequest;
import vn.tiemchung.kho.dto.request.NhapLoRequest;
import vn.tiemchung.kho.dto.request.SuaLoRequest;
import vn.tiemchung.kho.dto.response.DieuChinhTonResponse;
import vn.tiemchung.kho.dto.response.LoVacXinResponse;
import vn.tiemchung.kho.service.LoVacXinService;

/** KHO-02. Response có giá nhập nên chỉ kho và quản trị viên được gọi. */
@RestController
@RequestMapping("/api/v1/lo-vac-xin")
@PreAuthorize("hasAnyRole('KHO', 'ADMIN')")
@RequiredArgsConstructor
class LoVacXinController {

    private final LoVacXinService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<LoVacXinResponse>>> tim(
            @RequestParam(required = false) TinhTrangLo tinhTrang,
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tinhTrang, trang)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<LoVacXinResponse>> xem(@PathVariable UUID ma) {
        return ResponseEntity.ok(ApiResponse.ok(service.xem(ma)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<LoVacXinResponse>> nhap(@Valid @RequestBody NhapLoRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.nhap(yeuCau)));
    }

    @PutMapping("/{ma}")
    ResponseEntity<ApiResponse<LoVacXinResponse>> sua(
            @PathVariable UUID ma, @Valid @RequestBody SuaLoRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.sua(ma, yeuCau)));
    }

    @GetMapping("/{ma}/dieu-chinh")
    ResponseEntity<ApiResponse<PageResponse<DieuChinhTonResponse>>> lichSuDieuChinh(
            @PathVariable UUID ma, @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.lichSuDieuChinh(ma, trang)));
    }

    /** Trả về lô với số lượng mới. */
    @PostMapping("/{ma}/dieu-chinh")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<LoVacXinResponse>> dieuChinhTon(
            @PathVariable UUID ma, @Valid @RequestBody DieuChinhTonRequest yeuCau,
            @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.dieuChinhTon(ma, yeuCau, nguoi.maTaiKhoan())));
    }
}
