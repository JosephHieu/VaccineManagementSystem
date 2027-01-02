import { expect, test, type Page } from '@playwright/test'

const CO_MAN_HINH = [
  { width: 375, height: 812 },
  { width: 768, height: 1024 },
  { width: 1024, height: 768 },
  { width: 1440, height: 900 },
]

const TAI_KHOAN = [
  ['kho01', 'Người Thử Kho', ['KHO'], true],
  ['ho.tro.va.tai.chinh', 'Người Thử Có Tên Rất Dài Để Xem Xuống Dòng', ['HO_TRO', 'TAI_CHINH', 'Y_TE'], true],
  ['khach01', 'Khách Thử', ['KHACH_HANG'], false],
].map(([tenDangNhap, hoTen, vaiTro, trangThai], i) => ({
  maTaiKhoan: `m${i}`,
  tenDangNhap,
  hoTen,
  vaiTro,
  trangThai,
  email: `${String(tenDangNhap)}@example.com`,
  cmnd: null,
  noiO: null,
  moTa: null,
  namSinh: null,
  sdt: null,
  ngayTao: '2026-01-01T00:00:00Z',
  phienBan: 0,
}))
const TAM = { maTaiKhoan: 'm1', tenDangNhap: 'kho01', matKhauTam: 'Tam23456' }

/** Số bịa để thử giao diện, không phải số liệu y tế. */
const LOAI = ['Loại mẫu 1', 'Loại mẫu có tên rất dài để xem xuống dòng thế nào'].map((tenLoaiVacXin, i) => ({
  maLoaiVacXin: `l${i}`,
  tenLoaiVacXin,
}))
const VAC_XIN = [
  ['Vắc xin mẫu A', 'bệnh mẫu', null, 1, 11, null, 111000, true],
  ['Vắc xin mẫu có tên rất dài để xem xuống dòng', 'bệnh mẫu một, bệnh mẫu hai, bệnh mẫu ba', '1 liều mẫu', 22, null, null, 12222000, true],
  ['Vắc xin mẫu C', 'bệnh mẫu', '3 liều mẫu', 0, 60, 'Độ tuổi mẫu ghi riêng', 0, false],
].map(([tenVacXin, phongNguaBenh, hamLuong, tu, den, doTuoiTiemChung, donGia, trangThai], i) => ({
  maVacXin: `v${i}`,
  maHienThi: `VX-000${i + 1}`,
  tenVacXin,
  loaiVacXin: LOAI[i % 2],
  phongNguaBenh,
  hamLuong,
  tuoiToiThieuThang: tu,
  tuoiToiDaThang: den,
  doTuoiTiemChung,
  dieuKienBaoQuan: null,
  donGia,
  trangThai,
  phienBan: 0,
}))

const NCC = [
  ['Nhà cung cấp mẫu 1', '0000 000 001', 'ncc1@example.com', 'Địa chỉ mẫu'],
  ['Nhà cung cấp mẫu có tên rất dài để xem xuống dòng thế nào', null, null, null],
].map(([tenNhaCungCap, sdt, email, diaChi], i) => ({ maNhaCungCap: `n${i}`, tenNhaCungCap, sdt, email, diaChi, phienBan: 0 }))
const LO = (
  [
    ['HET_HAN', -15, 12, '2026-12-14'],
    ['HET_HAN', -3, 5, '2026-12-26'],
    ['HET_HAN', -1, 12345, '2026-12-28'],
    ['SAP_HET_HAN', 0, 35, '2026-12-29'],
    ['CON_HAN', 400, 12480, '2028-02-02'],
    ['HET_HANG', 200, 0, '2027-07-17'],
  ] as const
).map(([tinhTrang, soNgayCon, soLuong, hanSuDung], i) => ({
  maLo: `lo${i}`,
  maVacXin: 'v0',
  maHienThi: 'VX-0001',
  tenVacXin: VAC_XIN[i % 2]?.tenVacXin,
  maNhaCungCap: 'n0',
  tenNhaCungCap: NCC[i % 2]?.tenNhaCungCap,
  soLo: `MAU-A${i}`,
  soLuongNhap: 20000,
  soLuong,
  hanSuDung,
  ngayNhan: '2026-06-01',
  giayPhep: 'GP-MAU',
  nuocSanXuat: 'Nước mẫu 1',
  giaNhap: 77000,
  tinhTrang,
  soNgayCon,
  phienBan: 0,
}))
const TON_KHO = VAC_XIN.map((v, i) => ({ ...v, tongConHan: [12515, 0, 5][i], cacLo: i === 0 ? LO : [] }))
const DIEU_CHINH = [
  {
    maDieuChinh: 'd0',
    soLuongCu: 20000,
    soLuongMoi: 12345,
    lyDo: 'Gõ nhầm lúc nhập, đã đếm lại trong kho',
    nguoiDieuChinh: 'Người Thử Kho',
    ngayTao: '2026-12-29T03:00:00Z',
  },
]

