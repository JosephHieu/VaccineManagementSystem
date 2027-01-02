import type { TrangThaiDangKy } from '../types'

/** Đã đăng ký là bình thường nên không tô màu. */
const TRANG_THAI: Record<TrangThaiDangKy, { ten: string; nen?: string }> = {
  CHO_DAT_LICH: { ten: 'Chờ đặt lịch' },
  DA_DANG_KY: { ten: 'Đã đăng ký' },
  DA_TIEM: { ten: 'Đã tiêm', nen: 'bg-lien-la px-2 py-0.5' },
  DA_HUY: { ten: 'Đã hủy', nen: 'bg-lien-hong px-2 py-0.5' },
  VANG_MAT: { ten: 'Vắng mặt', nen: 'bg-lien-vang px-2 py-0.5' },
}

export default function NhanDangKy({ trangThai }: { trangThai: TrangThaiDangKy }) {
  return <span className={TRANG_THAI[trangThai].nen}>{TRANG_THAI[trangThai].ten}</span>
}
