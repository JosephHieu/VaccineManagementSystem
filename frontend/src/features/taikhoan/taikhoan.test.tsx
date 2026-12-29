import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, type XuLy } from '@/test/giaLap'

const KHACH = {
  maTaiKhoan: 'k1',
  tenDangNhap: 'khach1',
  hoTen: 'Khách',
  email: 'k@example.com',
  trangThai: true,
  vaiTro: ['KHACH_HANG'],
}
const motTrang = (t: object) => ok({ items: [t], page: 0, size: 20, totalItems: 1, totalPages: 1 })
const laAdmin: XuLy = () => phien(nguoi(['ADMIN']))
const laHoTro: XuLy = () => phien(nguoi(['HO_TRO']))

test('TK-03: vai trò khác không mở được trang quản trị', async () => {
  giaLap({ [LAM_MOI]: laHoTro })
  mo('/quan-tri/tai-khoan')
  expect(await screen.findByRole('alert')).toHaveTextContent('không có quyền')
})

test('TK-03: tạo tài khoản, hiện lỗi từng ô rồi hiện mật khẩu tạm', async () => {
  const TAO = 'POST /api/v1/tai-khoan'
  const tao = vi
    .fn<XuLy>()
    .mockReturnValueOnce(
      loi(409, 'EMAIL_DA_DUNG', 'Email đã được sử dụng', [{ field: 'email', message: 'Email đã được sử dụng' }]),
    )
    .mockReturnValueOnce(ok({ maTaiKhoan: 'm2', tenDangNhap: 'kho1', matKhauTam: 'Tam23456' }, 201))
  const lanGoi = giaLap({ [LAM_MOI]: laAdmin, [TAO]: tao })
  mo('/quan-tri/tai-khoan/moi')
  await screen.findByRole('heading', { name: 'Tạo tài khoản' })
  nhap(/Tên đăng nhập/, 'kho1')
  nhap(/Họ tên/, 'Thủ Kho')
  nhap(/Email/, 'kho1@example.com')
  bam('Tạo tài khoản')
  expect(await screen.findByText('Chọn ít nhất một quyền')).toBeInTheDocument()
  expect(tao).not.toHaveBeenCalled()

  fireEvent.click(screen.getByLabelText('Quản lý kho'))
  bam('Tạo tài khoản')
  await waitFor(() => expect(screen.getByLabelText(/Email/)).toHaveAccessibleDescription('Email đã được sử dụng'))
  expect(screen.getByLabelText(/Họ tên/)).toHaveValue('Thủ Kho')
  bam('Tạo tài khoản')
  expect(await screen.findByText('Tam23456')).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === TAO)?.noiDung).toMatchObject({
    tenDangNhap: 'kho1',
    vaiTro: ['KHO'],
    namSinh: null,
  })
})

test('TK-03: sửa tài khoản giữ giá trị cũ và gửi năm sinh dạng số', async () => {
  const SUA = 'PUT /api/v1/tai-khoan/k1'
  const chiTiet = {
    ...KHACH,
    // Admin đầu tiên tạo từ cấu hình cũ có thể mang tên không theo quy tắc
    tenDangNhap: 'ten@cu',
    vaiTro: ['KHO'],
    cmnd: null,
    noiO: null,
    moTa: null,
    namSinh: 1990,
    sdt: null,
    ngayTao: '',
    phienBan: 4,
  }
  const lanGoi = giaLap({
    [LAM_MOI]: laAdmin,
    'GET /api/v1/tai-khoan/k1': () => ok(chiTiet),
    [SUA]: () => ok(chiTiet),
  })
  mo('/quan-tri/tai-khoan/k1')
  await screen.findByRole('heading', { name: 'Sửa tài khoản' })
  expect(screen.getByLabelText('Quản lý kho')).toBeChecked()
  nhap(/Họ tên/, 'Tên Mới')
  bam('Lưu')
  expect(await screen.findByRole('heading', { name: 'Tài khoản' })).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === SUA)?.noiDung).toMatchObject({
    hoTen: 'Tên Mới',
    namSinh: 1990,
    vaiTro: ['KHO'],
    phienBan: 4,
  })
})

test('TK-03: khóa phải xác nhận, xong thì danh sách tự tải lại', async () => {
  const KHOA = 'PUT /api/v1/tai-khoan/k1/trang-thai'
  let trangThai = true
  const lanGoi = giaLap({
    [LAM_MOI]: laAdmin,
    'GET /api/v1/tai-khoan': () => motTrang({ ...KHACH, trangThai }),
    [KHOA]: () => {
      trangThai = false
      return ok({ ...KHACH, trangThai })
    },
  })
  mo('/quan-tri/tai-khoan')
  await screen.findByText('khach1')
  screen.getByRole('button', { name: 'Khóa' }).focus() // fireEvent không tự đưa focus vào nút
  bam('Khóa')
  expect(await screen.findByRole('alertdialog')).toHaveAccessibleDescription(/khach1 sẽ bị đăng xuất ngay/)
  bam('Không')
  await waitFor(() => expect(screen.getByRole('button', { name: 'Khóa' })).toHaveFocus())
  expect(lanGoi.some((l) => l.khoa === KHOA)).toBe(false)
  bam('Khóa')
  await screen.findByRole('alertdialog')
  bam('Khóa tài khoản')
  expect(await screen.findByText('Đã khóa')).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === KHOA)?.noiDung).toEqual({ trangThai: false })
})

