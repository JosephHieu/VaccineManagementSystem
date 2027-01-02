# Đặc tả: Hệ thống quản lý tiêm chủng vắc xin

Bản web của SRS v3.0 (2015), dùng cho **một** trung tâm y tế dự phòng cấp huyện, xã.
Nguồn: `docs/goc/2_SRS_v3.0.docx` và `docs/goc/db-schema.svg`.

Ký hiệu: **[SRS]** có trong SRS, **[DB]** suy ra từ schema, **[ĐX]** là đề xuất thêm, cần chủ dự án duyệt.

## 1. Công nghệ

- Frontend: React + TypeScript
- Backend: Java, Spring Boot, REST API
- Database: PostgreSQL
- Yêu cầu Windows và .NET Framework trong SRS không còn áp dụng.

## 2. Vai trò

| Mã           | Vai trò           | Quyền chính                                                       |
| ------------ | ----------------- | ----------------------------------------------------------------- |
| `ADMIN`      | Quản trị viên     | Mọi chức năng, tài khoản, phân quyền, lịch tiêm, phản hồi cấp cao |
| `KHO`        | Quản lý kho       | Xem, nhập, xuất vắc xin                                           |
| `TAI_CHINH`  | Tài chính         | Giá, giao dịch khách hàng và nhà cung cấp, thống kê               |
| `HO_TRO`     | Hỗ trợ khách hàng | Tạo tài khoản khách, nhắc lịch, tư vấn, trả lời câu hỏi           |
| `Y_TE`       | Nhân viên y tế    | Hồ sơ bệnh án, kê đơn, ghi nhận mũi tiêm                          |
| `KHACH_HANG` | Người dùng        | Tra cứu, đăng ký tiêm, hồ sơ cá nhân, phản hồi                    |

Một tài khoản có thể có nhiều quyền [DB].

## 3. Chức năng

### 3.1 Tài khoản

- **TK-01** Đăng nhập, chuyển đến trang theo vai trò. Sai thông tin thì báo chung, không nói rõ sai tên hay mật khẩu. [SRS]
- **TK-02** Quên mật khẩu: gửi liên kết có thời hạn, chỉ dùng một lần. [SRS, DB]
- **TK-03** Admin tạo, sửa, khóa tài khoản và phân quyền. "Xóa" là khóa (`TrangThai`), để không mất lịch sử. [SRS, ĐX]
- **TK-04** Nhân viên hỗ trợ tạo tài khoản cho khách đến lần đầu. Khách không tự đăng ký. Nhân viên hỗ trợ không được tạo tài khoản nhân viên. [SRS, ĐX]

### 3.2 Lịch tiêm chủng (Admin)

- **LT-01** Tạo, sửa, hủy đợt tiêm: ngày, giờ bắt đầu và kết thúc, một vắc xin, số lượng tối đa, độ tuổi, địa điểm, nhân viên y tế tham gia, ghi chú. Chọn vắc xin, không chọn lô; lô thực tế chọn lúc tiêm (YT-04). Nhân viên y tế xem được. [SRS, ĐX]
- **LT-02** Xem danh sách người đăng ký của từng đợt; nhân viên y tế cũng xem được. [SRS, ĐX]

### 3.3 Kho

- **KHO-01** Xem tồn kho; tìm theo tên, loại, nơi sản xuất, độ tuổi. [SRS]
- **KHO-02** Nhập lô vắc xin, bắt buộc điền đủ thông tin. [SRS]
- **KHO-03** Xuất vắc xin, từ chối khi vượt tồn. [SRS]
  - Ô "số lô" trên màn hình SRS thực chất là **số liều** (ví dụ 500, 200). Dùng nhãn "Số lượng (liều)".

### 3.4 Y tế

- **YT-01** Tìm bệnh nhân theo mã, họ tên (gõ không dấu được) hoặc số điện thoại; xem thông tin, mũi đã tiêm, phản ứng, mũi cần tiêm. Phần mũi tiêm có dữ liệu từ giai đoạn 5. [SRS, ĐX]
- **YT-02** Tạo và cập nhật hồ sơ: tên, giới tính, ngày sinh, người giám hộ, địa chỉ, điện thoại; gắn tài khoản được xem hồ sơ. SRS thiếu màn hình tạo. [SRS, ĐX]
- **YT-03** Kê đơn: chọn vắc xin và ngày cần tiêm tiếp theo. [SRS]
- **YT-04** Ghi nhận mũi tiêm: lô thực tế, thời điểm, người tiêm, phản ứng. SRS có hiển thị dữ liệu này nhưng thiếu màn hình nhập. [DB, ĐX]

