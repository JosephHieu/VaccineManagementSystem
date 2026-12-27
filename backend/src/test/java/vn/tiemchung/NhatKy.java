package vn.tiemchung;

import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.test.system.CapturedOutput;

/** Đọc log của một request từ console. */
public final class NhatKy {

    private NhatKy() {
    }

    /** Chờ dòng tổng kết, vì nó được ghi sau khi trình duyệt đã nhận xong response. */
    public static List<String> cua(CapturedOutput output, TrinhDuyet.PhanHoi phanHoi) {
        return cho(output, phanHoi, "thoiGianMs=");
    }

    /** Mọi dòng của request, lấy khi đã có dòng chứa {@code dauHieu}. */
    public static List<String> cho(CapturedOutput output, TrinhDuyet.PhanHoi phanHoi, String dauHieu) {
        return await().atMost(Duration.ofSeconds(5)).until(
                () -> output.getAll().lines().filter(d -> d.contains("[" + phanHoi.requestId() + "]")).toList(),
                ds -> ds.stream().anyMatch(d -> d.contains(dauHieu)));
    }
}
