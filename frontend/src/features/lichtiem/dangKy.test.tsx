import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { expect, test } from 'vitest'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, ok, phien } from '@/test/giaLap'

// Số bịa để thử, không phải số liệu y tế
const DOT = {
  maLichTiem: 'd1',
  maVacXin: 'v1',
  tenVacXin: 'Vắc xin A',
  phongNguaBenh: 'bệnh thử',
  donGia: 150000,
  ngayTiem: '2027-05-06',
  gioBatDau: '08:00',
  gioKetThuc: '10:00',
  diaDiem: 'Điểm A',
  tuoiToiThieuThang: 2,
  tuoiToiDaThang: 24,
  soChoConLai: 1,
  tinhTrang: 'CON_CHO',
  phienBan: 3,
}
const hoSo = (ma: string, ten: string, them = {}) => ({
  maBenhNhan: ma,
  maHienThi: `BN${ma}`,
  tenBenhNhan: ten,
  tuoiThang: 5,
  lyDoKhongChon: null,
  ngayCungVacXin: [],
  ...them,
})
const LICH_HEN = {
  maChiTietDkTiem: 'c1',
  maLichTiem: 'd1',
  maVacXin: 'v1',
  tenVacXin: 'Vắc xin A',
  tenBenhNhan: 'Bé Một',
  ngayTiem: '2027-05-06',
  gioBatDau: '08:00',
  gioKetThuc: '10:00',
  diaDiem: 'Điểm A',
  trangThai: 'DA_DANG_KY',
  trungTamHuy: false,
  lyDoHuy: null,
  huyDuoc: true,
}
const trang = (...items: object[]) => ok({ items, page: 0, size: 100, totalItems: items.length, totalPages: 1 })

const DS_DOT = 'GET /api/v1/dot-tiem'
const XEM = 'GET /api/v1/dot-tiem/d1'
const HO_SO = 'GET /api/v1/dot-tiem/d1/ho-so'
const DANG_KY = 'POST /api/v1/dang-ky-tiem'
const DS_HEN = 'GET /api/v1/dang-ky-tiem'
const HUY = 'PUT /api/v1/dang-ky-tiem/c1/trang-thai'
const khach = {
  [LAM_MOI]: () => phien(nguoi(['KHACH_HANG'])),
  [XEM]: () => ok(DOT),
  [HO_SO]: () =>
    trang(hoSo('b1', 'Bé Một'), hoSo('b2', 'Bé Hai'), hoSo('b3', 'Bé Ba', { lyDoKhongChon: 'CHUA_DU_TUOI' })),
}

test('KH-02: chọn người, xác nhận rồi mới đăng ký', async () => {
  const goi = giaLap({ ...khach, [DANG_KY]: () => ok(LICH_HEN, 201), [DS_HEN]: () => trang(LICH_HEN) })
  mo('/dat-lich/d1')
  expect(await screen.findByRole('radio', { name: /Bé Ba.*Chưa đủ tuổi/ })).toBeDisabled()
  bam('Đăng ký tiêm')
  expect(screen.getByRole('alert')).toHaveTextContent('Chọn người sẽ tiêm')

  fireEvent.click(screen.getByRole('radio', { name: /Bé Hai/ }))
  bam('Đăng ký tiêm')
  const hop = within(screen.getByRole('alertdialog'))
  for (const chu of ['Bé Hai', 'Vắc xin A', '06/05/2027', '08:00 đến 10:00', 'Điểm A'])
    expect(hop.getByText(chu)).toBeInTheDocument()
  expect(hop.queryByText(/đã có lịch tiêm cùng vắc xin/)).toBeNull()
  expect(goi.some((g) => g.khoa === DANG_KY)).toBe(false)

  fireEvent.click(hop.getByRole('button', { name: 'Đăng ký' }))
  expect(await screen.findByRole('heading', { name: 'Lịch hẹn' })).toBeInTheDocument()
  expect(screen.getByText('Đã đăng ký tiêm cho Bé Hai')).toBeInTheDocument()
  expect(goi.find((g) => g.khoa === DANG_KY)?.noiDung).toEqual({
    maLichTiem: 'd1',
    maBenhNhan: 'b2',
    phienBan: 3,
    xacNhanTrungVacXin: false,
  })
})