### 3.5 Khách hàng

- **KH-01** Xem và tìm vắc xin theo mã, tên, bệnh phòng ngừa. Tìm được khi gõ không dấu; không hiện vắc xin đã ngừng sử dụng. [SRS, ĐX]
- **KH-02** Xem đợt tiêm sắp tới (mở được từ trang vắc xin), chọn người tiêm trong các hồ sơ của mình, xác nhận và đăng ký; xem lịch hẹn và tự hủy trước ngày tiêm. Gửi email khi đăng ký, khi hủy, khi trung tâm hủy đợt hoặc đổi giờ, địa điểm. [SRS, ĐX]
- **KH-03** Xem hồ sơ của mình và người mình giám hộ, thêm hồ sơ mới, sửa thông tin liên hệ; xem lịch sử tiêm. Phần lịch sử tiêm có dữ liệu từ giai đoạn 5. [SRS, ĐX]
- **KH-04** Gửi phản hồi sau tiêm: vắc xin, thời gian, địa điểm, nhân viên phụ trách, triệu chứng. [SRS]
- **KH-05** Gửi phản hồi cấp cao: loại và nội dung. **Chỉ Admin được đọc.** [SRS]
- **KH-06** Xem tình hình dịch bệnh tại địa phương. [SRS]
- **KH-07** Gửi câu hỏi cho trung tâm. SRS có màn hình trả lời nhưng thiếu màn hình hỏi. [ĐX]

### 3.6 Hỗ trợ khách hàng

- **HT-01** Gửi email nhắc lịch, kèm lịch sử tiêm, mũi dự kiến và giá. [SRS]
- **HT-02** Xem và quản lý câu hỏi thường gặp. [SRS]
- **HT-03** Trả lời câu hỏi của khách, gửi qua email. [SRS]
- **HT-04** Xem phản hồi sau tiêm; nhân viên y tế cũng xem được. [SRS]

### 3.7 Tài chính

- **TC-01** Quản lý giá và danh mục vắc xin. [SRS]
- **TC-02** Quản lý hóa đơn khách hàng, thu tiền, in biên lai. [SRS]
- **TC-03** Quản lý hóa đơn nhà cung cấp. [SRS]
- **TC-04** Thống kê thu chi theo kỳ. Admin xem cùng báo cáo này, không có bước "gửi báo cáo". [SRS, ĐX]

### 3.8 Dịch bệnh

- **DB-01** Nhân viên y tế và Admin nhập, sửa số liệu dịch bệnh. SRS không nêu ai nhập. [ĐX]

## 4. Quy tắc nghiệp vụ

| Mã    | Quy tắc                                                                                               | Nguồn |
| ----- | ----------------------------------------------------------------------------------------------------- | ----- |
| QT-01 | Số đăng ký còn hiệu lực không vượt `SoLuongNguoiTiem` của đợt, kể cả khi nhiều người đăng ký cùng lúc | ĐX    |
| QT-02 | Một bệnh nhân không đăng ký hai lần trong cùng đợt                                                    | ĐX    |
| QT-03 | Tồn kho không bao giờ âm                                                                              | SRS   |
| QT-04 | Không tiêm từ lô hết hạn hoặc hết tồn                                                                 | ĐX    |
| QT-05 | Không đăng ký khi tuổi tại ngày tiêm nằm ngoài khoảng cho phép                                        | ĐX    |
| QT-06 | Ghi nhận mũi tiêm và trừ tồn nằm trong cùng một transaction                                           | ĐX    |
| QT-07 | Hóa đơn đã thanh toán không được sửa hay xóa, chỉ được hủy                                            | ĐX    |
| QT-08 | Đổi giá vắc xin không làm thay đổi hóa đơn cũ                                                         | ĐX    |
| QT-09 | Khách hàng chỉ truy cập được dữ liệu của mình và người mình giám hộ; kiểm tra ở backend               | ĐX    |
| QT-10 | Email lỗi không làm mất đăng ký đã lưu                                                                | ĐX    |
| QT-11 | Số lượng tối đa của đợt tiêm không được thấp hơn số đăng ký đang giữ chỗ (mọi trạng thái trừ `DA_HUY`) | ĐX |