test('TK-03: khóa thành công thì lỗi cũ của việc đặt lại mật khẩu biến mất', async () => {
  giaLap({
    [LAM_MOI]: laAdmin,
    'GET /api/v1/tai-khoan': () => motTrang(KHACH),
    'POST /api/v1/tai-khoan/k1/mat-khau-tam': () => loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi'),
    'PUT /api/v1/tai-khoan/k1/trang-thai': () => ok({ ...KHACH, trangThai: false }),
  })
  mo('/quan-tri/tai-khoan')
  await screen.findByText('khach1')
  bam('Đặt lại mật khẩu')
  fireEvent.click(within(await screen.findByRole('alertdialog')).getByRole('button', { name: 'Đặt lại mật khẩu' }))
  await screen.findByRole('alert')
  bam('Khóa')
  await screen.findByRole('alertdialog')
  bam('Khóa tài khoản')
  await waitFor(() => expect(screen.queryByRole('alert')).not.toBeInTheDocument())
})

test('TK-03: danh sách lỗi thì có nút thử lại; tìm kiếm nằm trên URL', async () => {
  const ds = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi'))
    .mockImplementation(() => motTrang(KHACH))
  const lanGoi = giaLap({ [LAM_MOI]: laAdmin, 'GET /api/v1/tai-khoan': ds })
  mo('/quan-tri/tai-khoan?tuKhoa=kh&page=2')
  expect(await screen.findByRole('alert')).toHaveTextContent('r-500')
  bam('Thử lại')
  await screen.findByText('khach1')
  expect(lanGoi.at(-1)?.url.search).toBe('?tuKhoa=kh&page=2')
  nhap(/Tìm theo/, 'an')
  bam('Tìm')
  await waitFor(() => expect(lanGoi.at(-1)?.url.search).toBe('?tuKhoa=an&page=0'))
})

test('TK-04: nhân viên hỗ trợ không thấy nút sửa và khóa', async () => {
  giaLap({ [LAM_MOI]: laHoTro, 'GET /api/v1/khach-hang/tai-khoan': () => motTrang(KHACH) })
  mo('/ho-tro/khach-hang')
  expect(await screen.findByText('khach1')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Đặt lại mật khẩu' })).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Khóa' })).not.toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Sửa' })).not.toBeInTheDocument()
})

test('TK-04: tạo tài khoản khách hàng', async () => {
  const TAO = 'POST /api/v1/khach-hang/tai-khoan'
  const lanGoi = giaLap({
    [LAM_MOI]: laHoTro,
    [TAO]: () => ok({ maTaiKhoan: 'k2', tenDangNhap: 'khach2', matKhauTam: 'Tam98765' }, 201),
  })
  mo('/ho-tro/khach-hang/moi')
  await screen.findByRole('heading', { name: 'Tạo tài khoản khách hàng' })
  nhap(/Tên đăng nhập/, 'khach2')
  nhap(/Họ tên/, 'Khách Hai')
  nhap(/Email/, 'k2@example.com')
  bam('Tạo tài khoản')
  expect(await screen.findByText('Tam98765')).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === TAO)?.noiDung).toEqual({
    tenDangNhap: 'khach2',
    hoTen: 'Khách Hai',
    email: 'k2@example.com',
    cmnd: '',
    noiO: '',
  })
})

test('TK-04: đặt lại mật khẩu phải xác nhận rồi mới hiện mật khẩu tạm', async () => {
  const CAP = 'POST /api/v1/khach-hang/tai-khoan/k1/mat-khau-tam'
  const lanGoi = giaLap({
    [LAM_MOI]: laHoTro,
    'GET /api/v1/khach-hang/tai-khoan': () => motTrang(KHACH),
    [CAP]: () => ok({ maTaiKhoan: 'k1', tenDangNhap: 'khach1', matKhauTam: 'Tam55555' }),
  })
  mo('/ho-tro/khach-hang')
  await screen.findByText('khach1')
  bam('Đặt lại mật khẩu')
  const hop = await screen.findByRole('alertdialog')
  expect(lanGoi.some((l) => l.khoa === CAP)).toBe(false)
  fireEvent.click(within(hop).getByRole('button', { name: 'Đặt lại mật khẩu' }))
  expect(await screen.findByText('Tam55555')).toBeInTheDocument()
})

test('TK-03: tìm không ra thì xóa được bộ lọc', async () => {
  const lanGoi = giaLap({ [LAM_MOI]: laAdmin })
  mo('/quan-tri/tai-khoan?tuKhoa=zzz')
  expect(await screen.findByRole('heading', { name: 'Không có tài khoản nào khớp' })).toBeInTheDocument()
  bam('Xóa bộ lọc')
  expect(await screen.findByRole('heading', { name: 'Chưa có tài khoản nào' })).toBeInTheDocument()
  expect(lanGoi.at(-1)?.url.searchParams.get('tuKhoa')).toBe('')
})
