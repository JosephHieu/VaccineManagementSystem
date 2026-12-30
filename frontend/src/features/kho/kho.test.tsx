import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import type { VaiTro } from '@/lib/vaiTro'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, TRANG_RONG, type XuLy } from '@/test/giaLap'

// Số bịa để thử, không phải số liệu y tế
const NCC = { maNhaCungCap: 'n1', tenNhaCungCap: 'NCC Một', sdt: null, email: null, diaChi: null, phienBan: 2 }
const VAC_XIN = { maVacXin: 'v1', maHienThi: 'VX-0001', tenVacXin: 'Vắc xin A', hamLuong: null }
const LO = {
  maLo: 'lo1',
  maVacXin: 'v1',
  maHienThi: 'VX-0001',
  tenVacXin: 'Vắc xin A',
  maNhaCungCap: 'n1',
  tenNhaCungCap: 'NCC Một',
  soLo: 'L-1',
  soLuongNhap: 5000,
  soLuong: 5000,
  hanSuDung: '2027-05-06',
  ngayNhan: '2026-05-06',
  giayPhep: 'GP-1',
  nuocSanXuat: 'Nước Một',
  giaNhap: 77000,
  tinhTrang: 'CON_HAN',
  soNgayCon: 300,
  phienBan: 4,
}
const TON = {
  ...VAC_XIN,
  loaiVacXin: { maLoaiVacXin: 'l1', tenLoaiVacXin: 'Loại Một' },
  phongNguaBenh: 'bệnh thử',
  tuoiToiThieuThang: 2,
  tuoiToiDaThang: null,
  doTuoiTiemChung: null,
  trangThai: true,
  tongConHan: 0,
  cacLo: [] as object[],
}
const trang = (...items: unknown[]) => ok({ items, page: 0, size: 100, totalItems: items.length, totalPages: 1 })
const la =
  (...vaiTro: VaiTro[]): XuLy =>
  () =>
    phien(nguoi(vaiTro))

const DS_LO = 'GET /api/v1/lo-vac-xin'
const NHAP = 'POST /api/v1/lo-vac-xin'
const SUA = 'PUT /api/v1/lo-vac-xin/lo1'
const XEM = 'GET /api/v1/lo-vac-xin/lo1'
const LICH_SU = 'GET /api/v1/lo-vac-xin/lo1/dieu-chinh'
const DIEU_CHINH = 'POST /api/v1/lo-vac-xin/lo1/dieu-chinh'
const kho = {
  [LAM_MOI]: la('KHO'),
  'GET /api/v1/nha-cung-cap': () => trang(NCC),
  'GET /api/v1/vac-xin': () => trang(VAC_XIN),
  'GET /api/v1/nuoc-san-xuat': () => trang('Nước Một'),
  [XEM]: () => ok(LO),
  [LICH_SU]: () => ok(TRANG_RONG),
}

test.each(['/kho', '/kho/nhap-lo', '/kho/lo/lo1', '/kho/nha-cung-cap', '/kho/lo/lo1/xuat', '/kho/phieu-xuat'])(
  'KHO-01 đến KHO-03: khách hàng không mở được %s',
  async (duongDan) => {
    giaLap({ [LAM_MOI]: la('KHACH_HANG') })
    mo(duongDan)
    expect(await screen.findByRole('alert')).toHaveTextContent('không có quyền')
  },
)

