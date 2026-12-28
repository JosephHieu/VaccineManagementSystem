package vn.tiemchung.taikhoan.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.taikhoan.dto.request.DoiTrangThaiRequest;
import vn.tiemchung.taikhoan.dto.request.SuaTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.request.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.response.MatKhauTamResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanChiTietResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanResponse;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

/** TK-03 */
@RestController
@RequestMapping("/api/v1/tai-khoan")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class TaiKhoanController {

    private final TaiKhoanService service;

    @GetMapping
    ApiResponse<PageResponse<TaiKhoanResponse>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @ParameterObject @PageableDefault(size = 20, sort = "ngayTao", direction = Sort.Direction.DESC) Pageable trang) {
        return ApiResponse.ok(service.tim(tuKhoa, trang));
    }

    @GetMapping("/{ma}")
    ApiResponse<TaiKhoanChiTietResponse> xem(@PathVariable UUID ma) {
        return ApiResponse.ok(service.xem(ma));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<MatKhauTamResponse> tao(@Valid @RequestBody TaoTaiKhoanRequest yeuCau) {
        return ApiResponse.ok(service.tao(yeuCau));
    }

    @PutMapping("/{ma}")
    ApiResponse<TaiKhoanChiTietResponse> sua(@PathVariable UUID ma, @Valid @RequestBody SuaTaiKhoanRequest yeuCau) {
        return ApiResponse.ok(service.sua(ma, yeuCau));
    }

    @PutMapping("/{ma}/trang-thai")
    ApiResponse<TaiKhoanChiTietResponse> doiTrangThai(
            @PathVariable UUID ma, @Valid @RequestBody DoiTrangThaiRequest yeuCau) {
        return ApiResponse.ok(yeuCau.trangThai() ? service.moKhoa(ma) : service.khoa(ma));
    }

    @PostMapping("/{ma}/mat-khau-tam")
    ApiResponse<MatKhauTamResponse> capMatKhauTam(@PathVariable UUID ma) {
        return ApiResponse.ok(service.capMatKhauTam(ma));
    }
}
