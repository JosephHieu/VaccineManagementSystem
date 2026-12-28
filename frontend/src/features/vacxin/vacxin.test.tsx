import { fireEvent, screen, waitFor, within } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import type { VaiTro } from '@/lib/vaiTro'
import { bam, giaLap, LAM_MOI, loi, mo, nguoi, nhap, ok, phien, TRANG_RONG, type XuLy } from '@/test/giaLap'

// Số bịa để thử, không phải số liệu y tế
const LOAI = { maLoaiVacXin: 'l1', tenLoaiVacXin: 'Loại Một' }
const VAC_XIN = {
  maVacXin: 'v1',
  maHienThi: 'VX-0001',
  tenVacXin: 'Vắc xin A',
  loaiVacXin: LOAI,
  phongNguaBenh: 'bệnh thử',
  hamLuong: null,
  tuoiToiThieuThang: 2,
  tuoiToiDaThang: 60,
  doTuoiTiemChung: null,
  dieuKienBaoQuan: null,
  donGia: 150000,
  trangThai: true,
}
const trang = (...items: object[]) => ok({ items, page: 0, size: 20, totalItems: items.length, totalPages: 1 })
const la =
  (...vaiTro: VaiTro[]): XuLy =>
  () =>
    phien(nguoi(vaiTro))

const DS_LOAI = 'GET /api/v1/loai-vac-xin'
const DS_QUAN_LY = 'GET /api/v1/quan-ly/vac-xin'
const TRA_CUU = 'GET /api/v1/vac-xin'
const THEM = 'POST /api/v1/quan-ly/vac-xin'
const SUA = 'PUT /api/v1/quan-ly/vac-xin/v1'

const taiChinh = { [LAM_MOI]: la('TAI_CHINH'), [DS_LOAI]: () => trang(LOAI), [DS_QUAN_LY]: () => trang(VAC_XIN) }

test.each(['/tai-chinh/vac-xin', '/tai-chinh/vac-xin/moi', '/tai-chinh/vac-xin/loai', '/tai-chinh/vac-xin/v1'])(
  'TC-01: khách hàng không mở được %s',
  async (duongDan) => {
    giaLap({ [LAM_MOI]: la('KHACH_HANG') })
    mo(duongDan)
    expect(await screen.findByRole('alert')).toHaveTextContent('không có quyền')
  },
)

test.each<[VaiTro, string[]]>([
  ['TAI_CHINH', ['Vắc xin']],
  ['ADMIN', ['Tài khoản', 'Vắc xin']],
  ['HO_TRO', ['Khách hàng', 'Tra cứu vắc xin']],
  ['Y_TE', ['Tra cứu vắc xin']],
  ['KHACH_HANG', ['Tra cứu vắc xin']],
  ['KHO', []],
])('menu của %s', async (vaiTro, cacMuc) => {
  giaLap({ [LAM_MOI]: la(vaiTro) })
  mo('/trang-chu')
  const menu = within(await screen.findByRole('navigation', { name: 'Chức năng' }))
  expect(menu.getAllByRole('link').map((l) => l.textContent)).toEqual([...cacMuc, 'Đổi mật khẩu'])
})

test('TC-01: thêm vắc xin, báo lỗi từng ô, giữ dữ liệu khi trùng, rồi về danh mục', async () => {
  const them = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(409, 'VAC_XIN_DA_CO', 'Đã có', [{ field: 'tenVacXin', message: 'Đã có vắc xin này' }]))
    .mockReturnValueOnce(ok({ ...VAC_XIN, maHienThi: 'VX-0012' }, 201))
  const lanGoi = giaLap({ ...taiChinh, [THEM]: them })
  mo('/tai-chinh/vac-xin/moi')
  await screen.findByLabelText(/Tên vắc xin/)
  bam('Thêm vắc xin')
  expect(await screen.findByText('Chọn loại vắc xin')).toBeInTheDocument()
  expect(screen.getAllByText('Không được để trống')).toHaveLength(4)

  nhap(/Tên vắc xin/, ' Vắc xin A ')
  nhap(/Loại vắc xin/, 'l1')
  nhap(/Bệnh phòng ngừa/, 'bệnh thử')
  nhap(/Giá một liều/, '1.5')
  nhap(/Tối thiểu/, '7')
  nhap(/Tối đa/, '6')
  bam('Thêm vắc xin')
  await waitFor(() => expect(screen.getByLabelText(/Giá một liều/)).toHaveAccessibleDescription(/số đồng nguyên/))
  nhap(/Giá một liều/, '1.500.000')
  bam('Thêm vắc xin')
  await waitFor(() => expect(screen.getByLabelText(/Tối đa/)).toHaveAccessibleDescription(/không được nhỏ hơn/))
  expect(them).not.toHaveBeenCalled()

  nhap(/Tối đa/, '')
  bam('Thêm vắc xin')
  await waitFor(() => expect(screen.getByLabelText(/Tên vắc xin/)).toHaveAccessibleDescription('Đã có vắc xin này'))
  expect(screen.getByLabelText(/Giá một liều/)).toHaveValue('1.500.000')
  bam('Thêm vắc xin')
  expect(await screen.findByText('Đã thêm vắc xin VX-0012')).toBeInTheDocument()
  expect(await screen.findByRole('heading', { name: 'Vắc xin' })).toBeInTheDocument()
  expect(lanGoi.findLast((l) => l.khoa === THEM)?.noiDung).toEqual({
    tenVacXin: 'Vắc xin A',
    maLoaiVacXin: 'l1',
    phongNguaBenh: 'bệnh thử',
    hamLuong: '',
    tuoiToiThieuThang: 7,
    tuoiToiDaThang: null,
    doTuoiTiemChung: '',
    dieuKienBaoQuan: '',
    donGia: 1500000,
  })
})

