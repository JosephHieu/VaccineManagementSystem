import { dinhDangNgay, dinhDangTuoiHienTai } from '@/lib/dinhDang'
import { TEN_GIOI_TINH } from '../gioiTinh'
import type { HoSo } from '../types'

/** Mã BN là số lớn vì hay phải đọc qua điện thoại. */
export default function ThongTinHoSo({ hoSo: b }: { hoSo: HoSo }) {
  const thongTin = [
    ['Ngày sinh', `${dinhDangNgay(b.ngaySinh)} (${dinhDangTuoiHienTai(b.tuoiThang)})`],
    ['Giới tính', TEN_GIOI_TINH[b.gioiTinh]],
    ['Người giám hộ', b.nguoiGiamHo ?? 'Không có'],
    ['Điện thoại', b.sdt],
    ['Địa chỉ', b.diaChi],
  ]
  return (
    <>
      <p className="font-tieu-de text-so-lon font-bold text-than tabular-nums">{b.maHienThi}</p>
      <dl className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-2">
        {thongTin.map(([nhan, giaTri]) => (
          <div key={nhan} className="contents">
            <dt className="text-mo">{nhan}</dt>
            <dd className="wrap-anywhere tabular-nums">{giaTri}</dd>
          </div>
        ))}
      </dl>
    </>
  )
}
