import { cleanup, fireEvent, screen, waitFor, within } from '@testing-library/react'
import { beforeEach, expect, test } from 'vitest'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien } from '@/test/giaLap'

// Số bịa để thử, không phải số liệu y tế
const LO = {
  maLo: 'lo1',
  maVacXin: 'v1',
  maHienThi: 'VX-0001',
  tenVacXin: 'Vắc xin A',
  maNhaCungCap: 'n1',
  tenNhaCungCap: 'NCC Một',
  soLo: 'L-1',
  soLuongNhap: 100,
  soLuong: 100,
  hanSuDung: '2027-05-06',
  ngayNhan: '2026-05-06',
  giayPhep: 'GP-1',
  nuocSanXuat: 'Nước Một',
  giaNhap: 77000,
  tinhTrang: 'CON_HAN',
  soNgayCon: 300,
  phienBan: 4,
}
const XEM = 'GET /api/v1/lo-vac-xin/lo1'
const XUAT = 'POST /api/v1/phieu-xuat'
const DS_XUAT = 'GET /api/v1/phieu-xuat'
const kho = { [LAM_MOI]: () => phien(nguoi(['KHO'])), [XEM]: () => ok(LO) }
const xong = ok.bind(null, { maPhieuXuat: 'p1', soPhieu: 'PX-0007', maLo: 'lo1', soLo: 'L-1', soLuong: 80, soLuongCon: 20 })

const THEO_YEU_CAU = 'GET /api/v1/phieu-xuat/theo-yeu-cau/*'

beforeEach(() => sessionStorage.clear())

async function moForm() {
  mo('/kho/lo/lo1/xuat')
  await screen.findByLabelText(/Lý do/)
}

async function dongY(nut: string) {
  fireEvent.click(within(await screen.findByRole('alertdialog')).getByRole('button', { name: nut }))
}

test('KHO-03: ô bắt buộc đổi theo lý do; trả thì nơi nhận là nhà cung cấp của lô', async () => {
  giaLap(kho)
  await moForm()
  bam('Xuất lô')
  await waitFor(() => expect(screen.getByLabelText(/Lý do/)).toHaveAccessibleDescription('Chọn lý do'))
  expect(screen.getByLabelText(/Số lượng/)).toHaveAccessibleDescription('Không được để trống')

  nhap(/Lý do/, 'CHUYEN_DI')
  bam('Xuất lô')
  await waitFor(() => expect(screen.getByLabelText(/Nơi nhận/)).toHaveAccessibleDescription('Không được để trống'))
  expect(screen.getByLabelText(/Ghi chú/)).not.toBeRequired()

  nhap(/Lý do/, 'HUY')
  bam('Xuất lô')
  await waitFor(() => expect(screen.getByLabelText(/Ghi chú/)).toHaveAccessibleDescription('Không được để trống'))
  expect(screen.getByLabelText(/Nơi nhận/)).not.toBeRequired()

  nhap(/Lý do/, 'TRA_NHA_CUNG_CAP')
  expect(screen.getByLabelText(/Nơi nhận/)).toHaveValue('NCC Một')
  expect(screen.getByLabelText(/Nơi nhận/)).toHaveAttribute('readonly')
})

test('KHO-03: chỉ gọi API sau khi xác nhận', async () => {
  const lanGoi = giaLap({ ...kho, [XUAT]: () => xong(201) })
  await moForm()
  nhap(/Lý do/, 'CHUYEN_DI')
  nhap(/Số lượng/, '80')
  nhap(/Nơi nhận/, ' Trạm Hai ')
  bam('Xuất lô')
  const hop = await screen.findByRole('alertdialog')
  expect(hop).toHaveTextContent('Chuyển 80 liều lô L-1 đến Trạm Hai. Kho sẽ còn 20 liều')
  await dongY('Không')
  await waitFor(() => expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument())
  expect(lanGoi.some((l) => l.khoa === XUAT)).toBe(false)

  bam('Xuất lô')
  await dongY('Xuất 80 liều')
  expect(await screen.findByText('Đã xuất 80 liều lô L-1, phiếu PX-0007')).toBeInTheDocument()
  expect(await screen.findByRole('heading', { name: 'Tồn kho' })).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === XUAT)?.noiDung).toEqual({
    maYeuCau: expect.stringMatching(/^[0-9a-f-]{36}$/) as string,
    maLo: 'lo1',
    maNhaCungCap: 'n1',
    soLuong: 80,
    lyDo: 'CHUYEN_DI',
    noiNhan: 'Trạm Hai',
    ghiChu: '',
  })
})

