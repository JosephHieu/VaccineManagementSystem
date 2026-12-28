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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.taikhoan.dto.request.TaoKhachHangRequest;
import vn.tiemchung.taikhoan.dto.response.MatKhauTamResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanResponse;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

/** TK-04. Chỉ chạm được tài khoản thuần khách hàng. */
@RestController
@RequestMapping("/api/v1/khach-hang/tai-khoan")
@PreAuthorize("hasAnyRole('HO_TRO', 'ADMIN')")
@RequiredArgsConstructor
class TaiKhoanKhachHangController {

    private final TaiKhoanService service;

    @GetMapping
    ApiResponse<PageResponse<TaiKhoanResponse>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @ParameterObject @PageableDefault(size = 20, sort = "ngayTao", direction = Sort.Direction.DESC) Pageable trang) {
        return ApiResponse.ok(service.timKhachHang(tuKhoa, trang));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<MatKhauTamResponse> tao(@Valid @RequestBody TaoKhachHangRequest yeuCau) {
        return ApiResponse.ok(service.taoKhachHang(yeuCau));
    }

    @PostMapping("/{ma}/mat-khau-tam")
    ApiResponse<MatKhauTamResponse> capMatKhauTam(@PathVariable UUID ma) {
        return ApiResponse.ok(service.capMatKhauTamChoKhach(ma));
    }
}
