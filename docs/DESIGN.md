# Thiết kế: Phiếu ba liên

Hướng C, chủ dự án chọn ngày 2026-12-28. Mẫu tham khảo: `docs/thiet-ke/huong-c-phieu-ba-lien.html`.
Nếu mẫu và file này khác nhau, theo file này. Quy định viết code nằm ở `frontend/CLAUDE.md`.

## 1. Ý tưởng

Giao diện lấy từ tập phiếu giấy than nhiều liên: mực xanh, giấy phẳng, đường xé nét đứt.

- **Màu giấy là trạng thái.** Hồng, vàng, xanh lá chỉ xuất hiện khi có nghĩa ở mục 2.2, không dùng để trang trí. Ngoại lệ duy nhất: tập phiếu ở trang đăng nhập.
- **Việc cần làm đứng trước.** Trang làm việc của nhân viên mở đầu bằng thứ cần xử lý, rồi mới tới danh sách đầy đủ.
- **Con số quan trọng nhất to nhất.** Mỗi dòng chỉ có một số lớn.
- Phẳng: không đổ bóng, không gradient, không bo góc.

## 2. Màu

### 2.1 Màu nền tảng

| Token      | Mã        | Dùng cho                                         |
| ---------- | --------- | ------------------------------------------------ |
| `than`     | `#1C2F9C` | Màu chính: nút chính, menu, tiêu đề trang, số lớn |
| `than-dam` | `#132172` | Nút chính khi rê chuột hoặc nhấn                 |
| `muc`      | `#141B4D` | Chữ chính                                        |
| `mo`       | `#4B5280` | Chữ phụ, nhãn, chữ gợi ý                         |
| `ke`       | `#C5CAE6` | Đường kẻ, đường xé trên giấy trắng               |
| `nen`      | `#ECEEF8` | Nền trang, nền ô nhập trên giấy trắng            |
| `giay`     | `#FFFFFF` | Nền phiếu, dòng danh sách                        |

### 2.2 Màu trạng thái

| Token      | Mã        | Nghĩa                           | Ví dụ                                    |
| ---------- | --------- | ------------------------------- | ---------------------------------------- |
| `lien-hong`| `#FFC4D2` | Hỏng, bị chặn, phải xử lý       | Lô hết hạn, lỗi đăng nhập, lịch đã hủy, vắc xin ngừng sử dụng |
| `lien-vang`| `#FFE07A` | Sắp tới hạn, cần chú ý          | Lô sắp hết hạn, hóa đơn chờ thanh toán   |
| `lien-la`  | `#C4EBCF` | Đã xong                         | Đã tiêm, đã thanh toán, lưu thành công   |
| `do`       | `#A80F35` | Chữ lỗi, số 0 khi hết hàng      | Lỗi dưới ô nhập                          |

- Trạng thái bình thường (còn hạn, đã đăng ký) để giấy trắng, không tô màu.
- Chữ trên giấy màu luôn là `muc`; riêng thông báo lỗi trên `lien-hong` được dùng `do`.
- Luôn có chữ kèm màu. Tiêu đề khối trạng thái có thêm biểu tượng: dấu X (hồng), tam giác (vàng), dấu tích (xanh lá).

### 2.3 Độ tương phản đã tính

| Cặp màu                      | Tỉ lệ  |
| ---------------------------- | ------ |
| Trắng trên `than`            | 10,8:1 |
| `muc` trên `lien-hong`       | 10,9:1 |
| `muc` trên `lien-vang`, `lien-la` | 12,5:1 |
| `mo` trên `nen`              | 6,4:1  |
| `do` trên `lien-hong`        | 5,1:1  |

Thêm cặp mới phải đạt ít nhất 4,5:1 với chữ, 3:1 với viền ô nhập và biểu tượng.
Bản đầu chỉ có giao diện sáng.

## 3. Chữ