test('KHO-03: lô hết hạn không có lựa chọn chuyển đi', async () => {
  giaLap({ ...kho, [XEM]: () => ok({ ...LO, tinhTrang: 'HET_HAN', soNgayCon: -3 }) })
  await moForm()
  expect(screen.queryByRole('option', { name: 'Chuyển đi' })).not.toBeInTheDocument()
  expect(screen.getByRole('option', { name: 'Hủy' })).toBeInTheDocument()
  expect(screen.getByText(/chỉ được hủy hoặc trả nhà cung cấp/)).toBeInTheDocument()
})

test('KHO-03: lô hết hàng thì không có form', async () => {
  giaLap({ ...kho, [XEM]: () => ok({ ...LO, soLuong: 0, tinhTrang: 'HET_HANG' }) })
  mo('/kho/lo/lo1/xuat')
  expect(await screen.findByText('Lô này không còn liều nào để xuất')).toBeInTheDocument()
  expect(screen.queryByLabelText(/Lý do/)).not.toBeInTheDocument()
})

test('QT-03: người khác vừa lấy bớt thì hiện số liều mới và giữ dữ liệu đã nhập', async () => {
  let soLuong = 100
  const lanGoi = giaLap({
    ...kho,
    [XEM]: () => ok({ ...LO, soLuong }),
    [XUAT]: () => {
      soLuong = 20
      return loi(409, 'KHONG_DU_TON', 'Không đủ', [{ field: 'soLuong', message: 'Lô này không còn đủ' }])
    },
  })
  await moForm()
  nhap(/Lý do/, 'HUY')
  nhap(/Số lượng/, '80')
  nhap(/Ghi chú/, 'Vỡ lọ')
  bam('Xuất lô')
  await dongY('Xuất 80 liều')
  expect(await screen.findByText('20')).toBeInTheDocument()
  expect(screen.getByLabelText(/Số lượng/)).toHaveAccessibleDescription('Lô này không còn đủ')
  expect(screen.getByLabelText(/Số lượng/)).toHaveValue('80')
  expect(screen.getByLabelText(/Ghi chú/)).toHaveValue('Vỡ lọ')

  bam('Xuất lô')
  await waitFor(() => expect(screen.getByLabelText(/Số lượng/)).toHaveAccessibleDescription('Lô chỉ còn 20 liều'))
  expect(lanGoi.filter((l) => l.khoa === XUAT)).toHaveLength(1)
})

/** Backend giả: ghi phiếu theo mã yêu cầu; `matMang` là số lần đầu ghi xong nhưng mất phản hồi. */
function mayChu(matMang: number) {
  let soLuong = 100
  const daLap = new Map<string, object>()
  const lanGoi = giaLap({
    ...kho,
    [XEM]: () => ok({ ...LO, soLuong, tinhTrang: soLuong ? 'CON_HAN' : 'HET_HANG' }),
    [XUAT]: ({ noiDung }) => {
      const y = noiDung as { maYeuCau: string; soLuong: number; lyDo: string; noiNhan: string; ghiChu: string }
      if (daLap.has(y.maYeuCau)) return loi(409, 'PHIEU_DA_LAP', 'Đã lập')
      soLuong -= y.soLuong
      const phieu = {
        ...{ maPhieuXuat: 'p1', soPhieu: `PX-000${daLap.size + 1}`, maLo: 'lo1', soLo: 'L-1', maHienThi: 'VX-0001' },
        ...{ tenVacXin: 'Vắc xin A', soLuong: y.soLuong, lyDo: y.lyDo, noiNhan: y.noiNhan || null },
        ...{ ghiChu: y.ghiChu || null, nguoiXuat: 'Người Thử', ngayXuat: '2026-12-30T03:00:00Z' },
      }
      daLap.set(y.maYeuCau, phieu)
      if (matMang-- > 0) return Promise.reject(new TypeError('mất mạng'))
      return ok({ ...phieu, soLuongCon: soLuong }, 201)
    },
    [THEO_YEU_CAU]: ({ url }) => {
      const phieu = daLap.get(url.pathname.split('/').at(-1) ?? '')
      return phieu ? ok(phieu) : loi(404, 'PHIEU_XUAT_KHONG_TON_TAI', 'Không có')
    },
  })
  return { lanGoi, daLap }
}