const PHIEU_XUAT = [
  ['HUY', 12345, null, 'Hết hạn sử dụng, lập biên bản hủy cùng tổ kiểm kê'],
  ['CHUYEN_DI', 20, 'Trạm y tế mẫu có tên rất dài để xem xuống dòng thế nào', null],
  ['TRA_NHA_CUNG_CAP', 5, 'Nhà cung cấp mẫu 1', null],
].map(([lyDo, soLuong, noiNhan, ghiChu], i) => ({
  maPhieuXuat: `p${i}`,
  soPhieu: `PX-000${3 - i}`,
  maLo: 'lo1',
  soLo: `MAU-A${i}`,
  maHienThi: 'VX-0001',
  tenVacXin: VAC_XIN[i % 2]?.tenVacXin,
  soLuong,
  lyDo,
  noiNhan,
  ghiChu,
  nguoiXuat: 'Người Thử Kho',
  ngayXuat: '2026-12-30T03:00:00Z',
}))

const KHACH = { maTaiKhoan: 'k0', tenDangNhap: 'phu.huynh.mau', hoTen: 'Phụ Huynh Mẫu Có Tên Rất Dài Để Xem Xuống Dòng' }
const BENH_NHAN = [
  ['Bé Mẫu Một', '2026-12-20', 0, 'NU', 'Phụ Huynh Mẫu'],
  ['Bé Mẫu Có Họ Tên Rất Dài Để Xem Xuống Dòng Thế Nào', '2022-11-05', 49, 'NAM', 'Phụ Huynh Mẫu Có Tên Rất Dài'],
  ['Người Lớn Mẫu', '1990-02-03', 442, 'NAM', null],
].map(([tenBenhNhan, ngaySinh, tuoiThang, gioiTinh, nguoiGiamHo], i) => ({
  maBenhNhan: `b${i}`,
  maHienThi: `BN00012${i}`,
  tenBenhNhan,
  ngaySinh,
  tuoiThang,
  gioiTinh,
  nguoiGiamHo,
  diaChi: 'Địa chỉ mẫu có nội dung dài để xem xuống dòng thế nào trên điện thoại',
  sdt: '0000000001',
  taiKhoan: i === 1 ? KHACH : null,
  daGanTaiKhoan: i === 1,
  phienBan: 0,
}))

/** Loại bị người khác xóa trong lúc đang nhập form. */
async function xoaHetLoai(page: Page) {
  await page.route('**/api/v1/loai-vac-xin*', (route) =>
    route.fulfill({ json: { success: true, data: { items: [], page: 0, size: 100, totalItems: 0, totalPages: 0 } } }),
  )
  await page.route('**/api/v1/quan-ly/vac-xin', (route) =>
    route.fulfill({
      status: 400,
      json: {
        success: false,
        code: 'LOAI_VAC_XIN_CHUA_DUNG',
        message: 'Loại vắc xin này không còn. Hãy chọn loại khác',
        errors: [{ field: 'maLoaiVacXin', message: 'Loại vắc xin này không còn. Hãy chọn loại khác' }],
      },
    }),
  )
}

type NguoiThu = 'KHACH_VANG_LAI' | 'QUAN_TRI' | 'MAT_KHAU_TAM' | 'KHACH_HANG' | 'KHACH_HANG_MOI'

const LICH_TIEM = (
  [
    ['2027-01-06', 50, 12, 30, 'SAP_TOI'],
    ['2027-01-08', 12000, 11345, 5, 'SAP_TOI'],
    ['2027-01-09', 50, 0, 12515, 'SAP_TOI'],
    ['2027-01-02', 50, 50, 12515, 'DANG_DIEN_RA'],
    ['2026-12-20', 50, 48, 12515, 'DA_KET_THUC'],
    ['2027-01-20', 50, 0, 12515, 'DA_HUY'],
  ] as const
).map(([ngayTiem, soLuongNguoiTiem, soDangKy, soLieuConHan, tinhTrang], i) => ({
  maLichTiem: `d${i}`,
  maVacXin: `v${i % 2}`,
  maHienThi: `VX-000${(i % 2) + 1}`,
  tenVacXin: VAC_XIN[i % 2]?.tenVacXin,
  vacXinDangDung: i !== 2,
  ngayTiem,
  gioBatDau: '07:30',
  gioKetThuc: '11:00',
  soLuongNguoiTiem,
  soDangKy,
  soLieuConHan,
  tuoiToiThieuThang: 1,
  tuoiToiDaThang: i % 2 ? null : 11,
  diaDiem: i % 2 ? 'Nhà văn hóa phường mẫu có tên rất dài để xem xuống dòng thế nào' : 'Điểm tiêm mẫu',
  ghiChu: 'Ghi chú mẫu',
  tinhTrang,
  lyDoHuy: tinhTrang === 'DA_HUY' ? 'Lý do mẫu có nội dung dài để xem xuống dòng' : null,
  cacNhanVien: [
    { maNhanVien: 'nv0', tenNhanVien: 'Người Thử Y Tế', dangHoatDong: true },
    { maNhanVien: 'nv9', tenNhanVien: 'Người Thử Đã Nghỉ', dangHoatDong: false },
  ],
  phienBan: 0,
}))
const NHAN_VIEN = ['Người Thử Y Tế', 'Người Thử Có Tên Rất Dài Để Xem Xuống Dòng Thế Nào'].map((tenNhanVien, i) => ({
  maNhanVien: `nv${i}`,
  tenNhanVien,
  tenDangNhap: `y.te.${i}`,
}))
const CANH_BAO = {
  soLieuConHan: 30,
  soChoDotKhac: 120,
  trungGio: [
    {
      maNhanVien: 'nv0',
      tenNhanVien: 'Người Thử Y Tế',
      maLichTiem: 'd1',
      tenVacXin: VAC_XIN[1]?.tenVacXin,
      gioBatDau: '08:00',
      gioKetThuc: '10:00',
      diaDiem: 'Điểm tiêm mẫu 2',
    },
  ],
}
const DANG_KY = (['DA_DANG_KY', 'DA_HUY', 'VANG_MAT'] as const).map((trangThai, i) => ({
  ...BENH_NHAN[i],
  maChiTietDkTiem: `c${i}`,
  trangThai,
  ngayTao: '2027-01-01T03:00:00Z',
  chuaBaoDuoc: i < 2,
}))
/** KH-02 */
const DOT_TIEM = LICH_TIEM.slice(0, 3).map((l, i) => ({
  ...l,
  phongNguaBenh: VAC_XIN[i % 2]?.phongNguaBenh,
  donGia: VAC_XIN[i % 2]?.donGia,
  soChoConLai: [38, 0, 50][i],
  tinhTrang: i === 1 ? 'HET_CHO' : 'CON_CHO',
  phienBan: 0,
}))
const HO_SO_CHO_DOT = BENH_NHAN.map((b, i) => ({
  ...b,
  lyDoKhongChon: [null, null, 'QUA_TUOI'][i],
  ngayCungVacXin: i === 1 ? ['2027-01-04'] : [],
}))
const LICH_HEN = (
  [
    ['DA_DANG_KY', false],
    ['DA_HUY', true],
    ['VANG_MAT', false],
  ] as const
).map(([trangThai, trungTamHuy], i) => ({
  ...DOT_TIEM[i],
  maChiTietDkTiem: `c${i}`,
  tenBenhNhan: BENH_NHAN[i]?.tenBenhNhan,
  trangThai,
  trungTamHuy,
  lyDoHuy: trungTamHuy ? 'Lý do mẫu có nội dung dài để xem xuống dòng' : null,
  huyDuoc: i === 0,
}))