- **Barlow Condensed** 600, 700: tiêu đề, số lớn, menu. Không dùng cho đoạn văn, nhãn ô nhập hay bảng.
- **Barlow** 400, 500, 600: mọi chữ còn lại.
- Đặt file font trong dự án (woff2, đủ bộ chữ tiếng Việt), không tải từ Google Fonts.
- Số trong bảng và danh sách dùng `tabular-nums`, căn phải theo cột.

| Token      | Cỡ / dòng | Font                 | Dùng cho                          |
| ---------- | --------- | -------------------- | --------------------------------- |
| `chu-nho`  | 15 / 20   | Barlow 400           | Chữ phụ, nhãn bộ lọc. Cỡ nhỏ nhất |
| `chu`      | 17 / 26   | Barlow 400           | Mặc định, ô nhập, nút             |
| `chu-dam`  | 19 / 24   | Barlow 600           | Tên vắc xin, tên bệnh nhân        |
| `muc-lon`  | 28 / 28   | Barlow Condensed 600 | Tiêu đề khối                      |
| `trang`    | 44 / 44   | Barlow Condensed 600 | Tiêu đề trang                     |
| `so-lon`   | 44 / 44   | Barlow Condensed 700 | Số chính của dòng                 |
| `bien`     | 46 đến 120 | Barlow Condensed 600 | Chỉ tên trung tâm ở trang đăng nhập |

Menu: 17px ở điện thoại và tablet, 23px (`menu`) ở desktop.
Viết hoa đầu câu. Không viết hoa toàn bộ, không giãn chữ, không tô màu riêng một từ trong tiêu đề.

## 4. Khoảng cách, viền

- Thang khoảng cách: 4, 8, 12, 16, 20, 28, 40px. Lề trang: 16px điện thoại, 24px tablet, 32px desktop.
- Bo góc 0, không đổ bóng. Phân lớp bằng màu nền.
- Viền nút và gạch chân ô nhập: 2px `than`.
- **Đường xé** (2px nét đứt) chỉ ngăn các phần của cùng một phiếu. Ngăn các dòng khác nhau dùng khoảng hở 2px màu `nen`.
- Viền focus: 3px, cách 2px; màu `muc` trên giấy, `lien-vang` trên nền `than`.

## 5. Bố cục

| Màn hình   | Menu nhân viên                      | Nội dung                                         |
| ---------- | ----------------------------------- | ------------------------------------------------ |
| < 768px    | Thanh dưới, tối đa 4 mục và "Thêm"  | Một cột                                          |
| 768-1023px | Thanh bên 80px, biểu tượng trên chữ | Một cột; các phiếu cần xử lý xếp hai cột         |
| ≥ 1024px   | Thanh bên 208px                     | Từ 1200px: phiếu cần xử lý 350px bên trái, danh sách bên phải |

- Nội dung rộng tối đa 1400px, căn trái.
- Mục menu đang mở: nền `giay`, chữ `than`.
- Đầu trang: tiêu đề và một câu tóm tắt bên trái, nút bên phải. Mỗi trang chỉ có một nút chính.
- Ở điện thoại, mỗi phiếu cần xử lý chỉ hiện 2 dòng đầu và nút "Xem tất cả", để không đẩy danh sách xuống quá sâu. Mẫu HTML chưa có phần này.

### 5.1 Khu nhân viên

Ưu tiên thấy nhiều dòng và so được số. Danh sách cần đối chiếu nhiều cột (hóa đơn, thống kê, người đăng ký) dùng bảng trên `giay`: hàng cao 44px, số căn phải, đầu bảng `muc` trên `nen`. Từ 5 cột trở lên chỉ dùng bảng từ 1200px; hẹp hơn thì chuyển thành danh sách. Bảng ít cột chuyển thành danh sách ở điện thoại.

### 5.2 Khu khách hàng

Dùng chung token, nhưng thoáng hơn và viết cho điện thoại trước.

- Một cột, rộng tối đa 720px. Mỗi màn hình một việc chính, nút chính rộng hết cột và cao 58px.
- Lịch hẹn và mũi tiêm trình bày như một tờ phiếu: ngày là số lớn, dưới đường xé là địa điểm và nút thao tác.
- Người giám hộ thấy rõ đang xem hồ sơ của ai, và đổi người ngay ở đầu trang (D7).
- Dùng từ dễ hiểu: "Mũi đã tiêm", không phải "Chi tiết đăng ký tiêm".

