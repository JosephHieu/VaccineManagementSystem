import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import type { VaiTro } from '@/lib/vaiTro'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, TRANG_RONG, type XuLy } from '@/test/giaLap'

// Bệnh nhân bịa
const CON = {
  maBenhNhan: 'b1',
  maHienThi: 'BN000123',
  tenBenhNhan: 'Bé Thử',
  ngaySinh: '2024-02-01',
  tuoiThang: 35,
  gioiTinh: 'NU',
  nguoiGiamHo: 'Mẹ Thử',
  diaChi: 'Nơi thử',
  sdt: '0900000000',
  phienBan: 2,
}
const ME = { ...CON, maBenhNhan: 'b2', maHienThi: 'BN000124', tenBenhNhan: 'Mẹ Thử', tuoiThang: 400, nguoiGiamHo: null }
const trang = (...items: object[]) => ok({ items, page: 0, size: 20, totalItems: items.length, totalPages: 1 })
const la =
  (...vaiTro: VaiTro[]): XuLy =>
  () =>
    phien(nguoi(vaiTro))

const DS = 'GET /api/v1/ho-so'
const THEM = 'POST /api/v1/ho-so'
const SUA = 'PUT /api/v1/ho-so/b1/lien-he'
const khach = {
  [LAM_MOI]: la('KHACH_HANG'),
  [DS]: () => trang(CON, ME),
  'GET /api/v1/ho-so/b1': () => ok(CON),
  'GET /api/v1/ho-so/b2': () => ok(ME),
}

test.each(['/ho-so/cua-nguoi-khac', '/ho-so/cua-nguoi-khac/sua'])(
  'QT-09: đổi mã trên URL thành %s thì báo lỗi, không hiện hồ sơ hay form',
  async (duongDan) => {
    giaLap({
      ...khach,
      'GET /api/v1/ho-so/cua-nguoi-khac': () =>
        loi(404, 'HO_SO_KHONG_TON_TAI', 'Không tìm thấy hồ sơ này trong tài khoản của bạn'),
    })
    mo(duongDan)
    expect(await screen.findByRole('alert')).toHaveTextContent('Không tìm thấy hồ sơ này')
    expect(screen.getByRole('link', { name: 'Về danh sách hồ sơ' })).toBeInTheDocument()
    expect(screen.queryByText(/BN0001/)).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Lưu' })).not.toBeInTheDocument()
  },
)

test.each(['/ho-so', '/ho-so/moi', '/ho-so/b1', '/ho-so/b1/sua'])('KH-03: nhân viên không mở được %s', async (d) => {
  const lanGoi = giaLap({ [LAM_MOI]: la('ADMIN') })
  mo(d)
  expect(await screen.findByRole('alert')).toHaveTextContent('không có quyền')
  expect(lanGoi.some((l) => l.url.pathname.includes('ho-so'))).toBe(false)
})

test('KH-03: khách vào thẳng danh sách, mở hồ sơ rồi đổi người ở đầu trang', async () => {
  giaLap(khach)
  mo('/')
  fireEvent.click(await screen.findByRole('link', { name: 'Xem hồ sơ của Bé Thử' }))
  expect(await screen.findByRole('heading', { level: 1, name: 'Bé Thử' })).toBeInTheDocument()
  expect(screen.getByText('01/02/2024 (2 tuổi 11 tháng)')).toBeInTheDocument()
  expect(screen.getByText(/chưa ghi nhận mũi tiêm nào/)).toBeInTheDocument()
  await screen.findByLabelText(/Đang xem hồ sơ của/)
  nhap(/Đang xem hồ sơ của/, 'b2')
  expect(await screen.findByRole('heading', { level: 1, name: 'Mẹ Thử' })).toBeInTheDocument()
  expect(screen.getByLabelText(/Đang xem hồ sơ của/)).toHaveValue('b2')
  expect(screen.getByLabelText(/Đang xem hồ sơ của/)).toHaveFocus()
})

test('KH-03: ô đổi người luôn lấy danh sách mới, không dùng bản đã lưu', async () => {
  let dsMoi = false
  giaLap({ ...khach, [DS]: () => (dsMoi ? trang(CON, ME, { ...ME, maBenhNhan: 'b3', tenBenhNhan: 'Bé Mới' }) : trang(CON, ME)) })
  mo('/ho-so/b1')
  await screen.findByLabelText(/Đang xem hồ sơ của/)
  dsMoi = true
  fireEvent.click(screen.getByRole('link', { name: 'Về danh sách hồ sơ' }))
  fireEvent.click(await screen.findByRole('link', { name: 'Xem hồ sơ của Bé Thử' }))
  expect(await screen.findByRole('option', { name: /Bé Mới/ })).toBeInTheDocument()
})

