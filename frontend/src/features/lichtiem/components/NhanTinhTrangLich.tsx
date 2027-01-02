import type { TinhTrangLich } from '../types'

/** Sắp tới là bình thường nên không có nhãn. */
export default function NhanTinhTrangLich({ tinhTrang }: { tinhTrang: TinhTrangLich }) {
  switch (tinhTrang) {
    case 'SAP_TOI':
      return null
    case 'DANG_DIEN_RA':
      return <span className="font-semibold">Đang diễn ra</span>
    case 'DA_KET_THUC':
      return <span className="bg-lien-la px-2 py-0.5">Đã kết thúc</span>
    case 'DA_HUY':
      return <span className="bg-lien-hong px-2 py-0.5">Đã hủy</span>
  }
}