Trạng thái đăng ký [ĐX]: `CHO_DAT_LICH` (từ kê đơn) → `DA_DANG_KY` → `DA_TIEM`, hoặc `DA_HUY`, `VANG_MAT`.

## 5. Database

Dùng `db-schema.svg` (20 bảng) làm gốc. So với ảnh dbdiagram (18 bảng), bản này có thêm
`PASSWORD_RESET_TOKENS`, `PHIEUXUAT` và nhiều cột trạng thái, ngày, giá.

### 5.1 Chuyển từ MySQL sang PostgreSQL

| Trong schema                 | PostgreSQL                  |
| ---------------------------- | --------------------------- |
| `CHAR(36)`                   | `uuid`                      |
| `TINYINT(1)`                 | `boolean`                   |
| `DATETIME`                   | `timestamptz`               |
| Tên `TAIKHOAN`, `MaTaiKhoan` | `tai_khoan`, `ma_tai_khoan` |

`CHITIET_DK_TIEM.MaHoaDon` đang là `VARCHAR(36)`, lệch với `HOADON.MaHoaDon` là `CHAR(36)`. Đổi cả hai sang `uuid`.

### 5.2 Thay đổi đề xuất

| #   | Vấn đề                                                                     | Đề xuất                                                                                       |
| --- | -------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------- |
| D1  | `HanSuDung` nằm ở `VACXIN`, trong khi mỗi lô có hạn riêng                  | Chuyển sang `LOVACXIN`                                                                        |
| D2  | `CHITIET_DK_TIEM` chỉ có `MaLo`. Lúc kê đơn mới biết vắc xin, chưa biết lô | Thêm `MaVacXin` bắt buộc; `MaLo` để trống đến khi tiêm                                        |
| D3  | `DoTuoiTiemChung` là chữ, không kiểm tra tự động được                      | Thêm `TuoiToiThieuThang`, `TuoiToiDaThang`; giữ cột chữ để hiển thị. Tính cả hai đầu theo tháng tròn; tối đa để trống là không giới hạn |
| D4  | Không phân biệt được phản hồi thường và cấp cao                            | Thêm `PHANHOI.CapCao` (boolean)                                                               |
| D5  | `MaHoaDon` có ở cả `HOSOBENHAN` và `CHITIET_DK_TIEM`                       | Chỉ giữ ở `CHITIET_DK_TIEM`                                                                   |
| D6  | Không lưu giá tại thời điểm bán                                            | Thêm `CHITIET_DK_TIEM.DonGia`                                                                 |
| D7  | Tài khoản và bệnh nhân: ảnh là 1-1, SVG là 1-n                             | Dùng 1-n để phụ huynh quản lý nhiều con. Tài khoản và nhân viên là 1-1 (unique)               |
| D8  | Màn hình dịch bệnh có cột vắc xin phòng bệnh, schema không có              | Thêm `DICHBENH.MaVacXin`, cho phép trống                                                      |
| D9  | Nhiều cột quan trọng cho phép trống; `TenDangNhap` chưa rõ có unique       | Thêm `NOT NULL`, `UNIQUE`, `CHECK (so_luong >= 0)`                                            |
| D10 | Không có bảng phác đồ: số mũi, khoảng cách giữa các mũi                    | Bản đầu: nhân viên y tế tự nhập ngày tiêm tiếp theo như SRS. Phác đồ tự động để giai đoạn sau |
| D11 | `VACXIN` chưa có mã ngắn, trạng thái (Q12, Q13)                            | Thêm `MaHienThi` (duy nhất), `TrangThai`, `NgayTao`, `NgayCapNhat`; tên và hàm lượng không trùng cả đôi |
| D12 | Hai người cùng sửa thì người lưu sau ghi đè người trước                   | Thêm `PhienBan` vào `VACXIN`, `TAIKHOAN`; lưu từ form cũ thì bị từ chối                       |
| D13 | `NHACUNGCAP` chỉ có tên (Q18)                                              | Tên duy nhất; thêm `SDT`, `Email`, `DiaChi` cho phép trống; thêm `PhienBan`, `NgayTao`, `NgayCapNhat` cho `NHACUNGCAP` và `LOVACXIN` |
| D14 | Nhập nhầm số lượng thì không có chỗ sửa mà vẫn giữ dấu vết (Q16)           | Thêm bảng `DIEUCHINHTON`: lô, người điều chỉnh, số cũ, số mới, lý do, thời điểm               |
| D15 | `LOVACXIN` có cột tính được hoặc chưa dùng tới                             | Bỏ `TinhTrang` (tính từ số lượng và hạn dùng); `MaHoaDon` thêm ở giai đoạn 6; chưa thêm `GhiChu` |
| D16 | `PHIEUXUAT` cần đủ thông tin để đối chiếu, và không bị lập hai lần khi mất mạng (Q20-Q23) | Mỗi phiếu một lô: `SoPhieu` duy nhất, số lượng, `LyDo`, `NoiNhan`, `GhiChu`, người xuất, `NgayXuat`; `MaYeuCau` do form sinh, duy nhất |
| D17 | `BENHNHAN` chưa có mã ngắn, và chưa rõ cột nào bắt buộc (Q24-Q28) | Thêm `MaHienThi` duy nhất, `PhienBan`, `NgayTao`, `NgayCapNhat`. Chỉ `MaTaiKhoan` và `NguoiGiamHo` được để trống |
| D18 | `LICHTIEMCHUNG` gắn với lô, giờ và đối tượng là chữ, không có trạng thái (Q33-Q40) | `MaLo` đổi thành `MaVacXin`; `ThoiGianChung` thành `GioBatDau`, `GioKetThuc`; `DoiTuong` thành `TuoiToiThieuThang`, `TuoiToiDaThang`; thêm `TrangThai`, `LyDoHuy`, `PhienBan`, `NgayTao`, `NgayCapNhat`. `CHITIET_DK_TIEM` tạo ở giai đoạn 4 với các cột đang dùng; `MaLo`, `ThoiGianCanTiem`, `GhiChu`, `DonGia`, `MaHoaDon` thêm ở giai đoạn dùng tới |
| D19 | Cần chặn đăng ký trùng (QT-02) và biết khách nào chưa được báo qua email (Q43) | Unique index một phần trên `CHITIET_DK_TIEM` (`MaLichTiem`, `MaBenhNhan`), bỏ qua `DA_HUY`. Thêm `MaThu`, `LoaiThu`, `TrangThaiThu`, `ThoiDiemThu` cho email gần nhất |

