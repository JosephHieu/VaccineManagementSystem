import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { beforeEach, expect, test } from 'vitest'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, TRANG_RONG } from '@/test/giaLap'

// Số bịa để thử, không phải số liệu y tế
const LICH = {
  maLichTiem: 'd1',
  maVacXin: 'v1',
  maHienThi: 'VX-0001',
  tenVacXin: 'Vắc xin A',
  vacXinDangDung: true,
  ngayTiem: '2027-05-06',
  gioBatDau: '08:00',
  gioKetThuc: '10:00',
  soLuongNguoiTiem: 50,
  soDangKy: 0,
  soLieuConHan: 30,
  tuoiToiThieuThang: 3,
  tuoiToiDaThang: 9,
  diaDiem: 'Điểm A',
  ghiChu: null,
  tinhTrang: 'SAP_TOI',
  lyDoHuy: null,
  cacNhanVien: [{ maNhanVien: 'nv1', tenNhanVien: 'Người Một', dangHoatDong: true }],
  phienBan: 4,
}
const VAC_XIN = [
  { maVacXin: 'v1', maHienThi: 'VX-0001', tenVacXin: 'Vắc xin A', hamLuong: null, tuoiToiThieuThang: 2, tuoiToiDaThang: 11 },
  { maVacXin: 'v2', maHienThi: 'VX-0002', tenVacXin: 'Vắc xin B', hamLuong: null, tuoiToiThieuThang: 22, tuoiToiDaThang: null },
]
const NHAN_VIEN = [
  { maNhanVien: 'nv1', tenNhanVien: 'Người Một', tenDangNhap: 'mot' },
  { maNhanVien: 'nv2', tenNhanVien: 'Người Hai', tenDangNhap: 'hai' },
]
const trang = (items: unknown[]) => ok({ items, page: 0, size: 20, totalItems: items.length, totalPages: 1 })
const KHONG_CANH_BAO = { soLieuConHan: 1000, soChoDotKhac: 0, trungGio: [] }

const XEM = 'GET /api/v1/lich-tiem/d1'
const CANH_BAO = 'GET /api/v1/lich-tiem/canh-bao'
const TAO = 'POST /api/v1/lich-tiem'
const SUA = 'PUT /api/v1/lich-tiem/d1'
const HUY = 'PUT /api/v1/lich-tiem/d1/trang-thai'
const DANG_KY = 'GET /api/v1/lich-tiem/d1/dang-ky'
const admin = {
  [LAM_MOI]: () => phien(nguoi(['ADMIN'])),
  'GET /api/v1/vac-xin': () => trang(VAC_XIN),
  'GET /api/v1/nhan-vien-y-te': () => trang(NHAN_VIEN),
  [CANH_BAO]: () => ok(KHONG_CANH_BAO),
  [XEM]: () => ok(LICH),
  [DANG_KY]: () => ok(TRANG_RONG),
}

beforeEach(() => sessionStorage.clear())

async function dienForm() {
  mo('/lich-tiem/moi')
  fireEvent.change(await screen.findByLabelText(/Vắc xin/), { target: { value: 'v1' } })
  nhap(/Ngày tiêm/, '6/5/2027')
  nhap(/Giờ bắt đầu/, '7h30')
  nhap(/Giờ kết thúc/, '1030')
  nhap(/Địa điểm/, ' Điểm A ')
  nhap(/Số lượng tối đa/, '1.200')
  fireEvent.click(screen.getByLabelText(/Người Hai/))
}