async function guiHuy(soLuong: string) {
  nhap(/Lý do/, 'HUY')
  nhap(/Số lượng/, soLuong)
  nhap(/Ghi chú/, 'Vỡ lọ')
  bam('Xuất lô')
  await dongY(`Xuất ${soLuong} liều`)
}

test('KHO-03: mất phản hồi thì báo chưa rõ kết quả; sửa số rồi gửi lại thì hiện phiếu đã ghi và chỗ khác', async () => {
  const { daLap } = mayChu(1)
  await moForm()
  await guiHuy('80')
  expect(await screen.findByText(/Chưa rõ phiếu đã được lập hay chưa/)).toBeInTheDocument()

  await guiHuy('50')
  const bao = await screen.findByRole('alert')
  await waitFor(() => expect(bao).toHaveTextContent('PX-0001'))
  expect(bao).toHaveTextContent('Hủy 80 liều')
  expect(bao).toHaveTextContent(/khác với nội dung bạn vừa gửi/)
  expect(bao).not.toHaveTextContent('không cần xuất lại')
  expect(screen.getByRole('link', { name: 'Xem lịch sử xuất' })).toHaveAttribute('href', '/kho/phieu-xuat')
  expect(screen.getByRole('button', { name: 'Xuất lô' })).toBeDisabled()
  // Tồn ở đầu trang phải là số sau khi trừ
  expect(await screen.findByText('20')).toBeInTheDocument()
  expect(daLap.size).toBe(1)
})

test('KHO-03: gửi lại đúng nội dung cũ thì không báo khác; lập phiếu khác được bằng mã mới', async () => {
  const { daLap } = mayChu(1)
  await moForm()
  await guiHuy('40')
  await screen.findByText(/Chưa rõ phiếu đã được lập hay chưa/)
  await guiHuy('40')
  await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Hủy 40 liều'))
  expect(screen.getByRole('alert')).not.toHaveTextContent(/khác với/)

  bam('Lập phiếu khác')
  await waitFor(() => expect(screen.queryByRole('alert')).not.toBeInTheDocument())
  await screen.findByText('60')
  await guiHuy('10')
  expect(await screen.findByText('Đã xuất 10 liều lô L-1, phiếu PX-0002')).toBeInTheDocument()
  expect(daLap.size).toBe(2)
})

test('KHO-03: mất phản hồi rồi mở lại trang thì báo phiếu đã lập, không xuất lần hai', async () => {
  const { daLap } = mayChu(1)
  await moForm()
  await guiHuy('40')
  await screen.findByText(/Chưa rõ phiếu đã được lập hay chưa/)

  cleanup()
  await moForm()
  await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Hủy 40 liều'))
  expect(screen.getByRole('button', { name: 'Xuất lô' })).toBeDisabled()
  expect(daLap.size).toBe(1)
})

test('KHO-03: xuất hết lô mà mất phản hồi thì gửi lại vẫn thấy phiếu đã lập', async () => {
  mayChu(1)
  await moForm()
  await guiHuy('100')
  await screen.findByText(/Chưa rõ phiếu đã được lập hay chưa/)
  await guiHuy('100')
  await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Hủy 100 liều'))
  expect(await screen.findByText('Hết hàng')).toBeInTheDocument()
  expect(screen.getByRole('alert')).toHaveTextContent('PX-0001')
})

