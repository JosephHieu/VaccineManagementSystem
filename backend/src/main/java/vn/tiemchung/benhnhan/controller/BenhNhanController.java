package vn.tiemchung.benhnhan.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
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
import vn.tiemchung.benhnhan.dto.request.GanTaiKhoanRequest;
import vn.tiemchung.benhnhan.dto.request.SuaBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.request.TaoBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.response.BenhNhanChiTietResponse;
import vn.tiemchung.benhnhan.dto.response.BenhNhanResponse;
import vn.tiemchung.benhnhan.service.BenhNhanService;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;

/** YT-01, YT-02 */
@RestController
@RequestMapping("/api/v1/benh-nhan")
@PreAuthorize("hasAnyRole('Y_TE', 'ADMIN')")
@RequiredArgsConstructor
class BenhNhanController {

    private final BenhNhanService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<BenhNhanResponse>>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @ParameterObject @PageableDefault(size = 20, sort = "tenBenhNhan") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tuKhoa, trang)));
    }

    /** Gọi khi tạo hồ sơ bị từ chối với HO_SO_CO_THE_TRUNG, để người dùng so lại. */
    @GetMapping("/trung")
    ResponseEntity<ApiResponse<PageResponse<BenhNhanResponse>>> timTrung(
            @RequestParam String tenBenhNhan,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngaySinh,
            @ParameterObject @PageableDefault(size = 20, sort = "maHienThi") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.timTrung(tenBenhNhan, ngaySinh, trang)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<BenhNhanChiTietResponse>> xem(@PathVariable UUID ma) {
        return ResponseEntity.ok(ApiResponse.ok(service.xem(ma)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<BenhNhanChiTietResponse>> tao(@Valid @RequestBody TaoBenhNhanRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.tao(yeuCau)));
    }

    @PutMapping("/{ma}")
    ResponseEntity<ApiResponse<BenhNhanChiTietResponse>> sua(
            @PathVariable UUID ma, @Valid @RequestBody SuaBenhNhanRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.sua(ma, yeuCau)));
    }

    @PutMapping("/{ma}/tai-khoan")
    ResponseEntity<ApiResponse<BenhNhanChiTietResponse>> ganTaiKhoan(
            @PathVariable UUID ma, @Valid @RequestBody GanTaiKhoanRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.ganTaiKhoan(ma, yeuCau)));
    }

    /** Nhân viên y tế không được xem danh sách tài khoản, nên chỉ tìm đúng một người đã biết tên đăng nhập hoặc email. */
    @GetMapping("/tai-khoan-khach")
    ResponseEntity<ApiResponse<TaiKhoanKhachResponse>> timTaiKhoanKhach(@RequestParam String dinhDanh) {
        return ResponseEntity.ok(ApiResponse.ok(service.timTaiKhoanKhach(dinhDanh)));
    }
}
