# Hệ thống quản lý tiêm chủng vắc xin

React + TypeScript (`frontend/`), Java Spring Boot (`backend/`), PostgreSQL. Đặc tả: [docs/SPEC.md](docs/SPEC.md).

## Cần có

- JDK 21
- Node.js 22.13 trở lên
- Docker Desktop đang chạy (cần cho cả database và test backend)

## Chạy trên máy (PowerShell)

1. Tạo file cấu hình rồi đổi `POSTGRES_PASSWORD` trong `.env`:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Database, cổng 5433:

   ```powershell
   docker compose up -d --wait
   ```

3. Backend, cổng 8080. Migration tự chạy khi khởi động:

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

Mở http://localhost:5173. Trang phải báo "Đã kết nối máy chủ và cơ sở dữ liệu".

## Kiểm tra

```powershell
cd backend; .\mvnw.cmd verify
cd frontend; npm run lint; npm run build; npm test
```

## Lưu ý

- PostgreSQL chỉ nhận mật khẩu trong `.env` ở lần khởi tạo đầu tiên. Đổi `.env` sau đó không làm đổi mật khẩu của database đã có.
- Dừng database bằng `docker compose down`. Thêm `-v` sẽ **xóa toàn bộ dữ liệu**.
