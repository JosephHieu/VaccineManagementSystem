import { TriangleAlert } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import { cn } from '@/lib/cn'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import type { PageResponse } from '@/lib/pageResponse'
import type { LichTiem } from '../types'

/** Số dòng hiện sẵn ở điện thoại, để không đẩy danh sách xuống quá sâu. */
const DONG_DAU = 2

/** Các đợt chưa bắt đầu mà kho chưa đủ liều còn hạn đến ngày tiêm (Q37). */
export default function PhieuThieuLieu({ trang }: { trang: PageResponse<LichTiem> }) {
  const [moHet, setMoHet] = useState(false)
  if (trang.totalItems === 0) return null
  return (
    <section className="self-start bg-lien-vang p-5">
      <h2 className="flex items-center gap-2 text-muc-lon">
        <TriangleAlert aria-hidden="true" className="size-5 shrink-0" strokeWidth={3} />
        Chưa đủ liều
      </h2>
      <p className="mt-1 tabular-nums">
        {dinhDangSo(trang.totalItems)} đợt tiêm
        {trang.totalItems > trang.items.length && `, đang hiện ${trang.items.length} đợt gần nhất`}
      </p>
      <ul>
        {trang.items.map((l, i) => (
          <li
            key={l.maLichTiem}
            className={cn(
              'flex gap-4 border-b-2 border-dashed border-muc/40 py-3 last:border-b-0 last:pb-0',
              !moHet && i >= DONG_DAU && 'max-md:hidden',
            )}
          >
            <p className="min-w-18 shrink-0 tabular-nums">
              <span className="block font-tieu-de text-so-lon font-bold">
                {dinhDangSo(l.soLuongNguoiTiem - l.soLieuConHan)}
              </span>
              liều thiếu
            </p>
            <div className="min-w-0 wrap-anywhere tabular-nums">
              <h3 className="font-sans text-chu-dam">{l.tenVacXin}</h3>
              <p>Ngày {dinhDangNgay(l.ngayTiem)}</p>
              <p>
                Cần {dinhDangSo(l.soLuongNguoiTiem)}, kho có {dinhDangSo(l.soLieuConHan)} liều còn hạn
              </p>
              <Link
                to={`/lich-tiem/${l.maLichTiem}`}
                aria-label={`Xem đợt thiếu liều ${l.tenVacXin} ngày ${dinhDangNgay(l.ngayTiem)}`}
                className={cn(kieuNut({ kieu: 'dong', co: 'dong' }), 'text-muc not-disabled:hover:text-muc')}
              >
                Xem đợt tiêm
              </Link>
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
