package vn.tiemchung.kho.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.kho.dto.response.TonKhoResponse;
import vn.tiemchung.kho.service.TonKhoService;

/** KHO-01 */
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('KHO', 'ADMIN')")
@RequiredArgsConstructor
class TonKhoController {

    private final TonKhoService service;

    @GetMapping("/ton-kho")
    ResponseEntity<ApiResponse<PageResponse<TonKhoResponse>>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(required = false) UUID maLoai,
            @RequestParam(defaultValue = "") String nuocSanXuat,
            @RequestParam(required = false) Integer tuoiThang,
            @ParameterObject @PageableDefault(size = 20, sort = "tenVacXin") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tuKhoa, maLoai, nuocSanXuat, tuoiThang, trang)));
    }

    @GetMapping("/nuoc-san-xuat")
    ResponseEntity<ApiResponse<PageResponse<String>>> nuocSanXuat(
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.nuocSanXuat(trang)));
    }
}
