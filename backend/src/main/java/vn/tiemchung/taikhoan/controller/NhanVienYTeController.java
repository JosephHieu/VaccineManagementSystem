package vn.tiemchung.taikhoan.controller;

import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.taikhoan.dto.response.NhanVienResponse;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

/** Cho ô chọn người tham gia đợt tiêm (LT-01). */
@RestController
@RequestMapping("/api/v1/nhan-vien-y-te")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class NhanVienYTeController {

    private final TaiKhoanService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<NhanVienResponse>>> danhSach(
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.nhanVienYTe(trang)));
    }
}
