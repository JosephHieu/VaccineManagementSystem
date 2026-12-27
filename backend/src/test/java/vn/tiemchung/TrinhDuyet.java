package vn.tiemchung;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Gọi API như giao diện: giữ cookie, và gửi kèm access token nhận được gần nhất. */
public class TrinhDuyet {

    public record PhanHoi(int ma, String noiDung, HttpHeaders header) {

        public String requestId() {
            return header.firstValue("X-Request-Id").orElseThrow();
        }

        public JsonNode json() {
            return JSON.readTree(noiDung);
        }

        public JsonNode data() {
            return json().get("data");
        }

        public String code() {
            return json().get("code").asString();
        }

        /** Các ô nhập bị báo lỗi. */
        public List<String> oLoi() {
            return json().path("errors").valueStream().map(e -> e.get("field").asString()).toList();
        }

        /** Bỏ hai trường khác nhau ở mỗi request, để so sánh phần người gọi phân biệt được. */
        public String phanCoDinh() {
            return ma + " " + ((ObjectNode) json()).without(List.of("requestId", "timestamp"));
        }
    }

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final CookieManager cookie = new CookieManager();
    private final HttpClient http = HttpClient.newBuilder().cookieHandler(cookie).build();
    private final String goc;
    private String accessToken;

    public TrinhDuyet(int cong) {
        goc = "http://localhost:" + cong;
    }

    /** Như khi tải lại trang: chỉ còn cookie. */
    public void quenAccessToken() {
        accessToken = null;
    }

    public PhanHoi get(String duongDan) {
        return gui("GET", duongDan, null);
    }

    public PhanHoi post(String duongDan, Object noiDung) {
        return gui("POST", duongDan, noiDung);
    }

    public PhanHoi put(String duongDan, Object noiDung) {
        return gui("PUT", duongDan, noiDung);
    }

    public PhanHoi delete(String duongDan) {
        return gui("DELETE", duongDan, null);
    }

    public PhanHoi dangNhap(String ten, String matKhau) {
        return post("/api/v1/auth/phien", Map.of("tenDangNhap", ten, "matKhau", matKhau));
    }

    public HttpCookie refreshCookie() {
        return cookie.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("refresh_token"))
                .findFirst().orElse(null);
    }

    private PhanHoi gui(String phuongThuc, String duongDan, Object noiDung) {
        var yeuCau = HttpRequest.newBuilder(URI.create(goc + duongDan)).header("Content-Type", "application/json")
                .method(phuongThuc, noiDung == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(noiDung)));
        if (accessToken != null) {
            yeuCau.header("Authorization", "Bearer " + accessToken);
        }
        try {
            var r = http.send(yeuCau.build(), HttpResponse.BodyHandlers.ofString());
            var phanHoi = new PhanHoi(r.statusCode(), r.body(), r.headers());
            if (r.body().contains("\"accessToken\"")) {
                accessToken = phanHoi.data().get("accessToken").asString();
            }
            return phanHoi;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
