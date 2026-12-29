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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.DoiTrangThaiRequest;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.vacxin.dto.request.SuaVacXinRequest;
import vn.tiemchung.vacxin.dto.request.TaoVacXinRequest;
import vn.tiemchung.vacxin.dto.response.VacXinResponse;
import vn.tiemchung.vacxin.service.VacXinService;

/** TC-01 */
@RestController
@RequestMapping("/api/v1/quan-ly/vac-xin")
@PreAuthorize("hasAnyRole('TAI_CHINH', 'ADMIN')")
@RequiredArgsConstructor
class QuanLyVacXinController {

    private final VacXinService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<VacXinResponse>>> tim(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(required = false) UUID maLoai,
            @RequestParam(required = false) Boolean trangThai,
            @ParameterObject @PageableDefault(size = 20, sort = "tenVacXin") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.tim(tuKhoa, maLoai, trangThai, trang)));
    }

    @GetMapping("/{ma}")
    ResponseEntity<ApiResponse<VacXinResponse>> xem(@PathVariable UUID ma) {
        return ResponseEntity.ok(ApiResponse.ok(service.xem(ma)));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    ResponseEntity<ApiResponse<VacXinResponse>> tao(@Valid @RequestBody TaoVacXinRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.tao(yeuCau)));
    }

    @PutMapping("/{ma}")
    ResponseEntity<ApiResponse<VacXinResponse>> sua(
            @PathVariable UUID ma, @Valid @RequestBody SuaVacXinRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(service.sua(ma, yeuCau)));
    }

    @PutMapping("/{ma}/trang-thai")
    ResponseEntity<ApiResponse<VacXinResponse>> doiTrangThai(
            @PathVariable UUID ma, @Valid @RequestBody DoiTrangThaiRequest yeuCau) {
        return ResponseEntity.ok(ApiResponse.ok(
                yeuCau.trangThai() ? service.suDungLai(ma) : service.ngungSuDung(ma)));
    }
}