async function giaLapApi(page: Page, nguoi: NguoiThu, danhSachLoi = false, matKetNoi = false) {
  await page.route(
    (url) => url.pathname.startsWith('/api/'),
    (route) => {
      const duongDan = new URL(route.request().url()).pathname
      const ok = (data: unknown) => route.fulfill({ json: { success: true, code: 'OK', data, requestId: 'r-thu' } })
      if (duongDan === '/api/health')
        return route.fulfill(matKetNoi ? { status: 503, json: { status: 'DOWN' } } : { json: { status: 'UP' } })
      if (duongDan.endsWith('/auth/phien'))
        return route.fulfill({
          status: 401,
          json: { success: false, code: 'SAI_THONG_TIN_DANG_NHAP', message: 'Tên đăng nhập hoặc mật khẩu không đúng' },
        })
      if (duongDan.endsWith('/auth/access-token')) {
        if (nguoi === 'KHACH_VANG_LAI')
          return route.fulfill({ status: 401, json: { success: false, code: 'PHIEN_HET_HAN', message: 'Hết phiên' } })
        return ok({
          accessToken: 'token-thu',
          nguoiDung: {
            maTaiKhoan: 'a',
            tenDangNhap: 'admin',
            hoTen: 'Quản Trị Thử',
            email: 'a@example.com',
            vaiTro: nguoi.startsWith('KHACH_HANG') ? ['KHACH_HANG'] : ['ADMIN', 'HO_TRO'],
            phaiDoiMatKhau: nguoi === 'MAT_KHAU_TAM',
          },
        })
      }
      if (duongDan.endsWith('/mat-khau-tam')) return ok(TAM)
      if (/\/tai-khoan\/m\d$/.test(duongDan)) return ok(TAI_KHOAN[0])
      if (duongDan.endsWith('/loai-vac-xin'))
        return ok({ items: LOAI, page: 0, size: 20, totalItems: LOAI.length, totalPages: 1 })
      if (/\/vac-xin\/v\d/.test(duongDan)) return ok(VAC_XIN[1])
      const trang = (items: unknown[]) => ok({ items, page: 0, size: 100, totalItems: items.length, totalPages: 1 })
      if (duongDan.endsWith('/nuoc-san-xuat')) return trang(['Nước mẫu 1', 'Nước mẫu 2'])
      if (duongDan.endsWith('/nha-cung-cap')) return trang(NCC)
      if (duongDan.endsWith('/dieu-chinh')) return trang(DIEU_CHINH)
      if (/\/lo-vac-xin\/lo\d$/.test(duongDan)) return ok(LO[2])
      // Ô chọn tải hết mọi trang, nên phải trả lời là chỉ có một trang
      if (duongDan.endsWith('/api/v1/vac-xin') && (nguoi === 'QUAN_TRI' || route.request().url().includes('size=100')))
        return trang(VAC_XIN)
      if (danhSachLoi)
        return route.fulfill({
          status: 500,
          json: { success: false, code: 'INTERNAL_ERROR', message: 'Hệ thống gặp lỗi', requestId: '7f3a21c0-thu' },
        })
      if (/\/dot-tiem\/d\d\/ho-so$/.test(duongDan)) return trang(nguoi === 'KHACH_HANG_MOI' ? [] : HO_SO_CHO_DOT)
      const dot = DOT_TIEM.find((d) => duongDan.endsWith(`/dot-tiem/${d.maLichTiem}`))
      if (dot) return ok(dot)
      if (duongDan.endsWith('/dot-tiem')) return trang(nguoi === 'KHACH_HANG_MOI' ? [] : DOT_TIEM)
      if (duongDan.endsWith('/dang-ky-tiem')) return trang(nguoi === 'KHACH_HANG_MOI' ? [] : LICH_HEN)
      if (duongDan.endsWith('/tai-khoan-khach')) return ok(KHACH)
      if (duongDan.endsWith('/benh-nhan/trung')) return trang(BENH_NHAN.slice(1, 2))
      if (duongDan.endsWith('/ho-so/cua-nguoi-khac'))
        return route.fulfill({
          status: 404,
          json: {
            success: false,
            code: 'HO_SO_KHONG_TON_TAI',
            message: 'Không tìm thấy hồ sơ này trong tài khoản của bạn',
          },
        })
      if (duongDan.endsWith('/ho-so') && route.request().method() === 'GET')
        return trang(nguoi === 'KHACH_HANG_MOI' ? [] : BENH_NHAN)
      const hoSo = BENH_NHAN.find((b) => duongDan.endsWith(`/ho-so/${b.maBenhNhan}`))
      if (hoSo) return ok(hoSo)
      const benhNhan = BENH_NHAN.find((b) => duongDan.endsWith(`/benh-nhan/${b.maBenhNhan}`))
      if (benhNhan) return ok(benhNhan)
      if (/\/(benh-nhan|ho-so)$/.test(duongDan) && route.request().method() === 'POST')
        return route.fulfill({
          status: 409,
          json: { success: false, code: 'HO_SO_CO_THE_TRUNG', message: 'Đã có hồ sơ cùng họ tên và ngày sinh' },
        })
      if (duongDan.endsWith('/benh-nhan') && new URL(route.request().url()).searchParams.get('tuKhoa') !== 'zzz')
        return trang(BENH_NHAN)
      if (duongDan.endsWith('/nhan-vien-y-te')) return trang(NHAN_VIEN)
      if (duongDan.endsWith('/lich-tiem/canh-bao')) return ok(CANH_BAO)
      const lich = LICH_TIEM.find((l) => duongDan.includes(`/lich-tiem/${l.maLichTiem}`))
      if (lich && route.request().url().includes('dangGui')) return trang(lich.soDangKy ? DANG_KY.slice(2) : [])
      if (lich && duongDan.endsWith('/dang-ky'))
        return trang(DANG_KY.filter((d) => lich.soDangKy && (!route.request().url().includes('chuaBao') || d.chuaBaoDuoc)))
      if (lich) return ok(lich)
      if (duongDan.endsWith('/lich-tiem')) {
        const loc = new URL(route.request().url()).searchParams
        if (loc.get('tuKhoa') === 'zzz') return trang([])
        return trang(loc.get('thieuLieu') ? LICH_TIEM.slice(0, 2) : LICH_TIEM)
      }
      if (duongDan.includes('/phieu-xuat/theo-yeu-cau/')) return ok(PHIEU_XUAT[0])
      if (duongDan.endsWith('/phieu-xuat') && route.request().method() === 'POST')
        return route.fulfill({ status: 409, json: { success: false, code: 'PHIEU_DA_LAP', message: 'Đã lập' } })
      if (duongDan.endsWith('/phieu-xuat') && !new URL(route.request().url()).searchParams.get('tuKhoa'))
        return trang(PHIEU_XUAT)
      if (duongDan.endsWith('/lo-vac-xin'))
        return trang(LO.filter((l) => l.tinhTrang === new URL(route.request().url()).searchParams.get('tinhTrang')))
      const tuKhoa = new URL(route.request().url()).searchParams.get('tuKhoa')
      return ok(
        tuKhoa === 'zzz'
          ? { items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 }
          : { items: duongDan.endsWith('/ton-kho') ? TON_KHO : duongDan.endsWith('/vac-xin') ? VAC_XIN : TAI_KHOAN, page: 0, size: 20, totalItems: 43, totalPages: 3 },
      )
    },
  )
}

