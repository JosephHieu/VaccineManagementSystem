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
import vn.tiemchung.kho.dto.request.SuaNhaCungCapRequest;
import vn.tiemchung.kho.dto.request.TaoNhaCungCapRequest;
import vn.tiemchung.kho.dto.response.NhaCungCapResponse;
import vn.tiemchung.kho.service.NhaCungCapService;

/** KHO-02, phần nhà cung cấp. */
@RestController
@RequestMapping("/api/v1/nha-cung-cap")
@PreAuthorize("hasAnyRole('KHO', 'ADMIN')")
@RequiredArgsConstructor
class NhaCungCapController {

    private final NhaCungCapService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<NhaCungCapResponse>>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @ParameterObject @PageableDefault(size = 20, sort = "tenNhaCungCap") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tuKhoa, trang)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<NhaCungCapResponse>> xem(@PathVariable UUID ma) {
        return ResponseEntity.ok(ApiResponse.ok(service.xem(ma)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<NhaCungCapResponse>> tao(@Valid @RequestBody TaoNhaCungCapRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.tao(yeuCau)));
    }

    @PutMapping("/{ma}")
    ResponseEntity<ApiResponse<NhaCungCapResponse>> sua(
            @PathVariable UUID ma, @Valid @RequestBody SuaNhaCungCapRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.sua(ma, yeuCau)));
    }
}
