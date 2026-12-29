# Frontend: React, TypeScript, Vite

Nghiệp vụ và mã chức năng (KHO-01, KH-02...) nằm ở `docs/SPEC.md`. File này chỉ quy định cách viết code.

## Lệnh

Chạy trong `frontend/`.

- Chạy ứng dụng: `npm run dev`
- Build và kiểm tra kiểu: `npm run build`
- Lint: `npm run lint`
- Test: `npm test`
- Kiểm tra giao diện: `npm run test:giao-dien` (Playwright dùng Edge có sẵn, API giả; ảnh ở `test-results/anh/`). Thêm trang mới vào `e2e/giao-dien.spec.ts`.

## Cấu trúc

```
src/
├── app/              # store.ts, hooks.ts (useAppDispatch, useAppSelector), router, providers
├── components/       # dùng chung: Button, Input, Table, Modal
├── features/
│   └── <tính năng>/  # auth, taikhoan, vacxin, kho, benhnhan, lichtiem...
│       ├── api.ts    # endpoint RTK Query (injectEndpoints)
│       ├── slice.ts  # chỉ khi có state dùng chung
│       ├── components/
│       ├── pages/
│       ├── schemas.ts  # schema Zod cho form
│       └── types.ts
├── hooks/            # hook dùng chung
├── layouts/          # layout theo vai trò
├── lib/              # baseApi (RTK Query), định dạng ngày và tiền
└── main.tsx
```

- Tên tính năng trùng với package backend.
- Chỉ tạo thư mục khi có file thật.
- Tính năng này không import từ tính năng khác. Phần dùng chung đưa ra `components/`, `hooks/` hoặc `lib/`.
- Import từ thư mục khác dùng alias `@/`.

## Đặt tên

- Component: `LoVacXinTable.tsx`. Trang: `DanhSachLoPage.tsx`. Hook: `useDanhSachLo.ts`.
- Nghiệp vụ dùng tiếng Việt không dấu, trùng tên trường với API.
- Chữ trên giao diện viết tiếng Việt có dấu.

## TypeScript

- Bật `strict`. Không dùng `any`, `@ts-ignore` hay `!` để né lỗi kiểu.
- Trạng thái là union: `'DA_DANG_KY' | 'DA_TIEM'`.

## Component

- Function component. Một component làm một việc; dài quá khoảng 200 dòng thì xem lại để tách.
- Trang ghép các component; gọi API qua hook của RTK Query, không `fetch` trong component.
- Không dùng `useEffect` để tải dữ liệu hoặc để tính giá trị suy ra được từ props và state.
- `key` của danh sách là id, không dùng index.

## Quản lý state

Dùng Redux Toolkit. Chọn nơi lưu theo loại dữ liệu:

| Dữ liệu                                                           | Nơi lưu         |
| ----------------------------------------------------------------- | --------------- |
| Từ server (danh sách lô, lịch tiêm...)                            | RTK Query       |
| Dùng chung nhiều trang (người đăng nhập, access token, thông báo) | Slice           |
| Bộ lọc, số trang                                                  | URL             |
| Form                                                              | React Hook Form |
| Chỉ dùng trong một component (đóng mở modal)                      | `useState`      |

- Không chép dữ liệu của RTK Query sang slice hay `useState`.
- Viết slice bằng `createSlice`. Không viết action type, `switch` reducer hay `connect` kiểu cũ.
- Component dùng `useAppSelector` và `useAppDispatch`, không dùng bản không có kiểu.
- Giá trị suy ra được thì tính bằng selector, không lưu vào store.
- Store chỉ chứa dữ liệu tuần tự hóa được: ngày lưu dạng chuỗi ISO, không lưu `Date` hay hàm.
- Khi đăng xuất: xóa slice đăng nhập và gọi `baseApi.util.resetApiState()`, để người sau không thấy dữ liệu của người trước.

## Gọi API

- Cả ứng dụng có một `baseApi` trong `lib/`. Mỗi tính năng thêm endpoint bằng `injectEndpoints`.
- Base query bóc `data` từ `ApiResponse`; khi lỗi trả về `status`, `code`, `message`, `errors`, `requestId`.
- API công khai (đăng nhập, quên và đặt lại mật khẩu) khai báo `extraOptions: { congKhai: true }`: không gửi access token, không làm mới phiên khi gặp 401.
- Khai báo `providesTags` và `invalidatesTags` để danh sách tự tải lại sau khi thêm, sửa, xóa.
- Xử lý theo `code`, không so sánh câu chữ của `message`.
- Access token chỉ giữ trong store (bộ nhớ). Không lưu `localStorage`, không dùng redux-persist cho token. Refresh token do backend đặt trong cookie HttpOnly.
- Khi access token hết hạn: base query làm mới một lần rồi gửi lại. Nhiều request cùng gặp 401 chỉ gọi làm mới một lần. Thất bại thì xóa phiên và về trang đăng nhập.

