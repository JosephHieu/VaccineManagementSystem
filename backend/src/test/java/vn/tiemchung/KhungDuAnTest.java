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
}
