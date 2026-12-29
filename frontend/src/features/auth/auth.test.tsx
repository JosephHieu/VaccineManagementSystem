import { screen, waitFor } from '@testing-library/react'
import { expect, test } from 'vitest'
import { baseApi } from '@/lib/baseApi'
import type { VaiTro } from '@/lib/vaiTro'
import { bam, CHUA_DANG_NHAP, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, type XuLy } from '@/test/giaLap'

const DANG_NHAP = 'POST /api/v1/auth/phien'

async function dangNhap() {
  await screen.findByRole('heading', { name: 'Đăng nhập' })
  nhap(/Tên đăng nhập/, 'thu')
  nhap(/Mật khẩu/, 'mat-khau')
  bam('Đăng nhập')
}

test.each<[VaiTro[], string]>([
  [['ADMIN'], 'Tài khoản'],
  [['HO_TRO'], 'Tài khoản khách hàng'],
  [['KHO'], 'Xin chào, Người Thử'],
  [['TAI_CHINH'], 'Vắc xin'],
  [['KHACH_HANG'], 'Tra cứu vắc xin'],
])('TK-01: %s đăng nhập thì đến trang "%s"', async (vaiTro, tieuDe) => {
  const lanGoi = giaLap({ [LAM_MOI]: CHUA_DANG_NHAP, [DANG_NHAP]: () => phien(nguoi(vaiTro)) })
  mo()
  await dangNhap()
  expect(await screen.findByRole('heading', { level: 1, name: tieuDe })).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === DANG_NHAP)?.noiDung).toEqual({ tenDangNhap: 'thu', matKhau: 'mat-khau' })
  expect(localStorage).toHaveLength(0)
  expect(sessionStorage).toHaveLength(0)
})

test.each([
  ['sai thông tin', () => loi(401, 'SAI_THONG_TIN_DANG_NHAP', 'Tên đăng nhập hoặc mật khẩu không đúng'), 'không đúng'],
  ['chặn vì sai nhiều lần', () => loi(429, 'DANG_NHAP_SAI_QUA_NHIEU', 'Hãy thử lại sau 15 phút'), '15 phút'],
  ['lỗi 500 kèm mã để báo lại', () => loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi'), 'r-500'],
  ['proxy trả nội dung lạ', () => new Response('<html>', { status: 502 }), 'Hãy thử lại sau'],
  ['mất mạng', () => Promise.reject(new TypeError('Failed to fetch')), 'Không kết nối được máy chủ'],
])('TK-01: đăng nhập gặp %s thì hiện thông báo và giữ dữ liệu đã nhập', async (_, traLoi, thongBao) => {
  const lanGoi = giaLap({ [LAM_MOI]: CHUA_DANG_NHAP, [DANG_NHAP]: traLoi })
  mo()
  await dangNhap()
  expect(await screen.findByRole('alert')).toHaveTextContent(thongBao)
  expect(screen.getByLabelText(/Tên đăng nhập/)).toHaveValue('thu')
  expect(lanGoi.filter((l) => l.khoa === LAM_MOI)).toHaveLength(1)
})

test('TK-01: để trống thì báo ở ô nhập và không gọi máy chủ', async () => {
  const lanGoi = giaLap({ [LAM_MOI]: CHUA_DANG_NHAP })
  mo()
  await screen.findByRole('heading', { name: 'Đăng nhập' })
  bam('Đăng nhập')
  await waitFor(() => expect(screen.getByLabelText(/Mật khẩu/)).toHaveAccessibleDescription('Nhập mật khẩu.'))
  expect(screen.getByLabelText(/Tên đăng nhập/)).toHaveAccessibleDescription('Nhập tên đăng nhập.')
  expect(lanGoi.some((l) => l.khoa === DANG_NHAP)).toBe(false)
})

test('TK-01: mất kết nối lúc mở trang thì thử lại được', async () => {
  let lan = 0
  giaLap({ [LAM_MOI]: () => (lan++ === 0 ? loi(500, 'INTERNAL_ERROR', 'x') : phien(nguoi(['KHO']))) })
  mo()
  expect(await screen.findByRole('alert')).toHaveTextContent('Không kết nối được')
  bam('Thử lại')
  expect(await screen.findByRole('heading', { name: 'Xin chào, Người Thử' })).toBeInTheDocument()
})

test('TK-01: mật khẩu tạm buộc đổi trước khi vào trang khác', async () => {
  const DOI = 'PUT /api/v1/auth/mat-khau'
  const lanGoi = giaLap({
    [LAM_MOI]: () => phien(nguoi(['ADMIN'], true)),
    [DOI]: () => phien(nguoi(['ADMIN']), 'token-2'),
  })
  mo('/quan-tri/tai-khoan')
  expect(await screen.findByRole('heading', { name: 'Đổi mật khẩu' })).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Tài khoản' })).not.toBeInTheDocument()

  nhap(/Mật khẩu tạm/, 'tam')
  nhap(/^Mật khẩu mới/, 'mat-khau-moi')
  nhap(/Nhập lại/, 'khac-nhau-roi')
  bam('Đổi mật khẩu')
  expect(await screen.findByText('Hai lần nhập chưa giống nhau')).toBeInTheDocument()
  expect(lanGoi.some((l) => l.khoa === DOI)).toBe(false)

  nhap(/Nhập lại/, 'mat-khau-moi')
  bam('Đổi mật khẩu')
  expect(await screen.findByRole('heading', { name: 'Tài khoản' })).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === DOI)?.noiDung).toEqual({ matKhauHienTai: 'tam', matKhauMoi: 'mat-khau-moi' })
  expect(lanGoi.at(-1)).toMatchObject({ khoa: 'GET /api/v1/tai-khoan', token: 'Bearer token-2' })
})