test('KHO-01: tài khoản kho vào thẳng trang tồn kho; phiếu cảnh báo không theo bộ lọc', async () => {
  const lanGoi = giaLap({
    ...kho,
    [DS_LO]: ({ url }) =>
      url.searchParams.get('tinhTrang') === 'HET_HAN'
        ? trang({ ...LO, soLo: 'CU', tinhTrang: 'HET_HAN', soNgayCon: -3 })
        : ok(TRANG_RONG),
    'GET /api/v1/ton-kho': () => trang({ ...TON, cacLo: [{ ...LO, soLuong: 0, tinhTrang: 'HET_HANG' }] }),
  })
  mo('/')
  expect(await screen.findByRole('heading', { name: 'Hết hạn, cần hủy' })).toBeInTheDocument()
  expect(screen.getByText('Quá hạn 3 ngày')).toBeInTheDocument()
  expect(screen.queryByRole('heading', { name: /Sắp hết hạn/ })).not.toBeInTheDocument()
  expect(await screen.findByText('hết hàng')).toBeInTheDocument()
  expect(screen.getByText('Hết hàng')).toBeInTheDocument()

  nhap(/Tiêm được ở tuổi/, 'x')
  fireEvent.blur(screen.getByLabelText(/Tiêm được ở tuổi/))
  expect(await screen.findByText('Nhập số tháng')).toBeInTheDocument()
  nhap(/Tiêm được ở tuổi/, '18')
  fireEvent.blur(screen.getByLabelText(/Tiêm được ở tuổi/))
  await waitFor(() =>
    expect(lanGoi.findLast((l) => l.khoa === 'GET /api/v1/ton-kho')?.url.searchParams.get('tuoiThang')).toBe('18'),
  )
  nhap(/Nơi sản xuất/, 'Nước Một')
  await waitFor(() =>
    expect(lanGoi.findLast((l) => l.khoa === 'GET /api/v1/ton-kho')?.url.search).toContain('nuocSanXuat='),
  )
  expect(lanGoi.filter((l) => l.khoa === DS_LO)).toHaveLength(2)
  expect(screen.getByRole('heading', { name: 'Hết hạn, cần hủy' })).toBeInTheDocument()
})

test('KHO-01: không tải được phiếu cảnh báo thì báo lỗi, không im lặng', async () => {
  giaLap({ ...kho, [DS_LO]: () => loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi') })
  mo('/kho')
  expect(await screen.findAllByRole('button', { name: 'Thử lại' })).toHaveLength(2)
})

test('KHO-02: nhập lô, báo lỗi từng ô, giữ dữ liệu khi bị từ chối', async () => {
  const guiLo = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(400, 'LO_DA_HET_HAN', 'Đã hết hạn', [{ field: 'hanSuDung', message: 'Lô đã hết hạn' }]))
    .mockReturnValueOnce(ok(LO, 201))
  const lanGoi = giaLap({ ...kho, [NHAP]: guiLo })
  mo('/kho/nhap-lo')
  await screen.findByLabelText(/Số lượng/)
  bam('Nhập lô')
  await waitFor(() => expect(screen.getByLabelText(/^Vắc xin/)).toHaveAccessibleDescription('Chọn vắc xin'))
  expect(screen.getByLabelText(/Nhà cung cấp/)).toHaveAccessibleDescription('Chọn nhà cung cấp')
  expect(screen.getAllByText('Không được để trống')).toHaveLength(7)

  nhap(/^Vắc xin/, 'v1')
  nhap(/Nhà cung cấp/, 'n1')
  nhap(/Số lượng/, '0')
  nhap(/Số lô/, ' L-1 ')
  nhap(/Ngày nhận/, '06052026')
  nhap(/Hạn sử dụng/, '31/02/2027')
  nhap(/Số giấy phép/, 'GP-1')
  nhap(/Nước sản xuất/, 'Nước Một')
  nhap(/Giá nhập/, '77.000')
  bam('Nhập lô')
  await waitFor(() => expect(screen.getByLabelText(/Số lượng/)).toHaveAccessibleDescription(/từ 1 đến/))
  expect(screen.getByLabelText(/Hạn sử dụng/)).toHaveAccessibleDescription(/ngày\/tháng\/năm/)
  nhap(/Hạn sử dụng/, '5/5/2026')
  nhap(/Số lượng/, '5.000')
  bam('Nhập lô')
  await waitFor(() => expect(screen.getByLabelText(/Hạn sử dụng/)).toHaveAccessibleDescription(/trước ngày nhận/))
  expect(guiLo).not.toHaveBeenCalled()

  nhap(/Hạn sử dụng/, '6/5/2027')
  bam('Nhập lô')
  await waitFor(() => expect(screen.getByLabelText(/Hạn sử dụng/)).toHaveAccessibleDescription('Lô đã hết hạn'))
  expect(screen.getByLabelText(/Số lượng/)).toHaveValue('5.000')
  bam('Nhập lô')
  expect(await screen.findByText('Đã nhập lô L-1')).toBeInTheDocument()
  expect(await screen.findByRole('heading', { name: 'Tồn kho' })).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === NHAP)?.noiDung).toEqual({
    maVacXin: 'v1',
    maNhaCungCap: 'n1',
    soLuong: 5000,
    soLo: 'L-1',
    ngayNhan: '2026-05-06',
    hanSuDung: '2027-05-06',
    giayPhep: 'GP-1',
    nuocSanXuat: 'Nước Một',
    giaNhap: 77000,
  })
})