## 6. Thành phần

| Thành phần       | Quy định                                                                                     |
| ---------------- | -------------------------------------------------------------------------------------------- |
| Nút chính        | Nền `than`, chữ trắng, cao 46px; ở form đăng nhập và khu khách hàng cao 58px                 |
| Nút phụ          | Nền `giay`, viền và chữ `than`. Trên giấy màu: nền trong suốt, viền và chữ `muc`             |
| Nút trong dòng   | Chữ `than` gạch chân, vùng chạm ít nhất 44x44px                                              |
| Nút khó hoàn tác | Hình thức như nút phụ, tên nêu rõ việc ("Hủy lịch tiêm"), luôn có hộp xác nhận               |
| Ô nhập           | Nhãn ở trên, cao 52px (bộ lọc 46px), gạch chân `than`; nền `nen` trên giấy, `giay` trên nền trang |
| Ô ngày           | Ô chữ, gõ `ngày/tháng/năm`; không dùng ô ngày của trình duyệt vì nó hiện theo ngôn ngữ trình duyệt |
| Ô nhập lỗi       | Gạch chân `do`, nền `#FFEAF0` (token `nen-loi`), câu lỗi màu `do` ngay bên dưới              |
| Phiếu cần xử lý  | Khối giấy màu: tiêu đề có biểu tượng, các dòng cách nhau bằng đường xé                       |
| Dòng mở rộng     | Số lớn bên trái, tên ở giữa, mũi tên bên phải; mở ra thấy chi tiết dưới đường xé             |
| Nhãn trạng thái  | Chữ `muc` trên nền giấy màu, góc vuông                                                       |
| Hộp thoại        | Giấy trắng, góc vuông; nền sau `muc` mờ 45%. Ở điện thoại trượt từ dưới lên                 |
| Thông báo ngắn   | Nền `muc`, chữ trắng, nằm trên thanh menu dưới. Không dùng cho lỗi cần người dùng sửa        |

Biểu tượng nét 2px, đi kèm chữ. Không dùng emoji.

Bốn trạng thái của trang có dữ liệu: đang tải (khối `nen` theo hình danh sách), lỗi (nêu việc cần làm, `requestId`, nút "Thử lại"), trống (nêu bước tiếp theo), có dữ liệu. Lọc không ra kết quả thì có nút "Xóa bộ lọc".

## 7. Trang tồn kho (KHO-01)

- **Hết hạn:** hạn dùng trước hôm nay. Lô vẫn dùng được trong ngày ghi trên hạn dùng.
- **Sắp hết hạn:** còn từ 0 đến 90 ngày.
- **Tổng tồn chỉ cộng lô còn hạn**, gồm cả lô sắp hết hạn; ghi là "liều còn hạn". Lô hết hạn hiện riêng ở phiếu hồng cho đến khi lập phiếu hủy.
- Tổng bằng 0 thì hiện số 0 màu `do` kèm chữ "hết hàng".
- Lô xếp theo hạn dùng, hết hạn sớm nhất đứng trước. Lô 0 liều là "hết hàng", kể cả khi đã quá hạn, và xếp cuối.
- Phiếu hết hạn và sắp hết hạn luôn hiện đủ, không theo bộ lọc, để lọc không làm mất cảnh báo.
- Lọc theo nơi sản xuất giữ lại vắc xin có ít nhất một lô từ nước đó; tổng tồn và danh sách lô vẫn đủ.
- Vắc xin ngừng sử dụng vẫn hiện khi còn liều, kèm nhãn.
- Lô còn liều có liên kết "Xuất lô" ở danh sách và ở phiếu hồng, dẫn đến form xuất (KHO-03). Xuất phải qua hộp xác nhận nêu số liều, lý do và số còn lại.
- "Hôm nay" và trạng thái lô do backend tính theo giờ Việt Nam, frontend không tự tính.