test('TK-01: lỗi mật khẩu hiện tại từ backend hiện đúng ô', async () => {
  const thongBao = 'Mật khẩu hiện tại chưa đúng'
  giaLap({
    [LAM_MOI]: () => phien(nguoi(['KHO'])),
    'PUT /api/v1/auth/mat-khau': () =>
      loi(400, 'MAT_KHAU_HIEN_TAI_SAI', thongBao, [{ field: 'matKhauHienTai', message: thongBao }]),
  })
  mo('/doi-mat-khau')
  await screen.findByRole('heading', { name: 'Đổi mật khẩu' })
  nhap(/Mật khẩu hiện tại/, 'sai')
  nhap(/^Mật khẩu mới/, 'mat-khau-moi')
  nhap(/Nhập lại/, 'mat-khau-moi')
  bam('Đổi mật khẩu')
  await waitFor(() => expect(screen.getByLabelText(/Mật khẩu hiện tại/)).toHaveAccessibleDescription(thongBao))
})

test('TK-01: đăng xuất thì xóa phiên và dữ liệu đã tải', async () => {
  giaLap({
    [LAM_MOI]: () => phien(nguoi(['ADMIN'])),
    'DELETE /api/v1/auth/phien': () => new Response(null, { status: 204 }),
  })
  const store = mo('/quan-tri/tai-khoan')
  await screen.findByText('Chưa có tài khoản nào')
  bam('Đăng xuất')
  expect(await screen.findByRole('heading', { name: 'Đăng nhập' })).toBeInTheDocument()
  expect(store.getState().phien.phien).toBeNull()
  expect(JSON.stringify(store.getState().api.queries)).not.toContain('danhSachTaiKhoan')
})

test('TK-02: gửi token lấy từ liên kết', async () => {
  const DAT_LAI = 'POST /api/v1/auth/mat-khau-moi'
  const lanGoi = giaLap({ [LAM_MOI]: CHUA_DANG_NHAP, [DAT_LAI]: () => new Response(null, { status: 204 }) })
  mo('/dat-lai-mat-khau#token=abc-123_x')
  await screen.findByRole('heading', { name: 'Đặt lại mật khẩu' })
  nhap(/^Mật khẩu mới/, 'mat-khau-moi')
  nhap(/Nhập lại/, 'mat-khau-moi')
  bam('Đặt lại mật khẩu')
  expect(await screen.findByText('Đã đặt lại mật khẩu')).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === DAT_LAI)?.noiDung).toEqual({ token: 'abc-123_x', matKhauMoi: 'mat-khau-moi' })
})

