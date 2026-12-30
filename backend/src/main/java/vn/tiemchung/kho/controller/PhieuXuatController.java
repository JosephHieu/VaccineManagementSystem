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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.security.CurrentUser;
import vn.tiemchung.kho.dto.LyDoXuat;
import vn.tiemchung.kho.dto.request.XuatKhoRequest;
import vn.tiemchung.kho.dto.response.PhieuXuatResponse;
import vn.tiemchung.kho.dto.response.XuatKhoResponse;
import vn.tiemchung.kho.service.PhieuXuatService;

/** KHO-03. Phiếu đã lập không sửa, không xóa nên không có PUT và DELETE. */
@RestController
@RequestMapping("/api/v1/phieu-xuat")
@PreAuthorize("hasAnyRole('KHO', 'ADMIN')")
@RequiredArgsConstructor
class PhieuXuatController {

    private final PhieuXuatService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<PhieuXuatResponse>>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(required = false) LyDoXuat lyDo,
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tuKhoa, lyDo, trang)));
    }

    @GetMapping("/theo-yeu-cau/{maYeuCau}")
    ResponseEntity<ApiResponse<PhieuXuatResponse>> xemTheoYeuCau(@PathVariable UUID maYeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.xemTheoYeuCau(maYeuCau)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<XuatKhoResponse>> xuat(
            @Valid @RequestBody XuatKhoRequest yeuCau, @AuthenticationPrincipal CurrentUser nguoi) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.xuat(yeuCau, nguoi.maTaiKhoan())));
    }
}
