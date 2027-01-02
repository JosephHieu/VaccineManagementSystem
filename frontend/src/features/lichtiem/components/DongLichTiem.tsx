import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import { thieuLieu } from '../thieuLieu'
import type { LichTiem } from '../types'
import NhanTinhTrangLich from './NhanTinhTrangLich'

/** LT-01: một đợt tiêm, ngày và tháng là số lớn. */
export default function DongLichTiem({ lich: l }: { lich: LichTiem }) {
  const ngay = dinhDangNgay(l.ngayTiem)
  return (
    <li className="grid grid-cols-[minmax(5.5rem,auto)_minmax(0,1fr)] gap-x-4 bg-giay p-4 md:grid-cols-[minmax(7rem,auto)_minmax(0,1fr)_auto] md:px-5">
      <p className="text-chu-nho tabular-nums">
        <span className="block font-tieu-de text-so-lon font-bold text-than">{ngay.slice(0, 5)}</span>
        {ngay.slice(6)}
      </p>
      <div className="min-w-0 wrap-anywhere">
        <h3 className="font-sans">
          <Link
            to={`/lich-tiem/${l.maLichTiem}`}
            aria-label={`Xem đợt tiêm ${l.tenVacXin} ngày ${ngay}`}
            className={kieuNut({ kieu: 'dong', co: 'dong', className: 'text-chu-dam' })}
          >
            {l.tenVacXin}
          </Link>
        </h3>
        <p className="tabular-nums">
          {l.gioBatDau} đến {l.gioKetThuc}
        </p>
        <p className="text-chu-nho text-mo">{l.diaDiem}</p>
      </div>
      <div className="col-start-2 mt-1 flex flex-wrap items-center gap-x-4 gap-y-1 md:col-start-3 md:mt-0 md:flex-col md:items-end md:justify-center">
        {l.tinhTrang !== 'DA_HUY' && (
          <p className="whitespace-nowrap tabular-nums">
            <strong>
              {dinhDangSo(l.soDangKy)}/{dinhDangSo(l.soLuongNguoiTiem)}
            </strong>{' '}
            đã đăng ký
          </p>
        )}
        <NhanTinhTrangLich tinhTrang={l.tinhTrang} />
        {thieuLieu(l) && <span className="bg-lien-vang px-2 py-0.5">Chưa đủ liều</span>}
        {l.tinhTrang === 'SAP_TOI' && !l.vacXinDangDung && (
          <span className="bg-lien-hong px-2 py-0.5">Vắc xin ngừng sử dụng</span>
        )}
      </div>
    </li>
  )
}
