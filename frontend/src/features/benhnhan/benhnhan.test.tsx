import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import type { VaiTro } from '@/lib/vaiTro'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, type XuLy } from '@/test/giaLap'

// Bệnh nhân bịa
const BN = {
  maBenhNhan: 'b1',
  maHienThi: 'BN000123',
  tenBenhNhan: 'Bé Thử',
  ngaySinh: '2024-02-01',
  tuoiThang: 35,
  gioiTinh: 'NU',
  nguoiGiamHo: 'Mẹ Thử',
  diaChi: 'Nơi thử',
  sdt: '0900000000',
  taiKhoan: null,
  phienBan: 2,
}
const KHACH = { maTaiKhoan: 'k1', tenDangNhap: 'me.thu', hoTen: 'Mẹ Thử' }
const trang = (...items: object[]) => ok({ items, page: 0, size: 20, totalItems: items.length, totalPages: 1 })
const la =
  (...vaiTro: VaiTro[]): XuLy =>
  () =>
    phien(nguoi(vaiTro))

const GOC = '/y-te/benh-nhan'
const DS = 'GET /api/v1/benh-nhan'
const XEM = 'GET /api/v1/benh-nhan/b1'
const TRUNG = 'GET /api/v1/benh-nhan/trung'
const TAO = 'POST /api/v1/benh-nhan'
const SUA = 'PUT /api/v1/benh-nhan/b1'
const GAN = 'PUT /api/v1/benh-nhan/b1/tai-khoan'
const TIM_KHACH = 'GET /api/v1/benh-nhan/tai-khoan-khach'
const yTe = { [LAM_MOI]: la('Y_TE'), [DS]: () => trang(BN), [XEM]: () => ok(BN) }

test.each([GOC, `${GOC}/moi`, `${GOC}/b1`, `${GOC}/b1/sua`])('YT-01: hỗ trợ khách hàng không mở được %s', async (d) => {
  const lanGoi = giaLap({ [LAM_MOI]: la('HO_TRO') })
  mo(d)
  expect(await screen.findByRole('alert')).toHaveTextContent('không có quyền')
  expect(lanGoi.some((l) => l.url.pathname.includes('benh-nhan'))).toBe(false)
})

test('YT-01: nhân viên y tế vào thẳng danh sách, tìm rồi mở hồ sơ', async () => {
  const lanGoi = giaLap(yTe)
  mo('/')
  expect(await screen.findByRole('heading', { name: 'Bệnh nhân' })).toBeInTheDocument()
  expect(await screen.findByText('2 tuổi 11 tháng')).toBeInTheDocument()
  expect(screen.getByLabelText(/Tìm theo mã/)).toHaveAttribute('autocomplete', 'off')
  nhap(/Tìm theo mã, họ tên hoặc số điện thoại/, ' BN123 ')
  bam('Tìm')
  await waitFor(() => expect(lanGoi.findLast((l) => l.khoa === DS)?.url.searchParams.get('tuKhoa')).toBe('BN123'))
  fireEvent.click(await screen.findByRole('link', { name: 'Bé Thử' }))
  expect(await screen.findByText('BN000123')).toBeInTheDocument()
  expect(screen.getByText('01/02/2024 (2 tuổi 11 tháng)')).toBeInTheDocument()
  expect(screen.getByText(/chưa ghi nhận mũi tiêm nào/)).toBeInTheDocument()
})

test('YT-01: danh sách trống và tìm không ra', async () => {
  giaLap({ [LAM_MOI]: la('Y_TE') })
  mo(GOC)
  expect(await screen.findByText('Chưa có bệnh nhân nào')).toBeInTheDocument()
  nhap(/Tìm theo mã/, 'zzz')
  bam('Tìm')
  expect(await screen.findByText('Không có bệnh nhân nào khớp')).toBeInTheDocument()
})

test('YT-01: không tìm thấy hồ sơ thì báo lỗi', async () => {
  giaLap({ ...yTe, [XEM]: () => loi(404, 'BENH_NHAN_KHONG_TON_TAI', 'Không tìm thấy bệnh nhân') })
  mo(`${GOC}/b1`)
  expect(await screen.findByRole('alert')).toHaveTextContent('Không tìm thấy bệnh nhân')
})

async function dienForm() {
  await screen.findByLabelText(/Họ và tên/)
  nhap(/Họ và tên/, ' Bé Thử ')
  nhap(/Ngày sinh/, '1/2/2024')
  nhap(/Giới tính/, 'NU')
  nhap(/Điện thoại/, '0900 000 000')
  nhap(/Địa chỉ/, 'Nơi thử')
}

