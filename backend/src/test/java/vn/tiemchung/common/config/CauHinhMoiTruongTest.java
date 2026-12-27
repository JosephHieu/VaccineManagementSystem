package vn.tiemchung.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class CauHinhMoiTruongTest {

    @Test
    void macDinhAnToanKhiKhongChonProfile() {
        new ApplicationContextRunner().withInitializer(new ConfigDataApplicationContextInitializer()).run(c -> {
            var env = c.getEnvironment();
            assertThat(env.getActiveProfiles()).isEmpty();
            assertThat(env.getProperty("springdoc.api-docs.enabled")).isEqualTo("false");
            assertThat(env.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("false");
            assertThat(env.getProperty("tiem-chung.refresh-token.cookie-secure")).isEqualTo("true");
            assertThat(env.getProperty("logging.file.name")).isNull();
        });
    }

    @Test
    void prodGhiLogJsonKhongHienSql() {
        new ApplicationContextRunner().withInitializer(c -> c.getEnvironment().setActiveProfiles("prod"))
                .withInitializer(new ConfigDataApplicationContextInitializer()).run(c -> {
                    var env = c.getEnvironment();
                    assertThat(env.getProperty("logging.structured.format.console")).isEqualTo("ecs");
                    assertThat(env.getProperty("logging.level.org.hibernate.SQL")).isNull();
                    assertThat(env.getProperty("logging.file.name")).isNull();
                });
    }

    @Test
    void prodDuBienThiKhoiDong() {
        prod().run(c -> assertThat(c).hasNotFailed());
    }

    @ParameterizedTest
    @FieldSource("vn.tiemchung.common.config.BienBatBuocConfig#BAT_BUOC")
    void prodThieuMotBienThiKhongKhoiDong(String bien) {
        prod().withPropertyValues(bien + "=").run(c -> assertThat(c).getFailure()
                .hasMessage("Thiếu biến môi trường: " + bien));
    }

    private static ApplicationContextRunner prod() {
        return new ApplicationContextRunner()
                .withInitializer(c -> c.getEnvironment().setActiveProfiles("prod"))
                .withPropertyValues(BienBatBuocConfig.BAT_BUOC.stream().map(b -> b + "=x").toArray(String[]::new))
                .withUserConfiguration(BienBatBuocConfig.class);
    }
}