## Form

- React Hook Form và Zod. Vẫn hiển thị lỗi backend: `errors[].field` gắn vào đúng ô nhập.
- Khóa nút gửi khi đang xử lý. Lỗi thì giữ nguyên dữ liệu người dùng đã nhập.

## Giao diện

- Mỗi trang có dữ liệu phải có đủ bốn trạng thái: đang tải, lỗi (có nút thử lại), trống, có dữ liệu.
- Lỗi 500 hiện kèm `requestId` để người dùng báo lại.
- Thao tác khó hoàn tác (hủy lịch, xuất kho, khóa tài khoản) phải có bước xác nhận.
- Mọi ô nhập có `label`, dùng được bằng bàn phím, không chỉ dùng màu để báo trạng thái.
- Dùng tốt từ 1024px; các trang của khách hàng dùng tốt cả trên điện thoại.
- Trang danh sách: `useBoLoc` (bộ lọc trên URL), `OTimKiem`, `DanhSachTrang` (đủ bốn trạng thái và phân trang). Làm xong một việc thì `dispatch(baoXong('...'))`.
- Dùng lại component trong `components/` trước khi tạo mới. Chỉ dùng một cách viết CSS trong cả dự án.
- Ngày hiện `dd/MM/yyyy`, tiền hiện `1.500.000 ₫`, qua hàm trong `lib/`.

## Phân quyền

- Route được bảo vệ theo vai trò; ẩn chức năng người dùng không có quyền.
- Đây chỉ là để tiện sử dụng. Backend mới là nơi quyết định quyền.

## Test

- Vitest và Testing Library. Tìm phần tử theo vai trò hoặc nhãn, như người dùng nhìn thấy.
- Component dùng store thì test với store thật tạo mới cho từng test, không mock hook Redux.
- Ưu tiên test form, phân quyền và cách xử lý lỗi API.

## Trước khi báo xong

1. `npm run build`, `npm run lint` và `npm test` đều đạt.
2. Đã mở trang trên trình duyệt, thử cả trường hợp lỗi, Console không báo lỗi.
3. Không thêm thư viện khi chưa hỏi.

## Môi trường

- Đọc cấu hình qua `lib/env.ts` (kiểm tra bằng Zod), không gọi `import.meta.env` rải rác.
- Biến `VITE_*` nằm trong file gửi tới trình duyệt, ai cũng đọc được. Không đặt bí mật ở đây.
- Gọi API bằng đường dẫn `/api/v1`: dev dùng proxy của Vite, prod dùng reverse proxy.

## Thiết kế và responsive

- Theo `docs/DESIGN.md`. Màu, cỡ chữ, khoảng cách lấy từ design token, không viết giá trị lẻ. Token khai báo trong `src/index.css`; thêm cỡ chữ mới thì khai báo cả ở `lib/cn.ts`.
- Dùng Tailwind CSS và shadcn/ui, chỉnh theo DESIGN.md, không để giao diện mặc định.
- Tránh: gradient tím xanh, mọi thứ nằm trong card bo tròn giống nhau, emoji làm icon, chữ quảng cáo sáo rỗng.
- Mọi trang chạy tốt ở mobile (<768px), tablet (768-1023px), desktop (≥1024px). Viết mobile trước.
- Menu: thanh bên ở desktop, thu gọn ở tablet, menu trượt hoặc thanh dưới ở mobile.
- Bảng: ở mobile chuyển thành danh sách, giữ thông tin chính và nút thao tác. Form còn một cột.
- Trang không cuộn ngang. Vùng chạm tối thiểu 44x44px. Không giấu chức năng chỉ hiện khi rê chuột.
- Trước khi báo xong: chụp bằng Playwright ở 375px, 768px, 1440px, tự xem ảnh và sửa.

## Kiến trúc

- SPA bằng React, Vite và React Router. Không dùng Next.js hay render phía server.
- Mỗi trang có URL riêng; tải lại trang hoặc mở thẳng URL vẫn chạy đúng.
- Chuyển trang bằng `<Link>` hoặc `useNavigate`, không dùng `<a href>` hay `window.location` cho trang nội bộ.
- Mỗi trang tải bằng `lazy()`, để khách hàng không phải tải code của khu quản trị.
- HTML trong `docs/design-mau/` chỉ để tham khảo, không import hay chép nguyên vào `src/`.