test('TC-01: chưa có loại thì chỉ đến trang loại', async () => {
  giaLap({ ...taiChinh, [DS_LOAI]: () => ok({ ...TRANG_RONG, size: 100 }) })
  mo('/tai-chinh/vac-xin/moi')
  expect(await screen.findByRole('heading', { name: 'Chưa có loại vắc xin nào' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Đến trang loại vắc xin' })).toHaveAttribute('href', '/tai-chinh/vac-xin/loai')
})

test('TC-01: ô chọn loại tải đủ mọi trang', async () => {
  giaLap({
    ...taiChinh,
    [DS_LOAI]: ({ url }) => {
      const page = Number(url.searchParams.get('page'))
      return ok({
        items: [{ maLoaiVacXin: `l${page}`, tenLoaiVacXin: `Loại trang ${page}` }],
        page,
        size: 100,
        totalItems: 101,
        totalPages: 2,
      })
    },
  })
  mo('/tai-chinh/vac-xin/moi')
  expect(await screen.findByRole('option', { name: 'Loại trang 1' })).toBeInTheDocument()
  expect(screen.getByRole('option', { name: 'Loại trang 0' })).toBeInTheDocument()
})

test('TC-01: sửa giá, các ô khác giữ nguyên', async () => {
  const lanGoi = giaLap({
    ...taiChinh,
    'GET /api/v1/quan-ly/vac-xin/v1': () => ok(VAC_XIN),
    [SUA]: () => ok(VAC_XIN),
  })
  mo('/tai-chinh/vac-xin/v1')
  expect(await screen.findByLabelText(/Giá một liều/)).toHaveValue('150.000')
  expect(screen.getByText('Mã VX-0001')).toBeInTheDocument()
  nhap(/Giá một liều/, '0')
  bam('Lưu')
  expect(await screen.findByText('Đã lưu vắc xin VX-0001')).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === SUA)?.noiDung).toMatchObject({
    tenVacXin: 'Vắc xin A',
    maLoaiVacXin: 'l1',
    tuoiToiThieuThang: 2,
    tuoiToiDaThang: 60,
    donGia: 0,
  })
})

test('TC-01: ngừng sử dụng phải xác nhận, sử dụng lại thì không', async () => {
  const DOI = 'PUT /api/v1/quan-ly/vac-xin/v1/trang-thai'
  let trangThai = true
  const lanGoi = giaLap({
    ...taiChinh,
    [DS_QUAN_LY]: () => trang({ ...VAC_XIN, trangThai }),
    [DOI]: ({ noiDung }) => {
      trangThai = (noiDung as { trangThai: boolean }).trangThai
      return ok({ ...VAC_XIN, trangThai })
    },
  })
  mo('/tai-chinh/vac-xin')
  await screen.findByText('Vắc xin A')
  bam('Ngừng sử dụng')
  const hop = await screen.findByRole('alertdialog')
  expect(lanGoi.some((l) => l.khoa === DOI)).toBe(false)
  fireEvent.click(within(hop).getByRole('button', { name: 'Ngừng sử dụng' }))
  expect(await screen.findByText('Đã ngừng sử dụng Vắc xin A')).toBeInTheDocument()
  await screen.findByRole('button', { name: 'Sử dụng lại' })
  bam('Sử dụng lại')
  expect(await screen.findByRole('button', { name: 'Ngừng sử dụng' })).toBeInTheDocument()
  expect(trangThai).toBe(true)
})

test('TC-01: bộ lọc nằm trên URL, đổi bộ lọc thì về trang đầu, lỗi thì thử lại được', async () => {
  const ds = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(500, 'INTERNAL_ERROR', 'Hệ thống gặp lỗi'))
    .mockImplementation(() => trang(VAC_XIN))
  const lanGoi = giaLap({ ...taiChinh, [DS_QUAN_LY]: ds })
  const cuoi = () => lanGoi.findLast((l) => l.khoa === DS_QUAN_LY)?.url.search
  mo('/tai-chinh/vac-xin?tuKhoa=a&maLoai=l1&page=2')
  expect(await screen.findByRole('alert')).toHaveTextContent('r-500')
  bam('Thử lại')
  await screen.findByText('Vắc xin A')
  expect(cuoi()).toBe('?tuKhoa=a&maLoai=l1&page=2')
  expect(screen.getByLabelText('Loại')).toHaveValue('l1')
  nhap(/Trạng thái/, 'false')
  await waitFor(() => expect(cuoi()).toBe('?tuKhoa=a&maLoai=l1&trangThai=false&page=0'))
})