test('YT-02: tạo hồ sơ, báo lỗi từng ô, thiếu người giám hộ thì gắn lỗi backend vào đúng ô', async () => {
  const tao = vi
    .fn<XuLy>()
    .mockReturnValueOnce(
      loi(400, 'THIEU_NGUOI_GIAM_HO', 'Thiếu', [{ field: 'nguoiGiamHo', message: 'Phải có người giám hộ' }]),
    )
    .mockReturnValueOnce(ok(BN, 201))
  const lanGoi = giaLap({ ...yTe, [TAO]: tao })
  mo(`${GOC}/moi`)
  await screen.findByLabelText(/Họ và tên/)
  bam('Tạo hồ sơ')
  expect(await screen.findByText('Chọn giới tính', { selector: 'p' })).toBeInTheDocument()
  expect(screen.getAllByText('Không được để trống')).toHaveLength(4)

  await dienForm()
  nhap(/Ngày sinh/, '31/02/2024')
  nhap(/Điện thoại/, '123')
  bam('Tạo hồ sơ')
  await waitFor(() => expect(screen.getByLabelText(/Ngày sinh/)).toHaveAccessibleDescription(/ngày\/tháng\/năm/))
  expect(screen.getByLabelText(/Điện thoại/)).toHaveAccessibleDescription('Số điện thoại chưa đúng')
  expect(tao).not.toHaveBeenCalled()

  await dienForm()
  bam('Tạo hồ sơ')
  await waitFor(() =>
    expect(screen.getByLabelText(/Người giám hộ/)).toHaveAccessibleDescription('Phải có người giám hộ'),
  )
  expect(screen.getByLabelText(/Địa chỉ/)).toHaveValue('Nơi thử')
  nhap(/Người giám hộ/, 'Mẹ Thử')
  bam('Tạo hồ sơ')
  expect(await screen.findByText('Đã tạo hồ sơ BN000123')).toBeInTheDocument()
  expect(await screen.findByRole('heading', { name: 'Bé Thử' })).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === TAO)?.noiDung).toEqual({
    tenBenhNhan: 'Bé Thử',
    ngaySinh: '2024-02-01',
    gioiTinh: 'NU',
    nguoiGiamHo: 'Mẹ Thử',
    diaChi: 'Nơi thử',
    sdt: '0900 000 000',
    maTaiKhoan: null,
    xacNhanKhongTrung: false,
  })
})

test('YT-02: có thể trùng thì hiện hồ sơ đã có, xác nhận mới tạo', async () => {
  const lanGoi = giaLap({
    ...yTe,
    [TRUNG]: () => trang(BN),
    [TAO]: ({ noiDung }) =>
      (noiDung as { xacNhanKhongTrung: boolean }).xacNhanKhongTrung
        ? ok({ ...BN, maHienThi: 'BN000124' }, 201)
        : loi(409, 'HO_SO_CO_THE_TRUNG', 'Đã có hồ sơ cùng họ tên và ngày sinh'),
  })
  mo(`${GOC}/moi`)
  await dienForm()
  bam('Tạo hồ sơ')
  const hop = within(await screen.findByRole('dialog'))
  expect(await hop.findByRole('link', { name: /Mở hồ sơ BN000123/ })).toHaveAttribute('target', '_blank')
  const tim = lanGoi.findLast((l) => l.khoa === TRUNG)?.url.searchParams
  expect([tim?.get('tenBenhNhan'), tim?.get('ngaySinh')]).toEqual(['Bé Thử', '2024-02-01'])

  bam('Quay lại')
  await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument())
  expect(screen.getByLabelText(/Địa chỉ/)).toHaveValue('Nơi thử')
  expect(lanGoi.filter((l) => l.khoa === TAO)).toHaveLength(1)

  bam('Tạo hồ sơ')
  await screen.findByRole('dialog')
  await waitFor(() => expect(screen.getByRole('button', { name: 'Vẫn tạo hồ sơ mới' })).toBeEnabled())
  bam('Vẫn tạo hồ sơ mới')
  expect(await screen.findByText('Đã tạo hồ sơ BN000124')).toBeInTheDocument()
})

test('YT-02: gõ tài khoản mà chưa kiểm tra thì chưa tạo', async () => {
  const lanGoi = giaLap({
    ...yTe,
    [TAO]: () => ok(BN, 201),
    [TIM_KHACH]: ({ url }) =>
      url.searchParams.get('dinhDanh') === 'me.thu'
        ? ok(KHACH)
        : loi(400, 'TAI_KHOAN_KHACH_CHUA_DUNG', 'Không có tài khoản này'),
  })
  mo(`${GOC}/moi`)
  await dienForm()
  const o = /Tên đăng nhập hoặc email/
  nhap(o, 'sai')
  bam('Tạo hồ sơ')
  await waitFor(() => expect(screen.getByLabelText(o)).toHaveAccessibleDescription(/Bấm “Kiểm tra”/))
  expect(lanGoi.some((l) => l.khoa === TAO)).toBe(false)
  bam('Kiểm tra')
  await waitFor(() => expect(screen.getByLabelText(o)).toHaveAccessibleDescription('Không có tài khoản này'))

  nhap(o, 'me.thu')
  fireEvent.keyDown(screen.getByLabelText(o), { key: 'Enter' })
  expect(await screen.findByText('Tên đăng nhập: me.thu')).toBeInTheDocument()
  bam('Tạo hồ sơ')
  await screen.findByText('Đã tạo hồ sơ BN000123')
  expect(lanGoi.find((l) => l.khoa === TAO)?.noiDung).toMatchObject({ maTaiKhoan: 'k1' })
})

