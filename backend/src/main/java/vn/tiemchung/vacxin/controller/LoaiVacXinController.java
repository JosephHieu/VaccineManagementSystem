package vn.tiemchung.vacxin.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.vacxin.dto.request.LuuLoaiVacXinRequest;
import vn.tiemchung.vacxin.dto.response.LoaiVacXinResponse;
import vn.tiemchung.vacxin.service.LoaiVacXinService;

/** TC-01. Mọi người đã đăng nhập xem được danh sách, vì bộ lọc ở các trang đều cần. */
@RestController
@RequestMapping("/api/v1/loai-vac-xin")
@RequiredArgsConstructor
class LoaiVacXinController {

    private static final String QUAN_LY = "hasAnyRole('TAI_CHINH', 'ADMIN')";

    private final LoaiVacXinService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<LoaiVacXinResponse>>> danhSach(
            @ParameterObject @PageableDefault(size = 20, sort = "tenLoaiVacXin") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.danhSach(trang)));
    }

    @PostMapping
    @PreAuthorize(QUAN_LY)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<LoaiVacXinResponse>> tao(@Valid @RequestBody LuuLoaiVacXinRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.tao(yeuCau)));
    }

    @PutMapping("/{ma}")
    @PreAuthorize(QUAN_LY)
    ResponseEntity<ApiResponse<LoaiVacXinResponse>> doiTen(
            @PathVariable UUID ma, @Valid @RequestBody LuuLoaiVacXinRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.doiTen(ma, yeuCau)));
    }

    @DeleteMapping("/{ma}")
    @PreAuthorize(QUAN_LY)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", useReturnTypeSchema = true)
    ResponseEntity<Void> xoa(@PathVariable UUID ma) {
        service.xoa(ma);
        return ResponseEntity.noContent().build();
    }
}