test('TC-01: thêm loại, trùng tên thì báo trong hộp thoại', async () => {
  const them = vi
    .fn<XuLy>()
    .mockReturnValueOnce(
      loi(409, 'TEN_LOAI_VAC_XIN_DA_DUNG', 'Đã có', [{ field: 'tenLoaiVacXin', message: 'Đã có loại này' }]),
    )
    .mockReturnValueOnce(ok({ maLoaiVacXin: 'l2', tenLoaiVacXin: 'Loại Hai' }, 201))
  giaLap({ ...taiChinh, 'POST /api/v1/loai-vac-xin': them })
  mo('/tai-chinh/vac-xin/loai')
  await screen.findByText('Loại Một')
  bam('Thêm loại')
  const hop = within(await screen.findByRole('dialog', { name: 'Thêm loại vắc xin' }))
  nhap(/Tên loại/, 'Loại Hai')
  fireEvent.click(hop.getByRole('button', { name: 'Thêm loại' }))
  await waitFor(() => expect(screen.getByLabelText(/Tên loại/)).toHaveAccessibleDescription('Đã có loại này'))
  fireEvent.click(hop.getByRole('button', { name: 'Thêm loại' }))
  expect(await screen.findByText('Đã thêm loại Loại Hai')).toBeInTheDocument()
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
})

test('TC-01: đổi tên loại', async () => {
  const DOI = 'PUT /api/v1/loai-vac-xin/l1'
  const lanGoi = giaLap({ ...taiChinh, [DOI]: () => ok({ ...LOAI, tenLoaiVacXin: 'Tên Mới' }) })
  mo('/tai-chinh/vac-xin/loai')
  await screen.findByText('Loại Một')
  bam('Đổi tên')
  expect(await screen.findByLabelText(/Tên loại/)).toHaveValue('Loại Một')
  nhap(/Tên loại/, 'Tên Mới')
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Đổi tên' }))
  expect(await screen.findByText('Đã đổi tên thành Tên Mới')).toBeInTheDocument()
  expect(lanGoi.find((l) => l.khoa === DOI)?.noiDung).toEqual({ tenLoaiVacXin: 'Tên Mới' })
})

test('TC-01: xóa loại phải xác nhận; còn vắc xin thì hiện lý do', async () => {
  const XOA = 'DELETE /api/v1/loai-vac-xin/l1'
  const xoa = vi
    .fn<XuLy>()
    .mockReturnValueOnce(loi(409, 'LOAI_VAC_XIN_DANG_DUNG', 'Loại này đang có vắc xin'))
    .mockReturnValueOnce(new Response(null, { status: 204 }))
  giaLap({ ...taiChinh, [XOA]: xoa })
  mo('/tai-chinh/vac-xin/loai')
  await screen.findByText('Loại Một')
  bam('Xóa')
  await screen.findByRole('alertdialog')
  expect(xoa).not.toHaveBeenCalled()
  bam('Xóa loại')
  expect(await screen.findByRole('alert')).toHaveTextContent('đang có vắc xin')
  bam('Xóa')
  await screen.findByRole('alertdialog')
  bam('Xóa loại')
  expect(await screen.findByText('Đã xóa loại Loại Một')).toBeInTheDocument()
})

test('KH-01: khách tìm vắc xin và thấy giá, độ tuổi', async () => {
  const lanGoi = giaLap({
    [LAM_MOI]: la('KHACH_HANG'),
    [DS_LOAI]: () => trang(LOAI),
    [TRA_CUU]: () => trang(VAC_XIN, { ...VAC_XIN, maVacXin: 'v2', tenVacXin: 'B', donGia: 0, doTuoiTiemChung: 'Chữ riêng' }),
  })
  mo('/vac-xin')
  expect(await screen.findByText('Vắc xin A')).toBeInTheDocument()
  expect(screen.getByText(/150\.000/)).toBeInTheDocument()
  expect(screen.getByText('Miễn phí')).toBeInTheDocument()
  expect(screen.getByText('Từ 2 tháng đến tròn 5 tuổi')).toBeInTheDocument()
  expect(screen.getByText('Chữ riêng')).toBeInTheDocument()
  nhap(/Tìm theo/, ' soi ')
  bam('Tìm')
  await waitFor(() => expect(lanGoi.at(-1)?.url.search).toBe('?tuKhoa=soi&page=0'))
})

test('KH-01: không khớp thì xóa được bộ lọc; danh mục trống thì nói rõ', async () => {
  giaLap({ [LAM_MOI]: la('KHACH_HANG'), [DS_LOAI]: () => trang(LOAI), [TRA_CUU]: () => ok(TRANG_RONG) })
  mo('/vac-xin?tuKhoa=zzz')
  expect(await screen.findByRole('heading', { name: 'Không có vắc xin nào khớp' })).toBeInTheDocument()
  bam('Xóa bộ lọc')
  expect(await screen.findByRole('heading', { name: 'Chưa có vắc xin nào' })).toBeInTheDocument()
  expect(screen.getByLabelText(/Tìm theo/)).toHaveValue('')
})