## 6. Yêu cầu phi chức năng

- Tối thiểu 5 người dùng đồng thời. [SRS]
- Mật khẩu băm bằng BCrypt; dùng HTTPS khi triển khai. [SRS, ĐX]
- Token đặt lại mật khẩu lưu ở dạng băm. [ĐX]
- Sao lưu database mỗi 12 giờ, giữ ít nhất 5 bản gần nhất. [SRS]
- Hiển thị tốt từ độ phân giải 1024x768. [SRS]

## 7. Ngoài phạm vi bản đầu [ĐX]

SMS (dùng email trước), thanh toán trực tuyến, phác đồ tự động, nhiều cơ sở tiêm, ứng dụng di động.

## 8. Quyết định của chủ dự án

Đã duyệt toàn bộ quyết định dưới đây ngày 2026-12-27, trừ mục có ghi ngày khác.

| #   | Câu hỏi                                                                    | Quyết định                                                                              |
| --- | -------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- |
| Q1  | Tồn kho giảm khi xuất kho hay khi tiêm? Trừ ở cả hai nơi sẽ bị trừ hai lần | Trừ 1 liều khi tiêm. Phiếu xuất chỉ dùng khi vắc xin rời trung tâm: chuyển đi, trả, hủy |
| Q2  | Một tài khoản quản lý nhiều bệnh nhân?                                     | Có (D7)                                                                                 |
| Q3  | Áp dụng các thay đổi schema D1-D10?                                        | Có                                                                                      |
| Q4  | Khách trả tiền trước hay sau khi tiêm?                                     | Trước khi tiêm; mũi miễn phí thì bỏ qua                                                 |
| Q5  | Email của tài khoản có bắt buộc không?                                     | Bắt buộc với mọi tài khoản, mỗi email một tài khoản                                     |
| Q6  | Cấp mật khẩu ban đầu thế nào?                                              | Hệ thống sinh mật khẩu tạm, hiện một lần, phải đổi ở lần đăng nhập đầu                  |
| Q7  | `HO_TRO` làm được gì với tài khoản khách?                                  | Tạo, xem, đặt lại mật khẩu. Sửa và khóa chỉ Admin                                       |
| Q8  | Lô được coi là sắp hết hạn từ khi nào?                                     | Khi còn từ 90 ngày trở xuống (duyệt 2026-12-28)                                         |
| Q9  | Tổng tồn kho có tính lô hết hạn không?                                     | Không, chỉ cộng lô còn hạn; lô hết hạn hiện riêng (duyệt 2026-12-28)                    |
| Q10 | Giới hạn số lần thử đăng nhập và quên mật khẩu thế nào?                    | Sai 5 lần trong 15 phút thì chặn tên đăng nhập đó 15 phút; đặt lại mật khẩu thì hết chặn. Mỗi email yêu cầu tối đa 3 liên kết mỗi giờ (duyệt 2026-12-28) |
| Q11 | `HO_TRO` có xem lại được CMND và nơi ở của khách không?                    | Chưa, chờ hồ sơ bệnh nhân ở giai đoạn 3 (duyệt 2026-12-28)                              |
| Q12 | Khách tìm vắc xin theo mã nào, vì `MaVacXin` là UUID?                      | Mã hiển thị do hệ thống sinh, dạng `VX-0001`, không sửa được (duyệt 2026-12-28)         |
| Q13 | "Xóa" vắc xin và loại vắc xin hoạt động thế nào?                           | Vắc xin chỉ ngừng sử dụng, bật lại được. Loại xóa thật khi chưa có vắc xin nào thuộc loại đó (duyệt 2026-12-28) |
| Q14 | Ai được tra cứu vắc xin (KH-01)?                                           | Mọi người đã đăng nhập; menu chỉ hiện với `KHACH_HANG`, `HO_TRO`, `Y_TE` (duyệt 2026-12-28) |
| Q15 | Giá vắc xin có được để trống không?                                        | Không. Từ 0 trở lên, số đồng nguyên; 0 là miễn phí (duyệt 2026-12-28)                   |
| Q16 | Nhập nhầm số lượng của lô thì sửa thế nào?                                 | Thao tác riêng "Điều chỉnh số lượng", bắt buộc có lý do, lưu lịch sử. Form sửa lô không sửa được số lượng và vắc xin. `SoLuongNhap` giữ nguyên số lúc nhập, nên hóa đơn nhà cung cấp (TC-03) phải xem cả lịch sử điều chỉnh (duyệt 2026-12-29) |
| Q17 | Cùng một số lô được giao nhiều đợt thì sao?                                | Mỗi đợt là một dòng riêng. Chỉ từ chối khi trùng cả vắc xin, số lô, nhà cung cấp và ngày nhận (duyệt 2026-12-29) |
| Q18 | Nhà cung cấp lưu những gì?                                                 | Tên bắt buộc, không trùng; điện thoại, email, địa chỉ không bắt buộc (duyệt 2026-12-29) |
| Q19 | Lô nào không được nhập?                                                    | Lô đã hết hạn, lô có ngày nhận ở tương lai, lô của vắc xin đã ngừng sử dụng. Để chặn gõ nhầm năm, cả khi nhập và sửa: ngày nhận không quá 10 năm trước, hạn sử dụng không quá 10 năm sau ngày nhận. Giá nhập từ 0 trở lên (duyệt 2026-12-29) |
| Q20 | Phiếu xuất bắt buộc điền gì, lô hết hạn xuất được không?                   | Chuyển đi: bắt buộc nơi nhận, không nhận lô hết hạn. Trả nhà cung cấp: nơi nhận là nhà cung cấp của lô, hệ thống tự ghi. Hủy: bắt buộc ghi chú. Lô hết hạn chỉ được hủy hoặc trả (duyệt 2026-12-30) |
| Q21 | Phiếu xuất lập nhầm thì sửa thế nào?                                       | Phiếu không sửa, không xóa. Sửa tồn bằng "Điều chỉnh số lượng" (Q16), ghi số phiếu nhầm vào lý do (duyệt 2026-12-30) |
| Q22 | Phiếu xuất có số để đối chiếu không?                                       | Có, dạng `PX-0001`, hệ thống sinh, không sửa được; có thể nhảy số khi một lần xuất không thành công (duyệt 2026-12-30) |
| Q23 | Ngày xuất lấy từ đâu?                                                      | Thời điểm bấm xuất, người dùng không nhập (duyệt 2026-12-30) |
| Q24 | Ai được tạo và xem hồ sơ bệnh nhân? | `Y_TE` và `ADMIN` tạo, xem, sửa mọi hồ sơ. Khách chỉ xem hồ sơ gắn với tài khoản mình (KH-03, QT-09) (duyệt 2027-01-01). Khách còn được tự thêm hồ sơ và sửa thông tin liên hệ, xem Q29 đến Q31 (duyệt 2027-01-02) |
| Q25 | Hồ sơ có bắt buộc gắn tài khoản không? | Không. Gắn lúc tạo hoặc về sau bằng đúng tên đăng nhập hoặc email của tài khoản khách đang hoạt động, xem họ tên rồi mới gắn; đổi và gỡ được (duyệt 2027-01-01) |
| Q26 | Khi nào bắt buộc có người giám hộ? | Khi dưới 18 tuổi, tính đến hôm nay theo giờ Việt Nam, cả lúc tạo và lúc sửa (duyệt 2027-01-01) |
| Q27 | Tạo hồ sơ trùng họ tên và ngày sinh thì sao? | Cảnh báo và cho xem hồ sơ đã có; xác nhận là người khác thì vẫn tạo được. Hai người cùng tạo một lúc thì người sau vẫn được cảnh báo (duyệt 2027-01-01) |
| Q28 | Dữ liệu hồ sơ theo quy tắc nào? | Mã dạng `BN000123`, hệ thống sinh, không sửa được, có thể nhảy số. Giới tính Nam hoặc Nữ. Ngày sinh không ở tương lai, không quá 150 năm trước (chặn gõ nhầm). Điện thoại lưu dạng liền, mã nước 84 (viết `+84`, `0084` hay `84`) đổi thành `0`, nhiều hồ sơ dùng chung được. Chưa có xóa hồ sơ (duyệt 2027-01-01) |
| Q29 | Khách tự sửa được gì trong hồ sơ? | Điện thoại, địa chỉ, người giám hộ. Họ tên, ngày sinh, giới tính do nhân viên y tế sửa, vì chúng xác định bệnh nhân là ai và dùng để xét độ tuổi tiêm (duyệt 2027-01-02) |
| Q30 | Khách thêm hồ sơ trùng họ tên và ngày sinh thì sao? | Trùng trong tài khoản mình: cảnh báo, xác nhận là người khác thì vẫn thêm được. Trùng với hồ sơ khác: vẫn thêm và không cho khách biết, để không lộ ai có hồ sơ ở trung tâm; trang hồ sơ của nhân viên y tế hiện cảnh báo để đối chiếu (duyệt 2027-01-02) |
| Q31 | Một tài khoản khách tự thêm được bao nhiêu hồ sơ? | Tài khoản đang có từ 10 hồ sơ thì khách không tự thêm được nữa. Nhân viên y tế gắn hồ sơ thì không bị giới hạn (duyệt 2027-01-02) |
| Q32 | Khách vào trang nào sau khi đăng nhập? | Trang Hồ sơ (duyệt 2027-01-02) |
| Q33 | Ai được dùng lịch tiêm? | `ADMIN` tạo, sửa, hủy. `ADMIN` và `Y_TE` xem đợt tiêm và danh sách người đăng ký (duyệt 2027-01-02) |
| Q34 | Độ tuổi của đợt tiêm lấy từ đâu? | Điền sẵn theo vắc xin; được thu hẹp, không được vượt ra ngoài khoảng của vắc xin (duyệt 2027-01-02) |
| Q35 | Đợt đã có người đăng ký thì sửa được gì? | Không đổi được vắc xin, ngày, độ tuổi; muốn đổi thì hủy và tạo đợt mới. Vẫn sửa được giờ, địa điểm, số lượng, nhân viên, ghi chú (duyệt 2027-01-02) |
| Q36 | Hủy đợt tiêm thế nào? | Không xóa. Bắt buộc có lý do, không mở lại. Các đăng ký `DA_DANG_KY` chuyển thành `DA_HUY` cùng lúc. Email báo khách làm cùng KH-02 (duyệt 2027-01-02) |
| Q37 | Cảnh báo thiếu liều tính thế nào? | So số lượng tối đa với tổng liều của các lô còn hạn đến ngày tiêm. Nêu thêm số chỗ của các đợt chưa kết thúc khác cùng vắc xin, nhưng không trừ đi. Vẫn cho lưu (duyệt 2027-01-02) |
| Q38 | Nhân viên y tế có đợt khác trùng giờ thì sao? | Cảnh báo, vẫn cho lưu. Hai đợt nối tiếp nhau không tính là trùng (duyệt 2027-01-02) |
| Q39 | Đợt tiêm có bắt buộc có nhân viên không? | Có, ít nhất một người, là tài khoản đang hoạt động có quyền `Y_TE` (duyệt 2027-01-02) |
| Q40 | Giới hạn thời gian của đợt tiêm? | Giờ bắt đầu phải sau hiện tại; ngày tiêm không quá 1 năm tới (chặn gõ nhầm năm). Đợt đã bắt đầu thì không sửa, không hủy (duyệt 2027-01-02) |
| Q41 | Khách đăng ký và tự hủy đến khi nào? | Cùng một hạn: hết ngày hôm trước ngày tiêm, giờ Việt Nam (duyệt 2027-01-02) |
| Q42 | Đã có lịch sắp tới ở đợt khác cùng vắc xin thì sao? | Cảnh báo kèm ngày, xác nhận thì vẫn đăng ký được, vì hệ thống chưa có phác đồ (D10) (duyệt 2027-01-02) |
| Q43 | Email gửi lỗi thì làm gì? | Đăng ký vẫn giữ (QT-10). Gửi một lần và lưu kết quả; lỗi, hoặc việc gửi bị bỏ dở quá 10 phút, thì trang đợt tiêm hiện "Chưa báo được qua email" kèm điện thoại để nhân viên gọi (duyệt 2027-01-02) |
| Q44 | Đổi giờ hoặc địa điểm của đợt đã có người đăng ký thì có báo khách không? | Có, email nêu thông tin cũ và mới. Đổi số lượng, nhân viên, ghi chú thì không gửi (duyệt 2027-01-02) |
| Q45 | Hủy rồi có đăng ký lại cùng đợt được không? | Được, nếu còn chỗ. QT-02 chỉ tính đăng ký chưa hủy (duyệt 2027-01-02) |
| Q46 | Email về lịch tiêm gửi cho ai? | Tài khoản đang gắn với hồ sơ lúc gửi. Hồ sơ đã bị gỡ tài khoản thì tính là chưa báo được (duyệt 2027-01-02) |
| Q47 | Khách có thấy lý do trung tâm hủy đợt không? | Có, trong email và ở trang lịch hẹn; form hủy nói rõ điều này (duyệt 2027-01-02) |

## 9. Lộ trình

Mỗi giai đoạn gồm migration, API, giao diện và test.

- [x] **0. Khung dự án:** backend, frontend, PostgreSQL bằng Docker Compose, migration đầu tiên
- [x] **1. Tài khoản:** TK-01 đến TK-04
- [x] **2. Danh mục và kho:** TC-01, KHO-01 đến KHO-03, KH-01
- [x] **3. Bệnh nhân:** YT-01, YT-02, KH-03
- [x] **4. Lịch và đăng ký:** LT-01, LT-02, KH-02
- [ ] **5. Tiêm và kê đơn:** YT-03, YT-04
- [ ] **6. Tài chính:** TC-02 đến TC-04
- [ ] **7. Chăm sóc khách hàng:** HT-01 đến HT-04, KH-04, KH-05, KH-07
- [ ] **8. Dịch bệnh và hoàn thiện:** KH-06, DB-01, sao lưu, triển khai
