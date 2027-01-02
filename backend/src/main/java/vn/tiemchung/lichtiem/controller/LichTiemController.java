package vn.tiemchung.lichtiem.controller;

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
import vn.tiemchung.lichtiem.dto.NhomLich;
import vn.tiemchung.lichtiem.dto.request.CanhBaoRequest;
import vn.tiemchung.lichtiem.dto.request.HuyLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.SuaLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.TaoLichTiemRequest;
import vn.tiemchung.lichtiem.dto.response.CanhBaoResponse;
import vn.tiemchung.lichtiem.dto.response.LichTiemResponse;
import vn.tiemchung.lichtiem.dto.response.NguoiDangKyResponse;
import vn.tiemchung.lichtiem.service.LichTiemService;

/** LT-01, LT-02. Nhân viên y tế chỉ xem (Q33). */
@RestController
@RequestMapping("/api/v1/lich-tiem")
@PreAuthorize("hasAnyRole('Y_TE', 'ADMIN')")
@RequiredArgsConstructor
class LichTiemController {

    private static final String QUAN_LY = "hasRole('ADMIN')";

    private final LichTiemService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<LichTiemResponse>>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(defaultValue = "CHUA_KET_THUC") NhomLich nhom,
            @RequestParam(defaultValue = "false") boolean thieuLieu,
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tuKhoa, nhom, thieuLieu, trang)));
    }

    /** Để hiện cạnh form và ở trang chi tiết; không có cảnh báo nào chặn việc lưu. */
    @GetMapping("/canh-bao")
    ResponseEntity<ApiResponse<CanhBaoResponse>> canhBao(@ParameterObject CanhBaoRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.canhBao(yeuCau)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<LichTiemResponse>> xem(@PathVariable UUID ma) {
        return ResponseEntity.ok(ApiResponse.ok(service.xem(ma)));
    }

    @GetMapping("/{ma}/dang-ky")
    ResponseEntity<ApiResponse<PageResponse<NguoiDangKyResponse>>> nguoiDangKy(
            @PathVariable UUID ma, @RequestParam(defaultValue = "false") boolean chuaBao,
            @RequestParam(defaultValue = "false") boolean dangGui,
            @ParameterObject @PageableDefault(size = 20) Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.nguoiDangKy(ma, chuaBao, dangGui, trang)));
    }

    @PostMapping
    @PreAuthorize(QUAN_LY)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<LichTiemResponse>> tao(@Valid @RequestBody TaoLichTiemRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.tao(yeuCau)));
    }

    @PutMapping("/{ma}")
    @PreAuthorize(QUAN_LY)
    ResponseEntity<ApiResponse<LichTiemResponse>> sua(
            @PathVariable UUID ma, @Valid @RequestBody SuaLichTiemRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.sua(ma, yeuCau)));
    }

    /** Chỉ đổi được sang đã hủy; không mở lại được (Q36). */
    @PutMapping("/{ma}/trang-thai")
    @PreAuthorize(QUAN_LY)
    ResponseEntity<ApiResponse<LichTiemResponse>> huy(
            @PathVariable UUID ma, @Valid @RequestBody HuyLichTiemRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.huy(ma, yeuCau)));
    }
}
