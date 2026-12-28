package vn.tiemchung.vacxin.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tiemchung.common.dto.ApiResponse;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.vacxin.dto.response.VacXinTraCuuResponse;
import vn.tiemchung.vacxin.service.VacXinService;

/** KH-01. Không có @PreAuthorize vì mọi người đã đăng nhập đều tra cứu được (Q14). */
@RestController
@RequestMapping("/api/v1/vac-xin")
@RequiredArgsConstructor
class VacXinController {

    private final VacXinService service;

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<VacXinTraCuuResponse>>> traCuu(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(required = false) UUID maLoai,
            @ParameterObject @PageableDefault(size = 20, sort = "tenVacXin") Pageable trang) {
        return ResponseEntity.ok(ApiResponse.ok(service.traCuu(tuKhoa, maLoai, trang)));
    }
}