test('KHO-02: chưa có nhà cung cấp thì chỉ đến trang nhà cung cấp', async () => {
  giaLap({ ...kho, 'GET /api/v1/nha-cung-cap': () => ok(TRANG_RONG) })
  mo('/kho/nhap-lo')
  expect(await screen.findByRole('link', { name: 'Đến trang nhà cung cấp' })).toHaveAttribute('href', '/kho/nha-cung-cap')
})

test('KHO-02: form sửa lô không có ô số lượng; điều chỉnh xong vẫn giữ dữ liệu đang sửa', async () => {
  let soLuong = 5000
  let phienBan = 4
  const lanGoi = giaLap({
    ...kho,
    [XEM]: () => ok({ ...LO, soLuong, phienBan }),
    [DIEU_CHINH]: () => {
      soLuong = 500
      // Người khác vừa sửa thông tin lô trong lúc này
      phienBan = 5
      return ok({ ...LO, soLuong }, 201)
    },
    [SUA]: () => loi(409, 'DU_LIEU_DA_THAY_DOI', 'Vừa được người khác sửa'),
  })
  mo('/kho/lo/lo1')
  nhap(await screen.findByLabelText(/Số giấy phép/).then(() => /Số giấy phép/), 'GP đang gõ')
  expect(screen.queryByLabelText(/Số lượng/)).not.toBeInTheDocument()

  bam('Điều chỉnh số lượng')
  const hop = within(await screen.findByRole('dialog'))
  fireEvent.click(hop.getByRole('button', { name: 'Điều chỉnh' }))
  expect(await hop.findAllByText('Không được để trống')).toHaveLength(2)
  nhap(/Số liều thực tế/, '500')
  nhap(/Lý do/, 'Gõ nhầm')
  fireEvent.click(hop.getByRole('button', { name: 'Điều chỉnh' }))
  expect(await screen.findByText('Đã điều chỉnh lô L-1 còn 500 liều')).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === DIEU_CHINH)?.noiDung).toEqual({
    soLuongHienTai: 5000,
    soLuongMoi: 500,
    lyDo: 'Gõ nhầm',
  })
  expect(await screen.findByText('500')).toBeInTheDocument()

  expect(screen.getByLabelText(/Số giấy phép/)).toHaveValue('GP đang gõ')
  bam('Lưu')
  expect(await screen.findByRole('alert')).toHaveTextContent('Vừa được người khác sửa')
  const gui = lanGoi.findLast((l) => l.khoa === SUA)?.noiDung
  expect(gui).toMatchObject({ giayPhep: 'GP đang gõ', hanSuDung: '2027-05-06', giaNhap: 77000, phienBan: 4 })
  expect(gui).not.toHaveProperty('soLuong')
})