/** Nối thêm vào menu thật, để thử khi có nhiều chức năng hơn hiện nay. */
async function themChucNang(page: Page) {
  await page.route(
    (url) => url.pathname === '/src/lib/vaiTro.ts',
    async (route) => {
      const goc = await route.fetch()
      const them = ['Đơn thuốc', 'Hóa đơn', 'Thống kê'].map(
        (nhan, i) => `MENU.push({ ...MENU[0], nhan: '${nhan}', duongDan: '/thu-${i}' });`,
      )
      await route.fulfill({ response: goc, body: `${await goc.text()}\n${them.join('\n')}` })
    },
  )
}

async function kiemTra(page: Page, ten: string) {
  await page.evaluate(() => document.fonts.ready)
  const kq = await page.evaluate(() => ({
    tranNgang: document.documentElement.scrollWidth - document.documentElement.clientWidth,
    chamNho: [...document.querySelectorAll('button, a, select, summary, input:not([type=checkbox], [type=radio]), label:has([type=checkbox], [type=radio])')]
      .map((e) => ({ ten: e.textContent, o: e.getBoundingClientRect() }))
      .filter(({ o }) => o.width > 0 && (o.width < 44 || o.height < 44))
      .map(({ ten, o }) => `${ten} ${o.width}x${o.height}`),
    font: document.fonts.check('600 44px "Barlow Condensed"') && document.fonts.check('17px Barlow'),
  }))
  await page.screenshot({ path: `test-results/anh/${ten}-${page.viewportSize()?.width}.png`, fullPage: true })
  expect(kq).toEqual({ tranNgang: 0, chamNho: [], font: true })
}

