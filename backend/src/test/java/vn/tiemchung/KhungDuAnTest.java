package vn.tiemchung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestConfig.class)
class KhungDuAnTest {

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MockMvc mvc;

    @Test
    void migrationTaoDuSauVaiTro() {
        assertThat(jdbc.sql("SELECT ten_quyen FROM phan_quyen").query(String.class).list())
                .containsExactlyInAnyOrder("ADMIN", "KHO", "TAI_CHINH", "HO_TRO", "Y_TE", "KHACH_HANG");
    }

    @Test
    void tenQuyenTrungBiTuChoi() {
        assertThatThrownBy(() -> jdbc.sql("INSERT INTO phan_quyen (ten_quyen) VALUES ('ADMIN')").update())
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void healthTraUpVaKhongLoChiTiet() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsStringIgnoringCase("postgres"))));
    }

    @Test
    void openApiMoTaApiPhienBan1() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/tai-khoan'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/phien'].post").exists());
    }

    @Test
    void openApiGhiDungMaTraVe() throws Exception {
        String thanCong = "$.paths['%s'].%s.responses['%s']";
        String kieu = ".content['*/*'].schema['$ref']";
        mvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/tai-khoan", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/khach-hang/tai-khoan", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/auth/phien", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/quan-ly/vac-xin", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/loai-vac-xin", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/nha-cung-cap", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/lo-vac-xin", "post", 201)).exists())
                .andExpect(jsonPath((thanCong + kieu).formatted("/api/v1/lo-vac-xin/{ma}/dieu-chinh", "post", 201)).exists())
                .andExpect(jsonPath(thanCong.formatted("/api/v1/loai-vac-xin/{ma}", "delete", 204)).exists())
                .andExpect(jsonPath((thanCong + kieu)
                        .formatted("/api/v1/auth/yeu-cau-dat-lai-mat-khau", "post", 202)).exists())
                .andExpect(jsonPath(thanCong.formatted("/api/v1/auth/phien", "delete", 204)).exists())
                .andExpect(jsonPath(thanCong.formatted("/api/v1/auth/mat-khau-moi", "post", 204)).exists())
                .andExpect(jsonPath(thanCong.formatted("/api/v1/tai-khoan", "post", 200)).doesNotExist())
                .andExpect(jsonPath(thanCong.formatted("/api/v1/auth/mat-khau-moi", "post", 200)).doesNotExist());
    }
}
