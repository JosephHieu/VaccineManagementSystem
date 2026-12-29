import type { LoVacXin } from '../types'

/** Ví dụ "Quá hạn 15 ngày", "Còn 30 ngày". */
export function conLai(soNgayCon: number): string {
  if (soNgayCon < 0) return `Quá hạn ${-soNgayCon} ngày`
  return soNgayCon === 0 ? 'Hôm nay là ngày cuối' : `Còn ${soNgayCon} ngày`
}

/** Còn hạn là bình thường nên không tô màu. */
export default function NhanTinhTrang({ lo }: { lo: LoVacXin }) {
  switch (lo.tinhTrang) {
    case 'HET_HAN':
      return <span className="bg-lien-hong px-2 py-0.5">{conLai(lo.soNgayCon)}</span>
    case 'SAP_HET_HAN':
      return <span className="bg-lien-vang px-2 py-0.5">{conLai(lo.soNgayCon)}, sắp hết hạn</span>
    case 'HET_HANG':
      return <span className="font-semibold text-do">Hết hàng</span>
    case 'CON_HAN':
      return <span>Còn hạn</span>
  }
}