test('KHO-02: tồn vừa đổi ở nơi khác thì hộp điều chỉnh hiện số mới', async () => {
  let soLuong = 5000
  giaLap({
    ...kho,
    [XEM]: () => ok({ ...LO, soLuong }),
    [DIEU_CHINH]: () => {
      soLuong = 4999
      return loi(409, 'DU_LIEU_DA_THAY_DOI', 'Tải lại trang')
    },
  })
  mo('/kho/lo/lo1')
  fireEvent.click(await screen.findByRole('button', { name: 'Điều chỉnh số lượng' }))
  nhap(/Số liều thực tế/, '500')
  nhap(/Lý do/, 'Gõ nhầm')
  const hop = within(screen.getByRole('dialog'))
  fireEvent.click(hop.getByRole('button', { name: 'Điều chỉnh' }))
  expect(await hop.findByRole('alert')).toHaveTextContent('vừa thay đổi ở nơi khác')
  expect(await hop.findByText('4.999 liều')).toBeInTheDocument()
  expect(screen.getByLabelText(/Số liều thực tế/)).toHaveValue('500')
})

test('KHO-02: thêm và sửa nhà cung cấp', async () => {
  const lanGoi = giaLap({
    ...kho,
    'POST /api/v1/nha-cung-cap': () =>
      loi(409, 'TEN_NHA_CUNG_CAP_DA_DUNG', 'Trùng', [{ field: 'tenNhaCungCap', message: 'Đã có tên này' }]),
    'PUT /api/v1/nha-cung-cap/n1': () => ok({ ...NCC, sdt: '0000 000 001' }),
  })
  mo('/kho/nha-cung-cap')
  await screen.findByText('NCC Một')
  bam('Thêm nhà cung cấp')
  const hop = within(await screen.findByRole('dialog'))
  nhap(/Tên nhà cung cấp/, 'NCC Một')
  nhap(/Email/, 'sai')
  fireEvent.click(hop.getByRole('button', { name: 'Thêm nhà cung cấp' }))
  expect(await screen.findByText('Email chưa đúng')).toBeInTheDocument()
  nhap(/Email/, '')
  fireEvent.click(hop.getByRole('button', { name: 'Thêm nhà cung cấp' }))
  expect(await screen.findByText('Đã có tên này')).toBeInTheDocument()
  bam('Hủy')

  bam('Sửa NCC Một')
  nhap(await screen.findByLabelText(/Số điện thoại/).then(() => /Số điện thoại/), '0000 000 001')
  bam('Lưu')
  expect(await screen.findByText('Đã lưu nhà cung cấp NCC Một')).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa.startsWith('PUT'))?.noiDung).toEqual({
    tenNhaCungCap: 'NCC Một',
    sdt: '0000 000 001',
    email: '',
    diaChi: '',
    phienBan: 2,
  })
})

test('KHO-02: người khác vừa sửa nhà cung cấp thì giữ dữ liệu đang gõ, mở lại thấy bản mới', async () => {
  let ncc = NCC
  const lanGoi = giaLap({
    ...kho,
    'GET /api/v1/nha-cung-cap': () => trang(ncc),
    'PUT /api/v1/nha-cung-cap/n1': () => {
      ncc = { ...NCC, tenNhaCungCap: 'NCC Mới', phienBan: 3 }
      return loi(409, 'DU_LIEU_DA_THAY_DOI', 'Vừa được người khác sửa')
    },
  })
  mo('/kho/nha-cung-cap')
  fireEvent.click(await screen.findByRole('button', { name: 'Sửa NCC Một' }))
  await screen.findByLabelText(/Địa chỉ/)
  nhap(/Địa chỉ/, 'Đang gõ')
  bam('Lưu')
  expect(await screen.findByText('Vừa được người khác sửa')).toBeInTheDocument()
  expect(await screen.findByText('NCC Mới')).toBeInTheDocument()
  expect(screen.getByLabelText(/Địa chỉ/)).toHaveValue('Đang gõ')

  bam('Hủy')
  fireEvent.click(await screen.findByRole('button', { name: 'Sửa NCC Mới' }))
  expect(await screen.findByLabelText(/Tên nhà cung cấp/)).toHaveValue('NCC Mới')
  bam('Lưu')
  await waitFor(() => expect(lanGoi.findLast((l) => l.khoa.startsWith('PUT'))?.noiDung).toMatchObject({ phienBan: 3 }))
})
