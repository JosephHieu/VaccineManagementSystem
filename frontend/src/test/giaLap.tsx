import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { vi } from 'vitest'
import Providers from '@/app/providers'
import AppRoutes from '@/app/router'
import { createStore } from '@/app/store'
import type { NguoiDung } from '@/lib/phienSlice'
import type { VaiTro } from '@/lib/vaiTro'

export interface LanGoi {
  khoa: string
  url: URL
  noiDung: unknown
  token: string | null
}
export type XuLy = (goi: LanGoi) => Response | Promise<Response>

export function nguoi(vaiTro: VaiTro[], phaiDoiMatKhau = false): NguoiDung {
  return { maTaiKhoan: 'm1', tenDangNhap: 'thu', hoTen: 'Người Thử', email: 'thu@example.com', vaiTro, phaiDoiMatKhau }
}

export function ok(data: unknown, status = 200): Response {
  return Response.json({ success: true, code: 'OK', data, requestId: 'r-ok' }, { status })
}

export function loi(status: number, code: string, message: string, errors?: { field: string; message: string }[]) {
  return Response.json({ success: false, code, message, errors, requestId: `r-${status}` }, { status })
}

export const phien = (n: NguoiDung, accessToken = 'token-1') => ok({ accessToken, nguoiDung: n })
export const LAM_MOI = 'POST /api/v1/auth/access-token'
export const CHUA_DANG_NHAP: XuLy = () => loi(401, 'PHIEN_HET_HAN', 'Phiên đăng nhập đã hết hạn')
export const TRANG_RONG = { items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 }

/** Danh sách không giả lập riêng thì trống. */
const DANH_SACH_RONG = [
  'GET /api/v1/tai-khoan',
  'GET /api/v1/khach-hang/tai-khoan',
  'GET /api/v1/vac-xin',
  'GET /api/v1/quan-ly/vac-xin',
  'GET /api/v1/loai-vac-xin',
  'GET /api/v1/nha-cung-cap',
  'GET /api/v1/ton-kho',
  'GET /api/v1/lo-vac-xin',
  'GET /api/v1/nuoc-san-xuat',
  'GET /api/v1/phieu-xuat',
  'GET /api/v1/benh-nhan',
  'GET /api/v1/benh-nhan/trung',
  'GET /api/v1/ho-so',
  'GET /api/v1/lich-tiem',
  'GET /api/v1/nhan-vien-y-te',
  'GET /api/v1/dot-tiem',
  'GET /api/v1/dang-ky-tiem',
]

/** Trả lời theo "PHƯƠNG THỨC /đường-dẫn"; phần cuối có thể là `*`. Ghi lại mọi lần gọi. */
export function giaLap(cac: Record<string, XuLy>): LanGoi[] {
  const lanGoi: LanGoi[] = []
  const goi = async (dauVao: RequestInfo | URL, tuyChon?: RequestInit) => {
    const yeuCau = new Request(dauVao, tuyChon)
    const url = new URL(yeuCau.url)
    const chu = await yeuCau.text()
    const lan: LanGoi = {
      khoa: `${yeuCau.method} ${url.pathname}`,
      url,
      noiDung: chu ? (JSON.parse(chu) as unknown) : undefined,
      token: yeuCau.headers.get('Authorization'),
    }
    lanGoi.push(lan)
    const xuLy = cac[lan.khoa] ?? cac[lan.khoa.replace(/[^/]*$/, '*')]
    if (xuLy) return xuLy(lan)
    if (lan.khoa === 'GET /api/health') return Response.json({ status: 'UP' })
    if (DANH_SACH_RONG.includes(lan.khoa)) return ok(TRANG_RONG)
    throw new Error(`Chưa giả lập ${lan.khoa}`)
  }
  vi.stubGlobal('fetch', goi)
  return lanGoi
}

/** Mở cả ứng dụng với store thật, mới cho từng test. */
export function mo(duongDan = '/') {
  const store = createStore()
  render(
    <Providers store={store}>
      <MemoryRouter initialEntries={[duongDan]}>
        <AppRoutes />
      </MemoryRouter>
    </Providers>,
  )
  return store
}

export function nhap(nhan: RegExp, giaTri: string) {
  fireEvent.change(screen.getByLabelText(nhan), { target: { value: giaTri } })
}

export function bam(ten: string) {
  fireEvent.click(screen.getByRole('button', { name: ten }))
}
