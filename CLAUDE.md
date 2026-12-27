# Quản lý tiêm chủng vắc xin

React + TypeScript (`frontend/`), Java Spring Boot (`backend/`), PostgreSQL.

Đọc `docs/SPEC.md` trước khi làm tính năng. Dùng mã trong đó (KHO-03, QT-01...) khi lập kế hoạch và đặt tên test.
Tài liệu gốc ở `docs/goc/` chỉ để tham khảo; nếu mâu thuẫn, theo `docs/SPEC.md`.

## Quy ước

- Giữ thuật ngữ tiếng Việt không dấu của schema: bảng `lo_vac_xin`, class `LoVacXin`. Giao diện dùng tiếng Việt có dấu.
- Backend chia package theo tính năng, không theo tầng.
- Chỉ đổi database bằng Flyway migration mới; không sửa migration đã commit.
- API trả DTO, không trả entity.
- Kiểm tra quyền và quyền sở hữu dữ liệu ở backend, không chỉ ẩn nút ở frontend.
- Thao tác tồn kho và đăng ký phải an toàn khi có nhiều request đồng thời.
- TypeScript strict, không dùng `any`.

## Cách làm việc

- Làm từng giai đoạn trong mục 9 của SPEC; đánh dấu khi xong.
- Mỗi quy tắc QT-xx phải có test cho trường hợp bị từ chối.
- Chạy test trước khi báo hoàn thành.
- Không tự đặt ra số liệu y tế (độ tuổi, liều, khoảng cách mũi). Hỏi, hoặc ghi rõ là dữ liệu mẫu.
- Không commit mật khẩu, `.env` hay dữ liệu bệnh nhân thật.