const TRANG: {
  ten: string
  duongDan: string
  nguoi: NguoiThu
  loi?: boolean
  matKetNoi?: boolean
  nhieuMenu?: boolean
  lam?: (page: Page) => Promise<void>
}[] =
  [
    { ten: 'dang-nhap', duongDan: '/dang-nhap', nguoi: 'KHACH_VANG_LAI' },
    {
      ten: 'dang-nhap-loi',
      duongDan: '/dang-nhap',
      nguoi: 'KHACH_VANG_LAI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Đăng nhập' }).click()
        await expect(p.getByText('Nhập tên đăng nhập.')).toBeVisible()
        await expect(p.getByText('Nhập mật khẩu.')).toBeVisible()
      },
    },
    {
      ten: 'dang-nhap-sai',
      duongDan: '/dang-nhap',
      nguoi: 'KHACH_VANG_LAI',
      lam: async (p) => {
        await p.getByLabel('Tên đăng nhập').fill('thu')
        await p.getByRole('textbox', { name: 'Mật khẩu' }).fill('sai')
        await p.getByRole('button', { name: 'Đăng nhập' }).click()
        await expect(p.getByRole('alert')).toContainText('không đúng')
      },
    },
    {
      ten: 'dang-nhap-mat-ket-noi',
      duongDan: '/dang-nhap',
      nguoi: 'KHACH_VANG_LAI',
      matKetNoi: true,
      lam: (p) => expect(p.getByText('Mất kết nối')).toBeVisible(),
    },
    { ten: 'menu-nhieu-muc', duongDan: '/trang-chu', nguoi: 'QUAN_TRI', nhieuMenu: true },
    {
      ten: 'menu-them',
      duongDan: '/doi-mat-khau',
      nguoi: 'QUAN_TRI',
      nhieuMenu: true,
      lam: async (p) => {
        const them = p.getByRole('button', { name: 'Thêm' })
        if ((p.viewportSize()?.width ?? 0) >= 768) return expect(them).toBeHidden()
        await them.click()
        await expect(p.getByRole('dialog').getByRole('link', { name: 'Đổi mật khẩu' })).toBeVisible()
        await p.getByRole('dialog').evaluate((e) => Promise.all(e.getAnimations().map((a) => a.finished)))
      },
    },
    { ten: 'quen-mat-khau', duongDan: '/quen-mat-khau', nguoi: 'KHACH_VANG_LAI' },
    { ten: 'dat-lai-mat-khau', duongDan: '/dat-lai-mat-khau#token=thu', nguoi: 'KHACH_VANG_LAI' },
    { ten: 'dat-lai-thieu-token', duongDan: '/dat-lai-mat-khau', nguoi: 'KHACH_VANG_LAI' },
    { ten: 'doi-mat-khau-tam', duongDan: '/doi-mat-khau', nguoi: 'MAT_KHAU_TAM' },
    { ten: 'trang-chu', duongDan: '/trang-chu', nguoi: 'QUAN_TRI' },
    { ten: 'danh-sach', duongDan: '/quan-tri/tai-khoan', nguoi: 'QUAN_TRI' },
    { ten: 'danh-sach-loi', duongDan: '/quan-tri/tai-khoan', nguoi: 'QUAN_TRI', loi: true },
    { ten: 'danh-sach-khong-khop', duongDan: '/quan-tri/tai-khoan?tuKhoa=zzz', nguoi: 'QUAN_TRI' },
    {
      ten: 'xac-nhan-khoa',
      duongDan: '/quan-tri/tai-khoan',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Khóa', exact: true }).first().click()
        await expect(p.getByRole('alertdialog')).toBeVisible()
      },
    },
    {
      ten: 'mat-khau-tam',
      duongDan: '/ho-tro/khach-hang',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Đặt lại mật khẩu' }).first().click()
        await p.getByRole('alertdialog').getByRole('button', { name: 'Đặt lại mật khẩu' }).click()
        await expect(p.getByText('Tam23456')).toBeVisible()
      },
    },
    { ten: 'tao-tai-khoan', duongDan: '/quan-tri/tai-khoan/moi', nguoi: 'QUAN_TRI' },
    { ten: 'sua-tai-khoan', duongDan: '/quan-tri/tai-khoan/m0', nguoi: 'QUAN_TRI' },
    { ten: 'tao-khach-hang', duongDan: '/ho-tro/khach-hang/moi', nguoi: 'QUAN_TRI' },
    { ten: 'danh-muc', duongDan: '/tai-chinh/vac-xin', nguoi: 'QUAN_TRI' },
    { ten: 'danh-muc-loi', duongDan: '/tai-chinh/vac-xin', nguoi: 'QUAN_TRI', loi: true },
    { ten: 'danh-muc-khong-khop', duongDan: '/tai-chinh/vac-xin?tuKhoa=zzz', nguoi: 'QUAN_TRI' },
    {
      ten: 'danh-muc-ngung-dung',
      duongDan: '/tai-chinh/vac-xin',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Ngừng sử dụng' }).first().click()
        await p.getByRole('alertdialog').getByRole('button', { name: 'Ngừng sử dụng' }).click()
        await expect(p.getByText('Đã ngừng sử dụng Vắc xin mẫu A')).toBeVisible()
      },
    },
    {
      ten: 'them-vac-xin-loi',
      duongDan: '/tai-chinh/vac-xin/moi',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Thêm vắc xin' }).click()
        await expect(p.getByText('Chọn loại vắc xin')).toBeVisible()
      },
    },
    { ten: 'sua-vac-xin', duongDan: '/tai-chinh/vac-xin/v1', nguoi: 'QUAN_TRI' },
    {
      ten: 'them-vac-xin-het-loai',
      duongDan: '/tai-chinh/vac-xin/moi',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByLabel('Tên vắc xin').fill('Vắc xin mẫu')
        await p.getByLabel('Loại vắc xin').selectOption('l0')
        await p.getByLabel('Bệnh phòng ngừa').fill('bệnh mẫu')
        await p.getByLabel('Giá một liều').fill('1000')
        await p.getByLabel('Tối thiểu').fill('1')
        await xoaHetLoai(p)
        await p.getByRole('button', { name: 'Thêm vắc xin' }).click()
        await expect(p.getByText('Chưa có loại vắc xin')).toBeVisible()
        await expect(p.getByLabel('Tên vắc xin')).toHaveValue('Vắc xin mẫu')
        await p.unroute('**/api/v1/loai-vac-xin*')
        await p.unroute('**/api/v1/quan-ly/vac-xin')
      },
    },
    { ten: 'loai-vac-xin', duongDan: '/tai-chinh/vac-xin/loai', nguoi: 'QUAN_TRI' },
    {
      ten: 'them-loai',
      duongDan: '/tai-chinh/vac-xin/loai',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Thêm loại' }).click()
        await expect(p.getByRole('dialog').getByLabel('Tên loại')).toBeFocused()
      },
    },
    {
      ten: 'tra-cuu',
      duongDan: '/vac-xin',
      nguoi: 'KHACH_HANG',
      lam: async (p) => {
        await p.getByText('Vắc xin mẫu A').click()
        await expect(p.getByText('Từ 1 tháng đến 11 tháng')).toBeVisible()
      },
    },
    { ten: 'tra-cuu-loi', duongDan: '/vac-xin', nguoi: 'KHACH_HANG', loi: true },
    {
      ten: 'ton-kho',
      duongDan: '/kho',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        const hong = p.getByRole('region').or(p.locator('section')).filter({ hasText: 'Hết hạn, cần hủy' }).first()
        const xemHet = hong.getByRole('button', { name: 'Xem tất cả' })
        if ((p.viewportSize()?.width ?? 0) < 768) await expect(xemHet).toBeVisible()
        else await expect(xemHet).toBeHidden()
        await p.locator('summary').first().click()
        await expect(p.getByRole('link', { name: 'Sửa lô MAU-A4' })).toBeVisible()
      },
    },
    { ten: 'ton-kho-loi', duongDan: '/kho', nguoi: 'QUAN_TRI', loi: true },
    { ten: 'ton-kho-khong-khop', duongDan: '/kho?tuKhoa=zzz', nguoi: 'QUAN_TRI' },
    {
      ten: 'nhap-lo-loi',
      duongDan: '/kho/nhap-lo',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Nhập lô' }).click()
        await expect(p.getByText('Chọn nhà cung cấp', { exact: true }).last()).toBeVisible()
      },
    },
    { ten: 'sua-lo', duongDan: '/kho/lo/lo2', nguoi: 'QUAN_TRI' },
    {
      ten: 'dieu-chinh',
      duongDan: '/kho/lo/lo2',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Điều chỉnh số lượng' }).click()
        await expect(p.getByRole('dialog').getByLabel('Số liều thực tế')).toBeFocused()
      },
    },
    {
      ten: 'xuat-lo-loi',
      duongDan: '/kho/lo/lo2/xuat',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Xuất lô' }).click()
        await expect(p.getByLabel('Lý do')).toHaveAccessibleDescription('Chọn lý do')
        await expect(p.getByRole('option', { name: 'Chuyển đi' })).toHaveCount(0)
      },
    },
    {
      ten: 'xac-nhan-xuat',
      duongDan: '/kho/lo/lo2/xuat',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByLabel('Lý do').selectOption('HUY')
        await p.getByLabel('Số lượng').fill('12.000')
        await p.getByLabel('Ghi chú').fill('Hết hạn sử dụng')
        await p.getByRole('button', { name: 'Xuất lô' }).click()
        await expect(p.getByRole('alertdialog')).toContainText('Kho sẽ còn 345 liều')
      },
    },
    {
      ten: 'phieu-xuat-da-lap',
      duongDan: '/kho/lo/lo2/xuat',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        // Mỗi cỡ màn hình bắt đầu lại từ form trống, không từ lần gửi ở cỡ trước
        await p.evaluate(() => sessionStorage.clear())
        await p.reload()
        await p.getByLabel('Lý do').selectOption('HUY')
        await p.getByLabel('Số lượng').fill('50')
        await p.getByLabel('Ghi chú').fill('Vỡ lọ')
        await p.getByRole('button', { name: 'Xuất lô' }).click()
        await p.getByRole('button', { name: 'Xuất 50 liều' }).click()
        await expect(p.getByRole('alert')).toContainText('PX-0003')
        await expect(p.getByRole('alert')).toContainText('khác với nội dung bạn vừa gửi')
      },
    },
    { ten: 'lich-su-xuat', duongDan: '/kho/phieu-xuat', nguoi: 'QUAN_TRI' },
    { ten: 'lich-su-xuat-loi', duongDan: '/kho/phieu-xuat', nguoi: 'QUAN_TRI', loi: true },
    { ten: 'lich-su-xuat-khong-khop', duongDan: '/kho/phieu-xuat?tuKhoa=zzz', nguoi: 'QUAN_TRI' },
    { ten: 'nha-cung-cap', duongDan: '/kho/nha-cung-cap', nguoi: 'QUAN_TRI' },
    {
      ten: 'sua-nha-cung-cap',
      duongDan: '/kho/nha-cung-cap',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Sửa Nhà cung cấp mẫu 1' }).click()
        await expect(p.getByRole('dialog').getByLabel('Tên nhà cung cấp')).toBeFocused()
      },
    },
    { ten: 'benh-nhan', duongDan: '/y-te/benh-nhan', nguoi: 'QUAN_TRI' },
    { ten: 'benh-nhan-loi', duongDan: '/y-te/benh-nhan', nguoi: 'QUAN_TRI', loi: true },
    { ten: 'benh-nhan-khong-khop', duongDan: '/y-te/benh-nhan?tuKhoa=zzz', nguoi: 'QUAN_TRI' },
    { ten: 'ho-so-benh-nhan', duongDan: '/y-te/benh-nhan/b1', nguoi: 'QUAN_TRI' },
    { ten: 'ho-so-chua-gan', duongDan: '/y-te/benh-nhan/b2', nguoi: 'QUAN_TRI' },
    { ten: 'sua-benh-nhan', duongDan: '/y-te/benh-nhan/b1/sua', nguoi: 'QUAN_TRI' },
    {
      ten: 'them-benh-nhan-loi',
      duongDan: '/y-te/benh-nhan/moi',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Tạo hồ sơ' }).click()
        await expect(p.getByLabel('Giới tính')).toHaveAccessibleDescription('Chọn giới tính')
      },
    },
    {
      ten: 'ho-so-trung',
      duongDan: '/y-te/benh-nhan/moi',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByLabel('Họ và tên').fill('Bé Mẫu')
        await p.getByLabel('Ngày sinh').fill('05/11/2022')
        await p.getByLabel('Giới tính').selectOption('NAM')
        await p.getByLabel('Người giám hộ').fill('Phụ Huynh Mẫu')
        await p.getByLabel('Điện thoại').fill('0000000001')
        await p.getByLabel('Địa chỉ').fill('Địa chỉ mẫu')
        await p.getByRole('button', { name: 'Tạo hồ sơ' }).click()
        await expect(p.getByRole('link', { name: 'Mở hồ sơ BN000121' })).toBeVisible()
      },
    },
    {
      ten: 'doi-tai-khoan-xem',
      duongDan: '/y-te/benh-nhan/b1',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Đổi tài khoản' }).click()
        await p.getByLabel('Tên đăng nhập hoặc email').fill('phu.huynh.mau')
        await p.getByRole('button', { name: 'Kiểm tra' }).click()
        await expect(p.getByRole('button', { name: 'Chọn người khác' })).toBeVisible()
      },
    },
    { ten: 'lich-tiem', duongDan: '/lich-tiem', nguoi: 'QUAN_TRI' },
    { ten: 'lich-tiem-loi', duongDan: '/lich-tiem', nguoi: 'QUAN_TRI', loi: true },
    { ten: 'lich-tiem-khong-khop', duongDan: '/lich-tiem?tuKhoa=zzz', nguoi: 'QUAN_TRI' },
    { ten: 'dot-tiem', duongDan: '/lich-tiem/d0', nguoi: 'QUAN_TRI' },
    { ten: 'dot-tiem-da-huy', duongDan: '/lich-tiem/d5', nguoi: 'QUAN_TRI' },
    { ten: 'sua-dot-tiem-da-khoa', duongDan: '/lich-tiem/d0/sua', nguoi: 'QUAN_TRI' },
    {
      ten: 'tao-dot-tiem',
      duongDan: '/lich-tiem/moi',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByLabel('Vắc xin').selectOption('v0')
        await p.getByLabel('Ngày tiêm').fill('06/01/2027')
        await p.getByLabel('Giờ bắt đầu').fill('7:30')
        await p.getByLabel('Giờ kết thúc').fill('9h')
        await p.getByLabel('Số lượng tối đa').fill('50')
        await p.getByRole('button', { name: 'Tạo đợt tiêm' }).click()
        await expect(p.getByText('Chưa đủ liều cho 50 người')).toBeVisible()
        await expect(p.getByText('Chọn ít nhất một nhân viên y tế')).toBeVisible()
      },
    },
    {
      ten: 'huy-dot-tiem',
      duongDan: '/lich-tiem/d0',
      nguoi: 'QUAN_TRI',
      lam: async (p) => {
        await p.getByRole('button', { name: 'Hủy đợt tiêm' }).click()
        await expect(p.getByRole('dialog')).toContainText('12 người đã đăng ký')
      },
    },
    { ten: 'khach-ho-so', duongDan: '/ho-so', nguoi: 'KHACH_HANG' },
    { ten: 'khach-ho-so-trong', duongDan: '/ho-so', nguoi: 'KHACH_HANG_MOI' },
    { ten: 'khach-ho-so-loi', duongDan: '/ho-so', nguoi: 'KHACH_HANG', loi: true },
    { ten: 'khach-xem-ho-so', duongDan: '/ho-so/b1', nguoi: 'KHACH_HANG' },
    { ten: 'khach-sua-lien-he', duongDan: '/ho-so/b1/sua', nguoi: 'KHACH_HANG' },
    {
      ten: 'khach-them-trung',
      duongDan: '/ho-so/moi',
      nguoi: 'KHACH_HANG',
      lam: async (p) => {
        await p.getByLabel('Họ và tên').fill('Bé Mẫu')
        await p.getByLabel('Ngày sinh').fill('05/11/2022')
        await p.getByLabel('Giới tính').selectOption('NAM')
        await p.getByLabel('Người giám hộ').fill('Phụ Huynh Mẫu')
        await p.getByLabel('Điện thoại').fill('0000000001')
        await p.getByLabel('Địa chỉ').fill('Địa chỉ mẫu')
        await p.getByRole('button', { name: 'Thêm hồ sơ' }).click()
        await expect(p.getByRole('alertdialog')).toContainText('Bé Mẫu, sinh ngày 05/11/2022')
      },
    },
    { ten: 'khach-ho-so-nguoi-khac', duongDan: '/ho-so/cua-nguoi-khac', nguoi: 'KHACH_HANG' },
    { ten: 'khach-dot-tiem', duongDan: '/dat-lich', nguoi: 'KHACH_HANG' },
    { ten: 'khach-dot-tiem-loi', duongDan: '/dat-lich', nguoi: 'KHACH_HANG', loi: true },
    { ten: 'khach-dot-tiem-trong', duongDan: '/dat-lich?maVacXin=v0', nguoi: 'KHACH_HANG_MOI' },
    { ten: 'khach-dang-ky', duongDan: '/dat-lich/d0', nguoi: 'KHACH_HANG' },
    { ten: 'khach-dang-ky-het-cho', duongDan: '/dat-lich/d1', nguoi: 'KHACH_HANG' },
    { ten: 'khach-dang-ky-chua-co-ho-so', duongDan: '/dat-lich/d0', nguoi: 'KHACH_HANG_MOI' },
    {
      ten: 'khach-xac-nhan-dang-ky',
      duongDan: '/dat-lich/d0',
      nguoi: 'KHACH_HANG',
      lam: async (p) => {
        await p.getByRole('radio').nth(1).check()
        await p.getByRole('button', { name: 'Đăng ký tiêm' }).click()
        await expect(p.getByRole('alertdialog')).toContainText('04/01/2027')
        await p.getByRole('alertdialog').evaluate((e) => Promise.all(e.getAnimations().map((a) => a.finished)))
      },
    },
    { ten: 'khach-lich-hen', duongDan: '/lich-hen', nguoi: 'KHACH_HANG' },
    { ten: 'khach-lich-hen-trong', duongDan: '/lich-hen', nguoi: 'KHACH_HANG_MOI' },
    { ten: 'khach-lich-hen-loi', duongDan: '/lich-hen', nguoi: 'KHACH_HANG', loi: true },
    { ten: 'tra-cuu-khong-khop', duongDan: '/vac-xin?tuKhoa=zzz', nguoi: 'KHACH_HANG' },
  ]