const DAT_LAI = 'POST /api/v1/auth/mat-khau-moi'
const YEU_CAU_DAT_LAI = 'POST /api/v1/auth/yeu-cau-dat-lai-mat-khau'

/** Như backend: access token hỏng thì từ chối, kể cả ở API công khai. */
const tuChoiToken =
  (xuLy: XuLy): XuLy =>
  (g) =>
    g.token ? loi(401, 'UNAUTHORIZED', 'Bạn chưa đăng nhập') : xuLy(g)

async function guiMatKhauMoi() {
  await screen.findByRole('heading', { name: 'Đặt lại mật khẩu' })
  nhap(/^Mật khẩu mới/, 'mat-khau-moi')
  nhap(/Nhập lại/, 'mat-khau-moi')
  bam('Đặt lại mật khẩu')
}

/** Mở trang khi đang đăng nhập; tab khác đã đổi cookie sang người mới. */
function moKhiTabKhacDaDoiNguoi(duongDan: string, cac: Record<string, XuLy>) {
  let lan = 0
  const lanGoi = giaLap({
    [LAM_MOI]: () =>
      lan++ === 0 ? phien(nguoi(['HO_TRO'])) : phien({ ...nguoi(['HO_TRO']), maTaiKhoan: 'm2' }, 'token-2'),
    ...cac,
  })
  return { store: mo(duongDan), lanGoi, soLanLamMoi: () => lanGoi.filter((l) => l.khoa === LAM_MOI).length - 1 }
}

test('TK-02: đặt lại mật khẩu không gửi access token và không làm mới phiên', async () => {
  const { lanGoi, soLanLamMoi } = moKhiTabKhacDaDoiNguoi('/dat-lai-mat-khau#token=abc', {
    [DAT_LAI]: tuChoiToken(() => new Response(null, { status: 204 })),
  })
  await guiMatKhauMoi()
  expect(await screen.findByText('Đã đặt lại mật khẩu')).toBeInTheDocument()
  expect(lanGoi.filter((l) => l.khoa === DAT_LAI).map((l) => l.token)).toEqual([null])
  expect(soLanLamMoi()).toBe(0)
})

test('TK-02: quên mật khẩu không gửi access token và không làm mới phiên', async () => {
  const { lanGoi, soLanLamMoi } = moKhiTabKhacDaDoiNguoi('/quen-mat-khau', {
    [YEU_CAU_DAT_LAI]: tuChoiToken(() => ok(undefined, 202)),
  })
  await screen.findByRole('heading', { name: 'Quên mật khẩu' })
  nhap(/Email/, 'thu@example.com')
  bam('Gửi liên kết')
  expect(await screen.findByRole('heading', { name: 'Kiểm tra email' })).toBeInTheDocument()
  expect(lanGoi.filter((l) => l.khoa === YEU_CAU_DAT_LAI).map((l) => l.token)).toEqual([null])
  expect(soLanLamMoi()).toBe(0)
})

test.each([
  ['liên kết hỏng', () => loi(400, 'LIEN_KET_DAT_LAI_KHONG_HOP_LE', 'Liên kết không hợp lệ'), 'Liên kết không hợp lệ'],
  ['gặp 401', () => loi(401, 'UNAUTHORIZED', 'Bạn chưa đăng nhập'), 'Bạn chưa đăng nhập'],
  ['mất mạng', () => Promise.reject(new TypeError('Failed to fetch')), 'Không kết nối được máy chủ'],
])('TK-02: đặt lại thất bại vì %s thì báo lỗi và giữ phiên đang có', async (_, traLoi, thongBao) => {
  const { store, soLanLamMoi } = moKhiTabKhacDaDoiNguoi('/dat-lai-mat-khau#token=abc', { [DAT_LAI]: traLoi })
  await guiMatKhauMoi()
  expect(await screen.findByRole('alert')).toHaveTextContent(thongBao)
  expect(screen.getByLabelText(/^Mật khẩu mới/)).toHaveValue('mat-khau-moi')
  expect(store.getState().phien.phien).toMatchObject({ accessToken: 'token-1', nguoiDung: { maTaiKhoan: 'm1' } })
  expect(soLanLamMoi()).toBe(0)
})

