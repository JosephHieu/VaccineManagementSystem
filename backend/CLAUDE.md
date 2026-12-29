# Backend: Java 21, Spring Boot, PostgreSQL

Nghiệp vụ và mã chức năng (KHO-01, QT-01...) nằm ở `docs/SPEC.md`. File này chỉ quy định cách viết code.

## Lệnh

Chạy trong `backend/`. Trên Windows dùng `.\mvnw`.

- Chạy ứng dụng: `./mvnw spring-boot:run`
- Chạy mọi test: `./mvnw verify`
- Chạy một test: `./mvnw test -Dtest=LoVacXinServiceImplTest`

## Cấu trúc

```
src/main/java/vn/tiemchung/
├── common/
│   ├── config/       # cấu hình dùng chung
│   ├── dto/          # ApiResponse, PageResponse
│   ├── exception/    # ErrorCode, AppException, GlobalExceptionHandler
│   ├── security/     # SecurityConfig, JWT
│   └── util/         # TimKiem (tìm, phân trang), RangBuoc (đổi lỗi ràng buộc thành 409), Chuoi
└── <tính năng>/      # auth, taikhoan, vacxin, kho, benhnhan, lichtiem, tiemchung, hoadon, hotro, dichbenh
    ├── controller/
    ├── service/        # interface: LoVacXinService
    │   └── impl/       # LoVacXinServiceImpl
    ├── repository/
    ├── entity/
    ├── dto/
    │   ├── request/    # NhapLoRequest, XuatKhoRequest
    │   └── response/   # LoVacXinResponse, PhieuXuatResponse
    └── mapper/
```

- Test đặt ở `src/test/java`, cùng package với class được test.
- Chỉ tạo thư mục khi có file thật.
- `common/` chỉ chứa thứ từ hai tính năng trở lên cùng dùng, và không phụ thuộc vào tính năng nào.

## Đặt tên

- Nghiệp vụ dùng tiếng Việt không dấu theo schema, phần kỹ thuật dùng tiếng Anh: `LoVacXinService`, `NhapLoRequest`, `LoVacXinResponse`.
- Package viết liền chữ thường: `lichtiem`. Bảng và cột dùng snake_case: `lo_vac_xin`, `so_luong`.
- Thông báo cho người dùng viết tiếng Việt có dấu.

## Trách nhiệm từng tầng

- **Controller:** nhận request, `@Valid`, gọi service, trả `ResponseEntity<ApiResponse<T>>`. Không có nghiệp vụ, không gọi repository.
- **Service:** nghiệp vụ và `@Transactional` (đọc thì `readOnly = true`). Nhận và trả DTO, không dùng `ResponseEntity` hay `ApiResponse`.
- **Repository:** chỉ truy vấn.
- **Mapper:** chuyển entity và DTO bằng MapStruct, không có nghiệp vụ.
- Tính năng này gọi tính năng khác qua service, không dùng repository của nhau. Tránh phụ thuộc vòng.

## Viết code

- DTO là `record`. Dữ liệu nhận vào đặt ở `dto/request`, tên kết thúc bằng `Request`;
  dữ liệu trả ra đặt ở `dto/response`, tên kết thúc bằng `Response`.
- Không dùng chung một class cho cả request và response. Tạo mới và cập nhật dùng request riêng nếu khác trường.
- Annotation validate (`@NotBlank`, `@Positive`...) chỉ đặt ở request.
- Response không chứa mật khẩu, token băm hay trường nội bộ. Không bao giờ trả entity ra API.
- Inject qua constructor, field `final`. Không dùng `@Autowired` trên field.
- Trạng thái dùng `enum`, lưu bằng `EnumType.STRING`.
- Tiền dùng `BigDecimal`. Thời điểm dùng `Instant`, ngày dùng `LocalDate`.
- Mỗi service gồm interface ở `service/` và class `...Impl` ở `service/impl/`.
- Nơi khác chỉ inject interface, không inject `Impl`.
- `@Service` và `@Transactional` đặt ở `Impl`. Mô tả nghiệp vụ của method viết ở interface.
- Không thêm thư viện khi chưa hỏi.
- Comment giải thích lý do, không diễn lại code.

## API

- URL dạng `/api/v1/lo-vac-xin`: danh từ, kebab-case, không có động từ như `/getLoVacXin`.
- Controller luôn trả `ResponseEntity<ApiResponse<T>>`; danh sách trả `ResponseEntity<ApiResponse<PageResponse<T>>>`.
  Xóa trả `ResponseEntity<Void>` với 204.
  - `ApiResponse`: `success`, `code`, `message`, `data`, `errors[{field, message}]`, `requestId`, `timestamp`. Bỏ trường null.
  - `PageResponse`: `items`, `page` (từ 0), `size`, `totalItems`, `totalPages`.
- HTTP status đặt bằng `ResponseEntity`, không dùng `@ResponseStatus` và không lặp lại status trong body.
- Danh sách luôn phân trang, `size` tối đa 100, chỉ cho sắp xếp theo các cột được phép.
- Dùng đúng HTTP status, không trả 200 kèm `success: false`:

| Status          | Khi nào                                        |
| --------------- | ---------------------------------------------- |
| 200 / 201 / 204 | Thành công / tạo mới / xóa (không có body)     |
| 400             | Dữ liệu sai định dạng hoặc thiếu               |
| 401 / 403       | Chưa đăng nhập / không có quyền                |
| 404             | Không tìm thấy                                 |
| 409             | Vi phạm trạng thái: hết tồn kho, trùng đăng ký |
| 429             | Quá nhiều yêu cầu                              |
| 500             | Lỗi không lường trước                          |

## Xử lý lỗi