test('KH-03: chưa có hồ sơ nào thì chỉ cách thêm', async () => {
  giaLap({ ...khach, [DS]: () => ok(TRANG_RONG) })
  mo('/ho-so')
  expect(await screen.findByRole('heading', { name: 'Chưa có hồ sơ nào' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Thêm hồ sơ' })).toHaveAttribute('href', '/ho-so/moi')
})

test('KH-03: thêm hồ sơ trùng trong tài khoản thì hỏi lại; không gửi mã tài khoản', async () => {
  const lanGoi = giaLap({
    ...khach,
    [THEM]: ({ noiDung }) =>
      (noiDung as { xacNhanKhongTrung: boolean }).xacNhanKhongTrung
        ? ok(CON, 201)
        : loi(409, 'HO_SO_CO_THE_TRUNG', 'Đã có hồ sơ cùng họ tên và ngày sinh'),
  })
  mo('/ho-so/moi')
  await screen.findByLabelText(/Họ và tên/)
  nhap(/Họ và tên/, 'Bé Thử')
  nhap(/Ngày sinh/, '1/2/2024')
  nhap(/Giới tính/, 'NU')
  nhap(/Người giám hộ/, 'Mẹ Thử')
  nhap(/Điện thoại/, '0900000000')
  nhap(/Địa chỉ/, 'Nơi thử')
  bam('Thêm hồ sơ')
  const hop = within(await screen.findByRole('alertdialog'))
  expect(hop.getByText(/đã có hồ sơ của Bé Thử, sinh ngày 01\/02\/2024/)).toBeInTheDocument()
  bam('Không')
  await waitFor(() => expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument())
  expect(screen.getByLabelText(/Địa chỉ/)).toHaveValue('Nơi thử')

  bam('Thêm hồ sơ')
  await screen.findByRole('alertdialog')
  bam('Vẫn thêm hồ sơ mới')
  expect(await screen.findByText('Đã thêm hồ sơ của Bé Thử')).toBeInTheDocument()
  expect(await screen.findByRole('heading', { level: 1, name: 'Bé Thử' })).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === THEM)?.noiDung).toEqual({
    tenBenhNhan: 'Bé Thử',
    ngaySinh: '2024-02-01',
    gioiTinh: 'NU',
    nguoiGiamHo: 'Mẹ Thử',
    diaChi: 'Nơi thử',
    sdt: '0900000000',
    xacNhanKhongTrung: true,
  })
})

test('KH-03: chỉ sửa được thông tin liên hệ; lỗi thì giữ dữ liệu đang nhập', async () => {
  const sua = vi
    .fn<XuLy>()
    .mockReturnValueOnce(
      loi(400, 'THIEU_NGUOI_GIAM_HO', 'Thiếu', [{ field: 'nguoiGiamHo', message: 'Phải có người giám hộ' }]),
    )
    .mockReturnValueOnce(loi(409, 'DU_LIEU_DA_THAY_DOI', 'Vừa được người khác sửa'))
    .mockReturnValueOnce(ok(CON))
  const lanGoi = giaLap({ ...khach, [SUA]: sua })
  mo('/ho-so/b1/sua')
  expect(await screen.findByLabelText(/Điện thoại/)).toHaveValue('0900000000')
  expect(screen.queryByLabelText(/Họ và tên|Ngày sinh|Giới tính/)).not.toBeInTheDocument()

  nhap(/Điện thoại/, '123')
  bam('Lưu')
  await waitFor(() =>
    expect(screen.getByLabelText(/Điện thoại/)).toHaveAccessibleDescription('Số điện thoại chưa đúng'),
  )
  expect(sua).not.toHaveBeenCalled()

  nhap(/Điện thoại/, '0911111111')
  nhap(/Người giám hộ/, '')
  bam('Lưu')
  await waitFor(() =>
    expect(screen.getByLabelText(/Người giám hộ/)).toHaveAccessibleDescription('Phải có người giám hộ'),
  )
  nhap(/Người giám hộ/, 'Bố Thử')
  bam('Lưu')
  await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('người khác sửa'))
  expect(screen.getByLabelText(/Điện thoại/)).toHaveValue('0911111111')
  bam('Lưu')
  expect(await screen.findByText('Đã lưu thông tin của Bé Thử')).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === SUA)?.noiDung).toEqual({
    nguoiGiamHo: 'Bố Thử',
    diaChi: 'Nơi thử',
    sdt: '0911111111',
    phienBan: 2,
  })
})

test('Q30: nhân viên y tế thấy hồ sơ khác cùng họ tên và ngày sinh, không tính chính hồ sơ đang xem', async () => {
  const khac = { ...CON, maBenhNhan: 'b9', maHienThi: 'BN000999', daGanTaiKhoan: true }
  const trung = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi'))
    .mockReturnValueOnce(trang({ ...CON, daGanTaiKhoan: false }, khac))
  giaLap({
    [LAM_MOI]: la('Y_TE'),
    'GET /api/v1/benh-nhan/b1': () => ok({ ...CON, taiKhoan: null }),
    'GET /api/v1/benh-nhan/trung': trung,
  })
  mo('/y-te/benh-nhan/b1')
  // Lỗi thì phải nói là chưa kiểm tra được, không im lặng như khi không trùng
  expect(await screen.findByText(/Chưa kiểm tra được có hồ sơ nào trùng/)).toBeInTheDocument()
  bam('Thử lại')
  expect(await screen.findByRole('heading', { name: /Có hồ sơ khác cùng họ tên/ })).toBeInTheDocument()
  expect(screen.getByText(/sau khi đã xem giấy tờ/)).toBeInTheDocument()
  expect(screen.getByText('Đã gắn với một tài khoản khách')).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Xem hồ sơ BN000999' })).toHaveAttribute('href', '/y-te/benh-nhan/b9')
  expect(screen.queryByRole('link', { name: 'Xem hồ sơ BN000123' })).not.toBeInTheDocument()
})
