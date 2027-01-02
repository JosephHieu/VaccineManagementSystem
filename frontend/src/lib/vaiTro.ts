import {
  BookUser,
  CalendarCheck,
  CalendarDays,
  CalendarPlus,
  ContactRound,
  IdCard,
  type LucideIcon,
  Package,
  Search,
  Syringe,
  Users,
} from 'lucide-react'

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
  /** Hiện với người có một trong các vai trò này. */
  vaiTro: VaiTro[]
}

export const MENU: MucChucNang[] = [
  { duongDan: '/quan-tri/tai-khoan', nhan: 'Tài khoản', bieuTuong: IdCard, vaiTro: ['ADMIN'] },
  { duongDan: '/ho-tro/khach-hang', nhan: 'Khách hàng', bieuTuong: Users, vaiTro: ['HO_TRO'] },
  { duongDan: '/tai-chinh/vac-xin', nhan: 'Vắc xin', bieuTuong: Syringe, vaiTro: ['TAI_CHINH', 'ADMIN'] },
  { duongDan: '/kho', nhan: 'Tồn kho', bieuTuong: Package, vaiTro: ['KHO', 'ADMIN'] },
  { duongDan: '/y-te/benh-nhan', nhan: 'Bệnh nhân', bieuTuong: ContactRound, vaiTro: ['Y_TE', 'ADMIN'] },
  { duongDan: '/lich-tiem', nhan: 'Lịch tiêm', bieuTuong: CalendarDays, vaiTro: ['Y_TE', 'ADMIN'] },
  { duongDan: '/ho-so', nhan: 'Hồ sơ', bieuTuong: BookUser, vaiTro: ['KHACH_HANG'] },
  { duongDan: '/dat-lich', nhan: 'Đăng ký tiêm', bieuTuong: CalendarPlus, vaiTro: ['KHACH_HANG'] },
  { duongDan: '/lich-hen', nhan: 'Lịch hẹn', bieuTuong: CalendarCheck, vaiTro: ['KHACH_HANG'] },
  { duongDan: '/vac-xin', nhan: 'Tra cứu vắc xin', bieuTuong: Search, vaiTro: ['KHACH_HANG', 'HO_TRO', 'Y_TE'] },
]

/** Trang đầu tiên sau đăng nhập: theo vai trò đứng trước; chưa có chức năng thì vào trang chào. */
export function trangDau(vaiTro: VaiTro[]): string {
  const chinh = CAC_VAI_TRO.find((v) => vaiTro.includes(v))
  return MENU.find((m) => chinh && m.vaiTro.includes(chinh))?.duongDan ?? '/trang-chu'
}