- Service ném `AppException(ErrorCode.X)`. `ErrorCode` khai báo mã, thông báo và HTTP status.
- Chỉ `GlobalExceptionHandler` tạo response lỗi. Lỗi 401/403 từ Spring Security cũng phải trả cùng dạng `ApiResponse`.
- Lỗi 500 trả thông báo chung kèm `requestId`; stack trace chỉ ghi vào log.
- Không `catch` rồi bỏ qua. Không `catch (Exception)` trong service.

## Bảo mật

- Endpoint mặc định phải đăng nhập; endpoint công khai khai báo rõ trong `SecurityConfig`.
- Kiểm tra vai trò bằng `@PreAuthorize`. Kiểm tra quyền sở hữu dữ liệu trong service (QT-09).
- Lấy mã người dùng từ token, không nhận từ request.
- Bí mật đọc từ biến môi trường, không có giá trị mặc định trong code.

## Database

- Request sửa toàn bộ thông tin gửi kèm `phienBan` nhận được lúc mở form; khác số hiện tại thì trả 409 `DU_LIEU_DA_THAY_DOI`. So sánh sau khi đã khóa dòng.
- Trùng dữ liệu hay còn nơi dùng: để ràng buộc database quyết định, `flush()` rồi đổi lỗi bằng `RangBuoc`. Không kiểm tra trước bằng `exists`.
- Chỉ đổi cấu trúc bằng migration Flyway mới: `V2__them_lo_vac_xin.sql`. Không sửa migration đã commit.
- `ddl-auto: validate`, `open-in-view: false`.
- Đặt ràng buộc ở database: `NOT NULL`, `UNIQUE`, khóa ngoại, `CHECK`. Tạo index cho khóa ngoại.
- Quan hệ JPA để `LAZY`. Tránh N+1 bằng `@EntityGraph`, `join fetch` hoặc projection.
- Trừ tồn kho và nhận đăng ký phải an toàn khi nhiều request chạy cùng lúc: khóa dòng hoặc `UPDATE` có điều kiện.
- Không gửi email bên trong transaction; gửi sau khi commit.

## Test

- Service có nghiệp vụ: unit test. API: integration test với PostgreSQL thật qua Testcontainers, không dùng H2.
- Mỗi API có test thành công, dữ liệu sai và không đủ quyền.
- Mỗi quy tắc QT-xx có test bị từ chối, tên test chứa mã đó. QT-01 và QT-03 có thêm test chạy đồng thời.
- Không xóa hay nới lỏng test để cho qua.

## Môi trường

- Profile: `dev`, `test`, `prod`. Phần chung ở `application.yml`, file theo profile chỉ ghi chỗ khác biệt.
- `application.yml` mặc định an toàn: Swagger tắt, cookie `Secure` bật. Không đặt sẵn profile `dev` ở đây.
- Mật khẩu, JWT secret và địa chỉ database đọc từ biến môi trường. Ở prod, thiếu biến thì ứng dụng không khởi động.
- Dữ liệu mẫu chỉ nằm ở `db/dev-data`, chỉ profile `dev` nạp.
- Không viết `if (profile == "prod")` trong nghiệp vụ; dùng thuộc tính cấu hình.

## Lombok và MapStruct

- Service, controller, component: `@RequiredArgsConstructor` với field `final`. Log dùng `@Slf4j`.
- Entity: chỉ dùng `@Getter` và `@NoArgsConstructor(access = AccessLevel.PROTECTED)`.
  `@Setter` chỉ đặt trên từng field thật sự được sửa tự do.
- Không dùng `@Data`, `@EqualsAndHashCode` hay `@ToString` trên entity.
- Thay đổi có quy tắc thì viết method có tên rõ nghĩa: `loVacXin.truTon(soLuong)`, không `setSoLuong(...)`.
- DTO vẫn là `record`, không dùng Lombok thay thế.
- `@Builder` chỉ dùng khi class có nhiều tham số tùy chọn.
- Không dùng `@SneakyThrows`.
- MapStruct: `componentModel = "spring"`, `unmappedTargetPolicy = ERROR`, để quên một trường là lỗi biên dịch.

## Log

- Dùng `@Slf4j` và tham số `{}`: `log.info("Xuất kho thành công maLo={} soLuong={}", maLo, soLuong)`.
  Không dùng `System.out`, `printStackTrace` hay cộng chuỗi.
- Mọi dòng log của request có `requestId` và mã người dùng, gắn qua MDC, kể cả trong tác vụ `@Async`.
- Một filter ghi mỗi request một dòng: phương thức, đường dẫn, status, thời gian. Không ghi body hay query string.
- Mức log:
  - `ERROR`: lỗi hệ thống cần người xử lý, luôn kèm exception.
  - `WARN`: bất thường nhưng đã xử lý, như bị từ chối vì hết tồn kho, đăng nhập sai nhiều lần.
  - `INFO`: sự kiện nghiệp vụ quan trọng, như nhập kho, xuất kho, ghi nhận mũi tiêm, khóa tài khoản.
  - `DEBUG`: chi tiết để dò lỗi, tắt ở prod.
- Mỗi lỗi chỉ ghi một lần, tại `GlobalExceptionHandler`. Không vừa log vừa ném lại.
- Không ghi mật khẩu, token, CMND, email, số điện thoại, bệnh án. Dùng mã định danh thay thế.
- dev: log dễ đọc, hiện SQL, ghi thêm vào `logs/app.log`. prod: JSON ra console, mức INFO, không hiện SQL.

## Trước khi báo xong

1. `./mvnw verify` đạt.
2. Database đổi thì đã có migration mới.
3. API đổi thì tài liệu OpenAPI đúng, và đã báo phần frontend cần sửa theo.
