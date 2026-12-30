import { TriangleAlert, X } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import { cn } from '@/lib/cn'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import type { PageResponse } from '@/lib/pageResponse'
import type { LoVacXin } from '../types'
import { conLai } from './NhanTinhTrang'

const KIEU = {
  HET_HAN: { tieuDe: 'Hết hạn, cần hủy', nen: 'bg-lien-hong', BieuTuong: X },
  SAP_HET_HAN: { tieuDe: 'Sắp hết hạn, dùng trước', nen: 'bg-lien-vang', BieuTuong: TriangleAlert },
}

/** Số dòng hiện sẵn ở điện thoại, để không đẩy danh sách xuống quá sâu. */
const DONG_DAU = 2

const kieuLienKet = cn(kieuNut({ kieu: 'dong', co: 'dong' }), 'text-muc not-disabled:hover:text-muc')

interface Props {
  tinhTrang: keyof typeof KIEU
  trang: PageResponse<LoVacXin>
}

export default function PhieuCanXuLy({ tinhTrang, trang }: Props) {
  const [moHet, setMoHet] = useState(false)
  const { tieuDe, nen, BieuTuong } = KIEU[tinhTrang]
  if (trang.totalItems === 0) return null
  return (
    <section className={cn('self-start p-5', nen)}>
      <h2 className="flex items-center gap-2 text-muc-lon">
        <BieuTuong aria-hidden="true" className="size-5 shrink-0" strokeWidth={3} />
        {tieuDe}
      </h2>
      <p className="mt-1 tabular-nums">
        {dinhDangSo(trang.totalItems)} lô
        {trang.totalItems > trang.items.length && `, đang hiện ${trang.items.length} lô có hạn sớm nhất`}
      </p>
      <ul>
        {trang.items.map((l, i) => (
          <li
            key={l.maLo}
            className={cn(
              'flex gap-4 border-b-2 border-dashed border-muc/40 py-3 last:border-b-0 last:pb-0',
              !moHet && i >= DONG_DAU && 'max-md:hidden',
            )}
          >
            <p className="min-w-18 shrink-0 tabular-nums">
              <span className="block font-tieu-de text-so-lon font-bold">{dinhDangSo(l.soLuong)}</span>
              liều
            </p>
            <div className="min-w-0 wrap-anywhere tabular-nums">
              <h3 className="font-sans text-chu-dam">{l.tenVacXin}</h3>
              <p>Lô {l.soLo}</p>
              <p>{conLai(l.soNgayCon)}</p>
              <p>Hạn dùng {dinhDangNgay(l.hanSuDung)}</p>
              <div className="flex flex-wrap gap-x-5">
                <Link to={`/kho/lo/${l.maLo}`} aria-label={`Xem lô ${l.soLo}`} className={kieuLienKet}>
                  Xem lô
                </Link>
                {tinhTrang === 'HET_HAN' && (
                  <Link to={`/kho/lo/${l.maLo}/xuat`} aria-label={`Xuất lô ${l.soLo}`} className={kieuLienKet}>
                    Xuất lô
                  </Link>
                )}
              </div>
            </div>
          </li>
        ))}
      </ul>
      {!moHet && trang.items.length > DONG_DAU && (
        <Button kieu="phuTrenGiayMau" className="mt-3 md:hidden" onClick={() => setMoHet(true)}>
          Xem tất cả
        </Button>
      )}
    </section>
  )
}