test('YT-02: kiểm tra lại mà tài khoản vừa bị khóa thì báo lỗi, không dùng kết quả cũ', async () => {
  const tim = vi
    .fn<XuLy>()
    .mockReturnValueOnce(ok(KHACH))
    .mockReturnValueOnce(loi(400, 'TAI_KHOAN_KHACH_CHUA_DUNG', 'Không có tài khoản này'))
  giaLap({ ...yTe, [TIM_KHACH]: tim })
  mo(`${GOC}/moi`)
  const o = /Tên đăng nhập hoặc email/
  await screen.findByLabelText(o)
  nhap(o, 'me.thu')
  bam('Kiểm tra')
  await screen.findByText('Tên đăng nhập: me.thu')
  bam('Chọn người khác')
  nhap(o, 'me.thu')
  bam('Kiểm tra')
  await waitFor(() => expect(screen.getByLabelText(o)).toHaveAccessibleDescription('Không có tài khoản này'))
  expect(screen.queryByText('Tên đăng nhập: me.thu')).not.toBeInTheDocument()
})

test('YT-02: sửa hồ sơ gửi kèm phiên bản; người khác vừa sửa thì giữ dữ liệu đang nhập', async () => {
  const sua = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(409, 'DU_LIEU_DA_THAY_DOI', 'Vừa được người khác sửa'))
    .mockReturnValueOnce(ok(BN))
  const lanGoi = giaLap({ ...yTe, [SUA]: sua })
  mo(`${GOC}/b1/sua`)
  expect(await screen.findByLabelText(/Ngày sinh/)).toHaveValue('01/02/2024')
  nhap(/Địa chỉ/, 'Nơi mới')
  bam('Lưu')
  expect(await screen.findByRole('alert')).toHaveTextContent('người khác sửa')
  expect(screen.getByLabelText(/Địa chỉ/)).toHaveValue('Nơi mới')
  bam('Lưu')
  expect(await screen.findByText('Đã lưu hồ sơ BN000123')).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === SUA)?.noiDung).toMatchObject({ diaChi: 'Nơi mới', phienBan: 2 })
})

test('YT-02: gắn tài khoản sau khi xem đúng người, rồi gỡ có xác nhận', async () => {
  let taiKhoan: object | null = null
  let phienBan = 2
  const lanGoi = giaLap({
    ...yTe,
    [XEM]: () => ok({ ...BN, taiKhoan, phienBan }),
    [TIM_KHACH]: () => ok(KHACH),
    [GAN]: ({ noiDung }) => {
      taiKhoan = (noiDung as { maTaiKhoan: string | null }).maTaiKhoan ? KHACH : null
      phienBan++
      return ok({ ...BN, taiKhoan, phienBan })
    },
  })
  mo(`${GOC}/b1`)
  expect(await screen.findByText(/Chưa gắn tài khoản nào/)).toBeInTheDocument()
  bam('Gắn tài khoản')
  const hop = within(await screen.findByRole('dialog'))
  expect(hop.queryByRole('button', { name: 'Gắn tài khoản' })).not.toBeInTheDocument()
  nhap(/Tên đăng nhập hoặc email/, 'me.thu')
  bam('Kiểm tra')
  fireEvent.click(await hop.findByRole('button', { name: 'Gắn tài khoản' }))
  expect(await screen.findByText('Đã gắn tài khoản của Mẹ Thử')).toBeInTheDocument()

  fireEvent.click(await screen.findByRole('button', { name: 'Gỡ tài khoản' }))
  const hoi = within(await screen.findByRole('alertdialog'))
  expect(hoi.getByText(/không còn xem được hồ sơ của Bé Thử/)).toBeInTheDocument()
  fireEvent.click(hoi.getByRole('button', { name: 'Gỡ tài khoản' }))
  expect(await screen.findByText(/Chưa gắn tài khoản nào/)).toBeInTheDocument()
  expect(lanGoi.filter((l) => l.khoa === GAN).map((l) => l.noiDung)).toEqual([
    { maTaiKhoan: 'k1', phienBan: 2 },
    { maTaiKhoan: null, phienBan: 3 },
  ])
})