test('KHO-03: người khác lấy hết trong lúc nhập thì vẫn giữ form và báo lỗi', async () => {
  let soLuong = 100
  giaLap({
    ...kho,
    [XEM]: () => ok({ ...LO, soLuong, tinhTrang: soLuong ? 'CON_HAN' : 'HET_HANG' }),
    [XUAT]: () => {
      soLuong = 0
      return loi(409, 'KHONG_DU_TON', 'Không đủ', [{ field: 'soLuong', message: 'Lô này không còn đủ' }])
    },
  })
  await moForm()
  await guiHuy('80')
  expect(await screen.findByText('Hết hàng')).toBeInTheDocument()
  expect(screen.getByLabelText(/Số lượng/)).toHaveAccessibleDescription('Lô này không còn đủ')
  expect(screen.getByLabelText(/Ghi chú/)).toHaveValue('Vỡ lọ')
})

test('KHO-03: nhà cung cấp của lô vừa đổi thì hiện tên mới để xem lại trước khi trả', async () => {
  let ncc = { maNhaCungCap: 'n1', tenNhaCungCap: 'NCC Một' }
  const lanGoi = giaLap({
    ...kho,
    [XEM]: () => ok({ ...LO, ...ncc }),
    [XUAT]: () => {
      ncc = { maNhaCungCap: 'n2', tenNhaCungCap: 'NCC Hai' }
      return loi(409, 'DU_LIEU_DA_THAY_DOI', 'Hãy tải lại trang')
    },
  })
  await moForm()
  nhap(/Lý do/, 'TRA_NHA_CUNG_CAP')
  nhap(/Số lượng/, '10')
  bam('Xuất lô')
  await dongY('Xuất 10 liều')
  await waitFor(() => expect(screen.getByLabelText(/Nơi nhận/)).toHaveValue('NCC Hai'))
  expect(screen.getByRole('alert')).toHaveTextContent('Nhà cung cấp của lô vừa được sửa')
  expect(lanGoi.findLast((l) => l.khoa === XUAT)?.noiDung).toMatchObject({ maNhaCungCap: 'n1' })
})

test('KHO-03: nơi nhận quá dài đã gõ không chặn ngầm khi chuyển sang trả nhà cung cấp', async () => {
  giaLap(kho)
  await moForm()
  nhap(/Lý do/, 'CHUYEN_DI')
  nhap(/Nơi nhận/, 'a'.repeat(256))
  nhap(/Số lượng/, '10')
  bam('Xuất lô')
  await waitFor(() => expect(screen.getByLabelText(/Nơi nhận/)).toHaveAccessibleDescription('Nội dung quá dài'))
  nhap(/Lý do/, 'TRA_NHA_CUNG_CAP')
  bam('Xuất lô')
  expect(await screen.findByRole('alertdialog')).toHaveTextContent('Trả 10 liều lô L-1 cho NCC Một')
})

test('KHO-03: lịch sử hiện đủ thông tin và lọc theo lý do', async () => {
  const phieu = {
    maPhieuXuat: 'p1',
    soPhieu: 'PX-0007',
    maLo: 'lo1',
    soLo: 'L-1',
    maHienThi: 'VX-0001',
    tenVacXin: 'Vắc xin A',
    soLuong: 80,
    lyDo: 'CHUYEN_DI',
    noiNhan: 'Trạm Hai',
    ghiChu: 'Theo công văn',
    nguoiXuat: 'Người Kho',
    ngayXuat: '2026-12-30T03:00:00Z',
  }
  const lanGoi = giaLap({
    ...kho,
    [DS_XUAT]: () => ok({ items: [phieu], page: 0, size: 20, totalItems: 1, totalPages: 1 }),
  })
  mo('/kho/phieu-xuat')
  const dong = (await screen.findByRole('heading', { name: 'Vắc xin A' })).closest('li')
  for (const chu of ['80', 'L-1', 'PX-0007', 'Chuyển đi', 'Trạm Hai', 'Theo công văn', 'Người Kho', '30/12/2026'])
    expect(dong).toHaveTextContent(chu)
  nhap(/Lý do/, 'HUY')
  await waitFor(() => expect(lanGoi.findLast((l) => l.khoa === DS_XUAT)?.url.searchParams.get('lyDo')).toBe('HUY'))
})
