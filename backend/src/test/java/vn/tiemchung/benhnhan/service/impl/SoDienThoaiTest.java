package vn.tiemchung.benhnhan.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SoDienThoaiTest {

    @ParameterizedTest
    @ValueSource(strings = {"0912345678", "0912 345.678", "+84 912-345-678", "+84 0912 345 678", "84912345678",
            "840912345678", "0084 912 345 678", "0912\u00a0345\u00a0678"})
    void moiCachVietCungMotSoDeuRaMotDang(String cachViet) {
        assertThat(SoDienThoai.chuanHoa(cachViet)).isEqualTo("0912345678");
    }

    @ParameterizedTest
    @CsvSource({"+84 24 1234 5678,02412345678", "842412345678,02412345678", "+1 202 555 0100,+12025550100",
            "0841234567,0841234567", "84123456,84123456"})
    void soCoDinhSoNuocNgoaiVaSoBatDauBang084GiuDung(String cachViet, String dang) {
        assertThat(SoDienThoai.chuanHoa(cachViet)).isEqualTo(dang);
    }

    @Test
    void mauTimChiDungVoiChuSo() {
        assertThat(SoDienThoai.mauTim("+84 912")).isEqualTo("%0912%");
        assertThat(SoDienThoai.mauTim("84912")).isEqualTo("%84912%");
        assertThat(SoDienThoai.mauTim("BN000123")).isEmpty();
        assertThat(SoDienThoai.mauTim("%")).isEmpty();
        assertThat(SoDienThoai.mauTim("")).isEmpty();
    }
}