test('TK-02: đặt lại xong thì xóa phiên và dữ liệu trong bộ nhớ, không gọi đăng xuất riêng', async () => {
  const lanGoi = giaLap({
    [LAM_MOI]: () => phien(nguoi(['HO_TRO'])),
    [DAT_LAI]: () => new Response(null, { status: 204 }),
    'DELETE /api/v1/auth/phien': () => loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi'),
    'GET /api/v1/rieng': () => ok('dữ liệu người trước'),
  })
  const store = mo('/dat-lai-mat-khau#token=abc')
  await screen.findByRole('heading', { name: 'Đặt lại mật khẩu' })
  const { rieng } = baseApi.injectEndpoints({
    endpoints: (build) => ({ rieng: build.query<string, void>({ query: () => '/rieng' }) }),
    overrideExisting: true,
  }).endpoints
  await store.dispatch(rieng.initiate())
  expect(JSON.stringify(store.getState().api.queries)).toContain('dữ liệu người trước')
  await guiMatKhauMoi()
  await waitFor(() => expect(store.getState().phien.phien).toBeNull())
  expect(screen.getByText('Đã đặt lại mật khẩu')).toBeInTheDocument()
  expect(JSON.stringify(store.getState().api.queries)).not.toContain('dữ liệu người trước')
  expect(lanGoi.some((l) => l.khoa.startsWith('DELETE'))).toBe(false)
})

test('TK-02: yêu cầu liên kết đặt lại', async () => {
  const YEU_CAU = 'POST /api/v1/auth/yeu-cau-dat-lai-mat-khau'
  const lanGoi = giaLap({ [LAM_MOI]: CHUA_DANG_NHAP, [YEU_CAU]: () => ok(undefined, 202) })
  mo('/quen-mat-khau')
  await screen.findByRole('heading', { name: 'Quên mật khẩu' })
  nhap(/Email/, 'thu@example.com')
  bam('Gửi liên kết')
  expect(await screen.findByRole('heading', { name: 'Kiểm tra email' })).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === YEU_CAU)?.noiDung).toEqual({ email: 'thu@example.com' })
})

test('TK-02: yêu cầu quá nhiều lần thì báo lỗi và giữ email đã nhập', async () => {
  giaLap({
    [LAM_MOI]: CHUA_DANG_NHAP,
    'POST /api/v1/auth/yeu-cau-dat-lai-mat-khau': () => loi(429, 'YEU_CAU_DAT_LAI_QUA_NHIEU', 'Thử lại sau 1 giờ'),
  })
  mo('/quen-mat-khau')
  await screen.findByRole('heading', { name: 'Quên mật khẩu' })
  nhap(/Email/, 'thu@example.com')
  bam('Gửi liên kết')
  expect(await screen.findByRole('alert')).toHaveTextContent('Thử lại sau 1 giờ')
  expect(screen.getByLabelText(/Email/)).toHaveValue('thu@example.com')
})

test('TK-01: nút hiện mật khẩu không gửi form', async () => {
  const lanGoi = giaLap({ [LAM_MOI]: CHUA_DANG_NHAP })
  mo()
  await screen.findByRole('heading', { name: 'Đăng nhập' })
  expect(screen.getByLabelText(/Mật khẩu/)).toHaveAttribute('type', 'password')
  bam('Hiện mật khẩu')
  expect(screen.getByLabelText(/Mật khẩu/)).toHaveAttribute('type', 'text')
  bam('Ẩn mật khẩu')
  expect(screen.getByLabelText(/Mật khẩu/)).toHaveAttribute('type', 'password')
  expect(lanGoi.some((l) => l.khoa === DANG_NHAP)).toBe(false)
})