## 8. Trang bệnh nhân (YT-01, YT-02, KH-03)

- Ở hồ sơ, mã BN là số lớn, vì hay phải đọc qua điện thoại.
- Chưa có mũi tiêm thì ghi "Hệ thống chưa ghi nhận mũi tiêm nào", không ghi "chưa tiêm": bệnh nhân có thể đã tiêm ở nơi khác.
- Gắn, đổi, gỡ tài khoản phải nêu tên người sẽ xem được hoặc không còn xem được hồ sơ.
- Form bệnh nhân tắt tự điền của trình duyệt.
- Có hồ sơ khác cùng họ tên và ngày sinh thì trang hồ sơ của nhân viên y tế hiện phiếu vàng kèm liên kết để đối chiếu (Q30), cho biết hồ sơ kia đã gắn tài khoản chưa, và nhắc xem giấy tờ trước khi gắn. Không kiểm tra được thì phải báo lỗi, không im lặng.
- Khách có từ hai hồ sơ thì đổi người bằng ô chọn ở đầu trang hồ sơ. Form sửa của khách hiện họ tên, ngày sinh, giới tính dạng chữ và chỉ cách nhờ trung tâm sửa (Q29).

## 9. Trang lịch tiêm (LT-01, LT-02)

- Ở mỗi dòng, ngày và tháng là số lớn. Số đăng ký ghi dạng "12/50 đã đăng ký".
- Phiếu vàng "Chưa đủ liều" đứng đầu trang và không theo bộ lọc; chỉ gồm đợt chưa bắt đầu.
- Cảnh báo thiếu liều và trùng giờ hiện ngay trên form và ở trang chi tiết, không chặn lưu (Q37, Q38).
- Ô giờ là ô chữ, gõ `giờ:phút` theo 24 giờ, cùng lý do với ô ngày.
- Đợt đã có người đăng ký: vắc xin, ngày, độ tuổi hiện dạng chữ kèm lý do không sửa được (Q35).
- Hủy đợt phải nêu số người đã đăng ký bị hủy theo, và cho biết họ sẽ nhận email kèm lý do hủy (Q47).
- Có người chưa báo được qua email thì trang chi tiết hiện phiếu vàng kèm tên và điện thoại, đứng trước danh sách người đăng ký (Q43). Không kiểm tra được thì phải báo lỗi, không im lặng. Email còn đang gửi thì nêu số người, và trang tự cập nhật đến khi có kết quả.

## 10. Trang đăng ký tiêm (KH-02)

- Ở mỗi đợt và mỗi lịch hẹn, ngày là số lớn, ngay dưới là giờ và địa điểm.
- Đợt hết chỗ vẫn hiện, có nhãn hồng và không có nút đăng ký.
- Người không đăng ký được vẫn hiện trong danh sách chọn, kèm lý do bằng chữ. Chỉ có một người đăng ký được thì chọn sẵn.
- Hộp xác nhận nêu người tiêm, vắc xin, ngày, giờ, địa điểm, giá. Có lịch khác cùng vắc xin thì thêm khối vàng ở trên cùng (Q42).
- Lịch bị trung tâm hủy vẫn nằm ở phần "Sắp tới" đến hết ngày tiêm, kèm lý do, để khách thấy dù không nhận được email.
- Khách không thấy ghi chú, nhân viên và số liều của đợt tiêm.

## 11. Chuyển động

- Chỉ khi người dùng thao tác: mở dòng, mở hộp thoại, hiện thông báo; 150ms. Không có hiệu ứng khi tải trang.
- Tắt hết khi máy bật `prefers-reduced-motion`.

## 12. Câu chữ

- Nút nói đúng việc sẽ xảy ra, và thông báo dùng lại từ đó: "Nhập lô" rồi "Đã nhập lô VGB-2604".
- Lỗi nêu chuyện gì xảy ra và cách sửa, không xin lỗi, không đổ lỗi cho người dùng.
- Dùng "vắc xin", "liều", "lô", "mũi tiêm" thống nhất trong cả ứng dụng.
