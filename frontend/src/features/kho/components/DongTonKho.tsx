import { ChevronDown } from 'lucide-react'
import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import { doTuoi } from '@/lib/doTuoi'
import type { LoVacXin, TonKho } from '../types'
import NhanTinhTrang from './NhanTinhTrang'

/** KHO-01: một vắc xin; mở ra thấy từng lô dưới đường xé. */
export default function DongTonKho({ tonKho: v }: { tonKho: TonKho }) {
  const con = v.tongConHan > 0
  return (
    <details className="group bg-giay">
      <summary className="grid cursor-pointer list-none grid-cols-[minmax(5.5rem,auto)_minmax(0,1fr)_auto] items-center gap-x-4 p-4 -outline-offset-4 md:grid-cols-[minmax(7rem,auto)_minmax(0,1fr)_auto] md:px-5 [&::-webkit-details-marker]:hidden">
        <p className="text-chu-nho tabular-nums">
          <span className={`block font-tieu-de text-so-lon font-bold ${con ? 'text-than' : 'text-do'}`}>
            {dinhDangSo(v.tongConHan)}
          </span>
          {con ? 'liều còn hạn' : 'hết hàng'}
        </p>
        <div className="min-w-0 wrap-anywhere">
          <h3 className="font-sans text-chu-dam">{v.tenVacXin}</h3>
          <p className="text-chu-nho text-mo">Phòng {v.phongNguaBenh}</p>
          <p className="text-chu-nho text-mo">
            {[v.loaiVacXin.tenLoaiVacXin, v.hamLuong, doTuoi(v)].filter(Boolean).join(' · ')}
          </p>
          {!v.trangThai && <p className="mt-1 inline-block bg-lien-hong px-2 py-0.5">Ngừng sử dụng</p>}
        </div>
        <ChevronDown
          aria-hidden="true"
          className="size-6 text-than transition-transform duration-150 group-open:rotate-180"
        />
      </summary>
      <div className="mx-4 border-t-2 border-dashed border-ke pb-2 md:mx-5">
        {v.cacLo.length === 0 ? (
          <p className="py-3">Chưa có lô nào.</p>
        ) : (
          <ul>
            {v.cacLo.map((l) => (
              <DongLo key={l.maLo} lo={l} />
            ))}
          </ul>
        )}
      </div>
    </details>
  )
}

function DongLo({ lo: l }: { lo: LoVacXin }) {
  return (
    <li className="grid grid-cols-[minmax(0,1fr)_auto] gap-x-4 border-b-2 border-dashed border-ke py-3 last:border-b-0">
      <div className="min-w-0 wrap-anywhere tabular-nums">
        <p className="font-semibold">Lô {l.soLo}</p>
        <p className="my-1">
          <NhanTinhTrang lo={l} />
        </p>
        <p>Hạn dùng {dinhDangNgay(l.hanSuDung)}</p>
        <p className="text-chu-nho text-mo">
          Nhận {dinhDangNgay(l.ngayNhan)} · {l.nuocSanXuat} · {l.tenNhaCungCap}
        </p>
      </div>
      <div className="flex flex-col items-end tabular-nums">
        <p className="text-chu-dam whitespace-nowrap">{dinhDangSo(l.soLuong)} liều</p>
        <Link
          to={`/kho/lo/${l.maLo}`}
          aria-label={`Sửa lô ${l.soLo}`}
          className={kieuNut({ kieu: 'dong', co: 'dong', className: 'justify-end' })}
        >
          Sửa lô
        </Link>
        {l.soLuong > 0 && (
          <Link
            to={`/kho/lo/${l.maLo}/xuat`}
            aria-label={`Xuất lô ${l.soLo}`}
            className={kieuNut({ kieu: 'dong', co: 'dong', className: 'justify-end' })}
          >
            Xuất lô
          </Link>
        )}
      </div>
    </li>
  )
}