for (const { ten, duongDan, nguoi, loi, matKetNoi, nhieuMenu, lam } of TRANG) {
  test(ten, async ({ page }) => {
    const loiConsole: string[] = []
    page.on('pageerror', (e) => loiConsole.push(e.message))
    // Trình duyệt tự ghi "Failed to load resource" cho mỗi 401, 500 giả lập
    page.on(
      'console',
      (m) => m.type() === 'error' && !m.text().startsWith('Failed to load') && loiConsole.push(m.text()),
    )
    await giaLapApi(page, nguoi, loi, matKetNoi)
    if (nhieuMenu) await themChucNang(page)
    for (const co of CO_MAN_HINH) {
      await page.setViewportSize(co)
      // Về trang trắng trước, vì chỉ đổi phần # thì trình duyệt không tải lại
      await page.goto('about:blank')
      await page.goto(duongDan)
      await expect(page.locator('h1').first()).toBeVisible()
      await expect(page.getByText('Đang tải…')).toHaveCount(0)
      await lam?.(page)
      await kiemTra(page, ten)
    }
    expect(loiConsole).toEqual([])
  })
}

test('đóng hộp xác nhận bằng bàn phím thì focus về nút đã bấm', async ({ page }) => {
  await giaLapApi(page, 'QUAN_TRI')
  await page.goto('/quan-tri/tai-khoan')
  const nut = page.getByRole('button', { name: 'Khóa', exact: true }).first()
  await nut.focus()
  await page.keyboard.press('Enter')
  await expect(page.getByRole('button', { name: 'Không' })).toBeFocused()
  await page.keyboard.press('Escape')
  await expect(page.getByRole('alertdialog')).toHaveCount(0)
  await expect(nut).toBeFocused()
})