test('KH-02: có lịch cùng vắc xin thì cảnh báo, xác nhận thì gửi kèm', async () => {
  const goi = giaLap({
    ...khach,
    [HO_SO]: () => trang(hoSo('b1', 'Bé Một', { ngayCungVacXin: ['2027-04-01'] })),
    [DANG_KY]: () => ok(LICH_HEN, 201),
  })
  mo('/dat-lich/d1')
  // Chỉ có một người thì chọn sẵn
  expect(await screen.findByRole('radio')).toBeChecked()
  bam('Đăng ký tiêm')
  const hop = within(screen.getByRole('alertdialog'))
  expect(hop.getByText(/01\/04\/2027/)).toHaveTextContent('đã có lịch tiêm cùng vắc xin này')
  fireEvent.click(hop.getByRole('button', { name: 'Đăng ký' }))
  await waitFor(() => expect(goi.find((g) => g.khoa === DANG_KY)?.noiDung).toMatchObject({ xacNhanTrungVacXin: true }))
})

test('QT-01: vừa hết chỗ thì báo, tải lại số chỗ và giữ người đã chọn', async () => {
  let het = false
  giaLap({
    ...khach,
    [XEM]: () => ok(het ? { ...DOT, soChoConLai: 0, tinhTrang: 'HET_CHO' } : DOT),
    [DANG_KY]: () => {
      het = true
      return loi(409, 'DOT_TIEM_HET_CHO', 'Đợt tiêm này vừa hết chỗ. Hãy chọn đợt khác')
    },
  })
  mo('/dat-lich/d1')
  fireEvent.click(await screen.findByRole('radio', { name: /Bé Hai/ }))
  bam('Đăng ký tiêm')
  fireEvent.click(within(screen.getByRole('alertdialog')).getByRole('button', { name: 'Đăng ký' }))
  expect(await screen.findByText(/vừa hết chỗ/)).toBeInTheDocument()
  expect(await screen.findByText('Đợt tiêm này đã hết chỗ.')).toBeInTheDocument()
  expect(screen.getByRole('radio', { name: /Bé Hai/ })).toBeChecked()
  expect(screen.getByRole('button', { name: 'Đăng ký tiêm' })).toBeDisabled()
})

test('KH-02: đợt vừa được sửa thì hiện thông tin mới, xác nhận lại mới đăng ký', async () => {
  let dot = DOT
  const goi = giaLap({
    ...khach,
    [XEM]: () => ok(dot),
    [DS_HEN]: () => trang(LICH_HEN),
    [DANG_KY]: () => {
      if (dot !== DOT) return ok(LICH_HEN, 201)
      dot = { ...DOT, tenVacXin: 'Vắc xin B', ngayTiem: '2027-05-13', phienBan: 4 }
      return loi(409, 'DU_LIEU_DA_THAY_DOI', 'Thông tin này vừa được người khác sửa')
    },
  })
  mo('/dat-lich/d1')
  fireEvent.click(await screen.findByRole('radio', { name: /Bé Hai/ }))
  bam('Đăng ký tiêm')
  fireEvent.click(within(screen.getByRole('alertdialog')).getByRole('button', { name: 'Đăng ký' }))
  expect(await screen.findByText(/Trung tâm vừa sửa đợt tiêm này/)).toBeInTheDocument()
  expect(await screen.findByRole('heading', { name: 'Vắc xin B' })).toBeInTheDocument()
  bam('Đăng ký tiêm')
  const hop = within(screen.getByRole('alertdialog'))
  expect(hop.getByText('13/05/2027')).toBeInTheDocument()
  fireEvent.click(hop.getByRole('button', { name: 'Đăng ký' }))
  expect(await screen.findByRole('heading', { name: 'Lịch hẹn' })).toBeInTheDocument()
  expect(goi.filter((g) => g.khoa === DANG_KY).map((g) => g.noiDung)).toMatchObject([{ phienBan: 3 }, { phienBan: 4 }])
})

