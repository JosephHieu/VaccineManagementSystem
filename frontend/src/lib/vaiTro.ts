import { IdCard, Users, type LucideIcon } from 'lucide-react'

/** Theo thứ tự ở mục 2 của SPEC. */
export const CAC_VAI_TRO = ['ADMIN', 'KHO', 'TAI_CHINH', 'HO_TRO', 'Y_TE', 'KHACH_HANG'] as const

export type VaiTro = (typeof CAC_VAI_TRO)[number]

export const TEN_VAI_TRO: Record<VaiTro, string> = {
  ADMIN: 'Quản trị viên',
  KHO: 'Quản lý kho',
  TAI_CHINH: 'Tài chính',
  HO_TRO: 'Hỗ trợ khách hàng',
  Y_TE: 'Nhân viên y tế',
  KHACH_HANG: 'Khách hàng',
}

export interface MucChucNang {
  duongDan: string
  nhan: string
  bieuTuong: LucideIcon
  vaiTro: VaiTro
}

export const MENU: MucChucNang[] = [
  { duongDan: '/quan-tri/tai-khoan', nhan: 'Tài khoản', bieuTuong: IdCard, vaiTro: 'ADMIN' },
  { duongDan: '/ho-tro/khach-hang', nhan: 'Khách hàng', bieuTuong: Users, vaiTro: 'HO_TRO' },
]

/** Trang đầu tiên sau đăng nhập: theo vai trò đứng trước; chưa có chức năng thì vào trang chào. */
export function trangDau(vaiTro: VaiTro[]): string {
  const chinh = CAC_VAI_TRO.find((v) => vaiTro.includes(v))
  return MENU.find((m) => m.vaiTro === chinh)?.duongDan ?? '/trang-chu'
}
