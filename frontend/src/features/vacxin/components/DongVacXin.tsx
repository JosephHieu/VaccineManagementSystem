import { ChevronDown } from 'lucide-react'
import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import { dinhDangTien } from '@/lib/dinhDang'
import { doTuoi } from '@/lib/doTuoi'
import type { VacXinTraCuu } from '../types'

interface Props {
  vacXin: VacXinTraCuu
  /** Chỉ khách hàng tự đăng ký tiêm (KH-02). */
  dangKyDuoc: boolean
}

/** KH-01: một vắc xin; bấm vào để xem chi tiết dưới đường xé. */
export default function DongVacXin({ vacXin: v, dangKyDuoc }: Props) {
  const chiTiet = [
    ['Mã', v.maHienThi],
    ['Loại', v.loaiVacXin.tenLoaiVacXin],
    ['Hàm lượng', v.hamLuong],
    ['Độ tuổi tiêm', doTuoi(v)],
  ].filter(([, giaTri]) => giaTri)

  return (
    <div className="bg-giay">
      <details className="group">
        <summary className="flex cursor-pointer list-none items-center gap-3 p-5 -outline-offset-4 [&::-webkit-details-marker]:hidden">
          <div className="min-w-0 grow wrap-anywhere">
            <h2 className="font-sans text-chu-dam">{v.tenVacXin}</h2>
            <p className="text-mo">Phòng {v.phongNguaBenh}</p>
            <p className="mt-2 font-tieu-de text-so-lon font-bold text-than tabular-nums">{dinhDangTien(v.donGia)}</p>
          </div>
          <ChevronDown
            aria-hidden="true"
            className="size-6 shrink-0 text-than transition-transform duration-150 group-open:rotate-180"
          />
        </summary>
        <dl className="mx-5 grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-2 border-t-2 border-dashed border-ke py-5">
          {chiTiet.map(([nhan, giaTri]) => (
            <div key={nhan} className="contents">
              <dt className="text-mo">{nhan}</dt>
              <dd className="wrap-anywhere">{giaTri}</dd>
            </div>
          ))}
        </dl>
      </details>
      {dangKyDuoc && (
        <div className="px-5 pb-3">
          <Link
            to={`/dat-lich?maVacXin=${v.maVacXin}`}
            aria-label={`Đăng ký tiêm ${v.tenVacXin}`}
            className={kieuNut({ kieu: 'dong', co: 'dong' })}
          >
            Đăng ký tiêm
          </Link>
        </div>
      )}
    </div>
  )
}