test('LT-01: chọn vắc xin thì điền sẵn độ tuổi, đổi vắc xin thì điền lại', async () => {
  giaLap(admin)
  mo('/lich-tiem/moi')
  const vacXin = await screen.findByLabelText(/Vắc xin/)
  fireEvent.change(vacXin, { target: { value: 'v1' } })
  expect(screen.getByLabelText(/Tối thiểu/)).toHaveValue('2')
  expect(screen.getByLabelText(/Tối đa \(tháng/)).toHaveValue('11')
  fireEvent.change(vacXin, { target: { value: 'v2' } })
  expect(screen.getByLabelText(/Tối thiểu/)).toHaveValue('22')
  expect(screen.getByLabelText(/Tối đa \(tháng/)).toHaveValue('')
})

test('LT-01: thiếu liều và trùng giờ chỉ cảnh báo, vẫn lưu được', async () => {
  const goi = giaLap({
    ...admin,
    [CANH_BAO]: () =>
      ok({
        soLieuConHan: 30,
        soChoDotKhac: 15,
        trungGio: [
          {
            maNhanVien: 'nv2',
            tenNhanVien: 'Người Hai',
            maLichTiem: 'd9',
            tenVacXin: 'Vắc xin B',
            gioBatDau: '09:00',
            gioKetThuc: '11:00',
            diaDiem: 'Điểm B',
          },
        ],
      }),
    [TAO]: () => ok(LICH, 201),
  })
  await dienForm()
  expect(await screen.findByText('Chưa đủ liều cho 1.200 người')).toBeInTheDocument()
  expect(screen.getByText(/nhận tối đa 15 người/)).toBeInTheDocument()
  expect(await screen.findByText('Người Hai: Vắc xin B, 09:00 đến 11:00, Điểm B')).toBeInTheDocument()

  bam('Tạo đợt tiêm')
  await screen.findByRole('heading', { name: 'Người đăng ký' })
  expect(goi.find((g) => g.khoa === TAO)?.noiDung).toEqual({
    maVacXin: 'v1',
    ngayTiem: '2027-05-06',
    gioBatDau: '07:30',
    gioKetThuc: '10:30',
    soLuongNguoiTiem: 1200,
    tuoiToiThieuThang: 2,
    tuoiToiDaThang: 11,
    diaDiem: 'Điểm A',
    maNhanVien: ['nv2'],
    ghiChu: '',
  })
  const hoi = goi.filter((g) => g.khoa === CANH_BAO && g.url.searchParams.has('maNhanVien'))[0]?.url.searchParams
  expect(Object.fromEntries(hoi ?? [])).toEqual({
    maVacXin: 'v1',
    ngayTiem: '2027-05-06',
    gioBatDau: '07:30',
    gioKetThuc: '10:30',
    maNhanVien: 'nv2',
  })
})

test('LT-01: không kiểm tra được thì nói rõ, không coi là đủ liều', async () => {
  giaLap({ ...admin, [CANH_BAO]: () => loi(500, 'LOI_HE_THONG', 'Có lỗi') })
  await dienForm()
  expect(await screen.findByText(/Chưa kiểm tra được số liều/)).toBeInTheDocument()
})

test('LT-01: bỏ trống hay nhập sai thì báo ở từng ô, không gửi', async () => {
  const goi = giaLap(admin)
  mo('/lich-tiem/moi')
  await screen.findByLabelText(/Vắc xin/)
  bam('Tạo đợt tiêm')
  expect(await screen.findByText('Chọn ít nhất một nhân viên y tế')).toBeInTheDocument()
  expect(screen.getByLabelText(/Vắc xin/)).toHaveAccessibleDescription('Chọn vắc xin')

  await nhapGioNguoc()
  expect(goi.some((g) => g.khoa === TAO)).toBe(false)
})

async function nhapGioNguoc() {
  fireEvent.change(screen.getByLabelText(/Vắc xin/), { target: { value: 'v1' } })
  nhap(/Ngày tiêm/, '6/5/2027')
  nhap(/Giờ bắt đầu/, '10:00')
  nhap(/Giờ kết thúc/, '9:00')
  nhap(/Địa điểm/, 'Điểm A')
  nhap(/Số lượng tối đa/, '10')
  fireEvent.click(screen.getByLabelText(/Người Hai/))
  await waitFor(() =>
    expect(screen.getByLabelText(/Giờ kết thúc/)).toHaveAccessibleDescription('Giờ kết thúc phải sau giờ bắt đầu'),
  )
}

test('LT-01: lỗi backend vào đúng ô và giữ dữ liệu đã nhập', async () => {
  const cau = 'Độ tuổi của đợt tiêm không được vượt ra ngoài độ tuổi của vắc xin'
  giaLap({
    ...admin,
    [TAO]: () => loi(400, 'TUOI_NGOAI_VAC_XIN', cau, [{ field: 'tuoiToiDaThang', message: cau }]),
  })
  await dienForm()
  bam('Tạo đợt tiêm')
  await waitFor(() => expect(screen.getByLabelText(/Tối đa \(tháng/)).toHaveAccessibleDescription(cau))
  expect(screen.getByLabelText(/Địa điểm/)).toHaveValue(' Điểm A ')
  expect(screen.getByLabelText(/Người Hai/)).toBeChecked()
})

test('LT-01: đã có người đăng ký thì khóa vắc xin, ngày, tuổi; vẫn sửa được phần khác', async () => {
  const goi = giaLap({ ...admin, [XEM]: () => ok({ ...LICH, soDangKy: 12 }), [SUA]: () => ok(LICH) })
  mo('/lich-tiem/d1/sua')
  expect(await screen.findByText(/Đã có người đăng ký nên không đổi được/)).toBeInTheDocument()
  expect(screen.queryByLabelText(/Vắc xin/)).toBeNull()
  expect(screen.queryByLabelText(/Ngày tiêm/)).toBeNull()
  expect(screen.queryByLabelText(/Tối thiểu/)).toBeNull()
  nhap(/Địa điểm/, 'Điểm C')
  bam('Lưu')
  await screen.findByRole('heading', { name: 'Người đăng ký' })
  expect(goi.find((g) => g.khoa === SUA)?.noiDung).toMatchObject({
    maVacXin: 'v1',
    ngayTiem: '2027-05-06',
    tuoiToiThieuThang: 3,
    tuoiToiDaThang: 9,
    diaDiem: 'Điểm C',
    phienBan: 4,
  })
})

test('QT-11: số lượng dưới số đã đăng ký thì báo ở ô số lượng', async () => {
  const cau = 'Số lượng tối đa không được thấp hơn số người đã đăng ký'
  giaLap({
    ...admin,
    [XEM]: () => ok({ ...LICH, soDangKy: 12 }),
    [SUA]: () => loi(409, 'SO_LUONG_DUOI_DANG_KY', cau, [{ field: 'soLuongNguoiTiem', message: cau }]),
  })
  mo('/lich-tiem/d1/sua')
  await screen.findByLabelText(/Số lượng tối đa/)
  nhap(/Số lượng tối đa/, '5')
  bam('Lưu')
  await waitFor(() => expect(screen.getByLabelText(/Số lượng tối đa/)).toHaveAccessibleDescription(cau))
})

test('LT-01: nhân viên đã bị khóa vẫn hiện để bỏ chọn', async () => {
  const biKhoa = { maNhanVien: 'nv9', tenNhanVien: 'Người Chín', dangHoatDong: false }
  const goi = giaLap({
    ...admin,
    [XEM]: () => ok({ ...LICH, cacNhanVien: [...LICH.cacNhanVien, biKhoa] }),
    [SUA]: () => ok(LICH),
  })
  mo('/lich-tiem/d1/sua')
  const o = await screen.findByLabelText(/Người Chín.*hãy bỏ chọn/)
  expect(o).toBeChecked()
  fireEvent.click(o)
  bam('Lưu')
  await screen.findByRole('heading', { name: 'Người đăng ký' })
  expect(goi.find((g) => g.khoa === SUA)?.noiDung).toMatchObject({ maNhanVien: ['nv1'] })
})

test('LT-01: đợt đã bắt đầu thì không có form sửa', async () => {
  giaLap({ ...admin, [XEM]: () => ok({ ...LICH, tinhTrang: 'DANG_DIEN_RA' }) })
  mo('/lich-tiem/d1/sua')
  expect(await screen.findByText(/đã bắt đầu nên không sửa được/)).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Lưu' })).toBeNull()
})

test('LT-01: hủy phải có lý do, nêu số người bị hủy và gửi số đã thấy', async () => {
  let soDangKy = 12
  const goi = giaLap({
    ...admin,
    [XEM]: () => ok({ ...LICH, soDangKy }),
    [HUY]: () => {
      if (soDangKy === 13) return ok({ ...LICH, tinhTrang: 'DA_HUY', lyDoHuy: 'Mưa bão' })
      soDangKy = 13
      return loi(409, 'DU_LIEU_DA_THAY_DOI', 'Dữ liệu đã thay đổi')
    },
  })
  mo('/lich-tiem/d1')
  fireEvent.click(await screen.findByRole('button', { name: 'Hủy đợt tiêm' }))
  const hop = within(screen.getByRole('dialog'))
  expect(hop.getByText('12 người đã đăng ký sẽ bị hủy theo.')).toBeInTheDocument()
  expect(hop.getByText(/nhận được email kèm lý do/)).toBeInTheDocument()

  const nutHuy = hop.getByRole('button', { name: 'Hủy đợt tiêm' })
  fireEvent.click(nutHuy)
  await waitFor(() => expect(hop.getByLabelText(/Lý do hủy/)).toHaveAccessibleDescription('Không được để trống'))
  expect(goi.some((g) => g.khoa === HUY)).toBe(false)

  fireEvent.change(hop.getByLabelText(/Lý do hủy/), { target: { value: 'Mưa bão' } })
  fireEvent.click(nutHuy)
  // Có người vừa đăng ký thêm: hiện số mới, giữ lý do, chờ bấm lại
  expect(await hop.findByText('13 người đã đăng ký sẽ bị hủy theo.')).toBeInTheDocument()
  expect(hop.getByLabelText(/Lý do hủy/)).toHaveValue('Mưa bão')
  fireEvent.click(nutHuy)
  await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull())
  expect(goi.filter((g) => g.khoa === HUY).map((g) => g.noiDung)).toEqual([
    { lyDoHuy: 'Mưa bão', phienBan: 4, soDangKy: 12 },
    { lyDoHuy: 'Mưa bão', phienBan: 4, soDangKy: 13 },
  ])
})

const NGUOI_DANG_KY = {
  maChiTietDkTiem: 'c1',
  maBenhNhan: 'b1',
  maHienThi: 'BN000001',
  tenBenhNhan: 'Bé Thử',
  ngaySinh: '2026-12-06',
  tuoiThang: 5,
  nguoiGiamHo: 'Phụ Huynh Thử',
  sdt: '0000000001',
  trangThai: 'DA_DANG_KY',
  ngayTao: '2027-01-01T00:00:00Z',
  chuaBaoDuoc: true,
}

test('QT-10: email đang gửi thì trang tự hỏi lại, có lỗi thì hiện người cần gọi rồi dừng hỏi', async () => {
  let dangGui = true
  const goi = giaLap({
    ...admin,
    [DANG_KY]: ({ url }) => {
      if (url.searchParams.has('dangGui')) return trang(dangGui ? [NGUOI_DANG_KY] : [])
      if (url.searchParams.has('chuaBao')) return trang(dangGui ? [] : [NGUOI_DANG_KY])
      return trang([{ ...NGUOI_DANG_KY, chuaBaoDuoc: !dangGui }])
    },
  })
  const soLanHoi = () => goi.filter((g) => g.url.searchParams.has('dangGui')).length
  mo('/lich-tiem/d1')
  expect(await screen.findByText(/Đang gửi email cho 1 người/)).toBeInTheDocument()
  expect(await screen.findByRole('link', { name: 'Bé Thử' })).toBeInTheDocument()
  expect(screen.queryByText('Chưa báo được qua email')).toBeNull()
  dangGui = false
  expect(await screen.findByText(/gửi cho 1 người không thành công/, {}, { timeout: 5000 })).toBeInTheDocument()
  // Cả tiêu đề của phiếu và nhãn trong danh sách
  await waitFor(() => expect(screen.getAllByText('Chưa báo được qua email')).toHaveLength(2))
  expect(screen.queryByText(/Đang gửi email/)).toBeNull()
  const daHoi = soLanHoi()
  await new Promise((xong) => setTimeout(xong, 3500))
  expect(soLanHoi()).toBe(daHoi)
}, 15000)

test('LT-02: nhân viên y tế xem được người đăng ký nhưng không có nút tạo, sửa, hủy', async () => {
  giaLap({
    ...admin,
    [LAM_MOI]: () => phien(nguoi(['Y_TE'])),
    [DANG_KY]: ({ url }) => trang(url.searchParams.has('dangGui') ? [] : [NGUOI_DANG_KY]),
  })
  mo('/lich-tiem/d1')
  const dong = within((await screen.findByRole('link', { name: 'Bé Thử' })).closest('tr') ?? document.body)
  expect(dong.getByRole('link')).toHaveAttribute('href', '/y-te/benh-nhan/b1')
  expect(dong.getByText('5 tháng')).toBeInTheDocument()
  expect(dong.getByText('Đã đăng ký')).toBeInTheDocument()
  expect(dong.getByText('Chưa báo được qua email')).toBeInTheDocument()
  expect(await screen.findByText(/gửi cho 1 người không thành công/)).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Sửa đợt tiêm' })).toBeNull()
  expect(screen.queryByRole('button', { name: 'Hủy đợt tiêm' })).toBeNull()
})

test.each(['/lich-tiem/moi', '/lich-tiem/d1/sua'])('LT-01: nhân viên y tế không mở được %s', async (duongDan) => {
  giaLap({ ...admin, [LAM_MOI]: () => phien(nguoi(['Y_TE'])) })
  mo(duongDan)
  expect(await screen.findByText('Bạn không có quyền xem trang này.')).toBeInTheDocument()
})

test('LT-01: phiếu thiếu liều không theo bộ lọc; lọc theo tình trạng', async () => {
  const goi = giaLap({
    ...admin,
    'GET /api/v1/lich-tiem': ({ url }) =>
      url.searchParams.get('thieuLieu') ? trang([LICH]) : trang([{ ...LICH, maLichTiem: 'd2', soDangKy: 7 }]),
  })
  mo('/lich-tiem')
  expect(await screen.findByText('Cần 50, kho có 30 liều còn hạn')).toBeInTheDocument()
  expect(await screen.findByText('7/50')).toBeInTheDocument()
  fireEvent.change(screen.getByLabelText('Tình trạng'), { target: { value: 'DA_HUY' } })
  await waitFor(() => expect(goi.some((g) => g.url.searchParams.get('nhom') === 'DA_HUY')).toBe(true))
  const thieu = goi.filter((g) => g.url.searchParams.get('thieuLieu'))
  expect(thieu.every((g) => !g.url.searchParams.has('nhom'))).toBe(true)
  expect(screen.getByText('Cần 50, kho có 30 liều còn hạn')).toBeInTheDocument()
})
