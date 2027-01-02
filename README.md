# Hệ thống quản lý tiêm chủng vắc xin

React + TypeScript (`frontend/`), Java Spring Boot (`backend/`), PostgreSQL. Đặc tả: [docs/SPEC.md](docs/SPEC.md).

## Cần có

- JDK 21
- Node.js 22.13 trở lên
- Docker Desktop đang chạy (cần cho cả database và test backend)

## Chạy trên máy (PowerShell)

1. Tạo file cấu hình rồi điền `POSTGRES_PASSWORD`, `JWT_SECRET` và `ADMIN_MAT_KHAU` trong `.env`:

   ```powershell
   Copy-Item .env.example .env
   ```

   Sinh giá trị ngẫu nhiên cho `JWT_SECRET`:

   ```powershell
   node -e "console.log(require('crypto').randomBytes(48).toString('base64url'))"
   ```

2. Database (cổng 5433) và hộp thư thử Mailpit (cổng 8025):

   ```powershell
   docker compose up -d --wait
   ```

3. Backend, cổng 8080, profile `dev`. Migration tự chạy khi khởi động, kèm vài vắc xin, nhà cung cấp, lô mẫu (mã `MAU-..`), bệnh nhân và đợt tiêm mẫu, tất cả là số liệu bịa, từ `db/dev-data`:

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

4. Frontend, trong một cửa sổ khác:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

Mở http://localhost:5173. Trang đăng nhập phải báo "Đã kết nối máy chủ và cơ sở dữ liệu".

Đăng nhập bằng `ADMIN_TEN_DANG_NHAP` và `ADMIN_MAT_KHAU`, rồi đổi mật khẩu. Backend chỉ tạo tài khoản này khi chưa có Admin nào.

Email gửi từ máy phát triển (ví dụ quên mật khẩu) nằm ở http://localhost:8025, không gửi ra ngoài.

Tài liệu API: http://localhost:8080/swagger-ui.html, chỉ có ở profile `dev`.

## Kiểm tra

```powershell
cd backend; .\mvnw.cmd verify
cd frontend; npm run lint; npm run build; npm test; npm run test:giao-dien
```

`test:giao-dien` mở giao diện bằng Microsoft Edge với API giả, không cần backend; ảnh chụp nằm ở `frontend/test-results/anh/`.

GitHub Actions chạy `verify` của backend và lint, test, build của frontend mỗi khi có pull request hoặc push lên `main` (`.github/workflows/ci.yml`). Khi test lỗi, tải báo cáo ở mục Artifacts của lần chạy, giữ 7 ngày. `test:giao-dien` không chạy ở đó, nên hãy tự chạy trước khi gửi thay đổi giao diện.

## Profile của backend

| Profile | Dùng khi                                 | Cấu hình                                                    |
| ------- | ---------------------------------------- | ----------------------------------------------------------- |
| `dev`   | `spring-boot:run` tự chọn                | Đọc `.env`, bật Swagger, email vào Mailpit, cookie qua HTTP, log kèm SQL ghi thêm vào `backend/logs/app.log` |
| `test`  | Test tự chọn                             | Không đọc `.env`, database từ Testcontainers                |
| `prod`  | Đặt `SPRING_PROFILES_ACTIVE=prod` khi triển khai | Không đọc `.env`, tắt Swagger, cookie chỉ qua HTTPS, log JSON ra console |

Ở `prod`, thiếu một trong các biến sau thì ứng dụng không khởi động: `DB_URL` (dạng `jdbc:postgresql://máy:5432/tên`), `POSTGRES_USER`, `POSTGRES_PASSWORD`, `JWT_SECRET`, `SMTP_HOST`, `EMAIL_GUI`, `DIA_CHI_WEB`. SMTP mặc định dùng cổng 587, có đăng nhập (`SMTP_USERNAME`, `SMTP_PASSWORD`) và STARTTLS. Lần đầu cần thêm ba biến `ADMIN_*`.

Khi triển khai, reverse proxy phục vụ frontend và chuyển `/api` tới backend trên cùng một địa chỉ.

## Lưu ý

- PostgreSQL chỉ nhận mật khẩu trong `.env` ở lần khởi tạo đầu tiên. Đổi `.env` sau đó không làm đổi mật khẩu của database đã có.
- Dừng database bằng `docker compose down`. Thêm `-v` sẽ **xóa toàn bộ dữ liệu**.