test('KH-02: chưa có hồ sơ thì dẫn đến trang thêm hồ sơ', async () => {
  giaLap({ ...khach, [HO_SO]: () => trang() })
  mo('/dat-lich/d1')
  expect(await screen.findByRole('link', { name: 'Thêm hồ sơ' })).toHaveAttribute('href', '/ho-so/moi')
})

test.each(['NGUNG_NHAN', 'DA_HUY'])('KH-02: đợt %s thì không có nút đăng ký', async (tinhTrang) => {
  giaLap({ ...khach, [XEM]: () => ok({ ...DOT, tinhTrang }) })
  mo('/dat-lich/d1')
  expect(await screen.findByText(/không còn nhận đăng ký|đã hủy đợt tiêm/)).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Đăng ký tiêm' })).toBeNull()
})

test('KH-02: danh sách lọc theo vắc xin trên URL, hết chỗ thì không có nút', async () => {
  const goi = giaLap({
    ...khach,
    'GET /api/v1/vac-xin': () => trang({ maVacXin: 'v1', tenVacXin: 'Vắc xin A', hamLuong: null }),
    [DS_DOT]: () => trang(DOT, { ...DOT, maLichTiem: 'd2', ngayTiem: '2027-05-07', tinhTrang: 'HET_CHO' }),
  })
  mo('/dat-lich?maVacXin=v1')
  expect(await screen.findByRole('link', { name: 'Đăng ký Vắc xin A ngày 06/05/2027' })).toHaveAttribute(
    'href',
    '/dat-lich/d1',
  )
  expect(screen.getByText('Còn 1 chỗ')).toBeInTheDocument()
  expect(screen.getByText('Hết chỗ')).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: /07\/05\/2027/ })).toBeNull()
  expect(goi.find((g) => g.khoa === DS_DOT)?.url.searchParams.get('maVacXin')).toBe('v1')
  expect(await screen.findByLabelText('Vắc xin')).toHaveValue('v1')
})

test('KH-02: hủy lịch phải xác nhận; lịch trung tâm hủy thì nêu lý do', async () => {
  const goi = giaLap({
    ...khach,
    [DS_HEN]: () =>
      trang(LICH_HEN, {
        ...LICH_HEN,
        maChiTietDkTiem: 'c2',
        tenBenhNhan: 'Bé Hai',
        trangThai: 'DA_HUY',
        trungTamHuy: true,
        lyDoHuy: 'Mưa bão',
        huyDuoc: false,
      }),
    [HUY]: () => ok({ ...LICH_HEN, trangThai: 'DA_HUY', huyDuoc: false }),
  })
  mo('/lich-hen')
  expect(await screen.findByText(/Trung tâm đã hủy đợt tiêm này. Lý do: Mưa bão/)).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: /của Bé Hai/ })).toBeNull()
  bam('Hủy lịch tiêm của Bé Một ngày 06/05/2027')
  expect(goi.some((g) => g.khoa === HUY)).toBe(false)
  fireEvent.click(within(screen.getByRole('alertdialog')).getByRole('button', { name: 'Hủy lịch tiêm' }))
  expect(await screen.findByText('Đã hủy lịch tiêm của Bé Một')).toBeInTheDocument()
  expect(goi.find((g) => g.khoa === HUY)?.noiDung).toEqual({ trangThai: 'DA_HUY' })
})

test.each(['/dat-lich', '/dat-lich/d1', '/lich-hen'])('KH-02: nhân viên không mở được %s', async (duongDan) => {
  giaLap({ ...khach, [LAM_MOI]: () => phien(nguoi(['Y_TE'])) })
  mo(duongDan)
  expect(await screen.findByText('Bạn không có quyền xem trang này.')).toBeInTheDocument()
})
