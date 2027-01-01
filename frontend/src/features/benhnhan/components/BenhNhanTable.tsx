import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import { dinhDangNgay, dinhDangTuoiHienTai } from '@/lib/dinhDang'
import { TEN_GIOI_TINH } from '../gioiTinh'
import type { BenhNhan } from '../types'

const O = 'xl:px-4 xl:py-1 xl:align-middle'

/** Bảng từ 1200px, dưới đó là danh sách. Ghi rõ `role` vì đổi `display` làm mất ngữ nghĩa bảng. */
export default function BenhNhanTable({ items }: { items: BenhNhan[] }) {
  return (
    <table role="table" className="block w-full text-left xl:table">
      <thead role="rowgroup" className="sr-only xl:not-sr-only xl:table-header-group">
        <tr role="row" className="xl:h-11 xl:border-b-2 xl:border-muc *:px-4 *:font-semibold">
          <th role="columnheader">Mã</th>
          <th role="columnheader">Họ và tên</th>
          <th role="columnheader">Ngày sinh</th>
          <th role="columnheader">Tuổi</th>
          <th role="columnheader">Giới tính</th>
          <th role="columnheader">Điện thoại</th>
        </tr>
      </thead>
      <tbody role="rowgroup" className="grid gap-0.5 xl:table-row-group">
        {items.map((b) => (
          <tr
            key={b.maBenhNhan}
            role="row"
            className="grid grid-cols-[minmax(0,1fr)_auto] gap-x-3 gap-y-1 bg-giay px-4 py-3 tabular-nums xl:table-row xl:border-b-2 xl:border-nen"
          >
            <td role="cell" className={`${O} col-start-2 row-start-1 pt-2.5 text-right whitespace-nowrap xl:pt-1 xl:text-left`}>
              {b.maHienThi}
            </td>
            <td role="cell" className={`${O} col-start-1 row-start-1 wrap-anywhere`}>
              <Link
                to={`/y-te/benh-nhan/${b.maBenhNhan}`}
                className={kieuNut({ kieu: 'dong', co: 'dong', className: 'text-chu-dam' })}
              >
                {b.tenBenhNhan}
              </Link>
              {b.nguoiGiamHo && (
                <span className="block text-chu-nho text-mo">Người giám hộ: {b.nguoiGiamHo}</span>
              )}
            </td>
            <td role="cell" className={`${O} whitespace-nowrap`}>
              {dinhDangNgay(b.ngaySinh)}
            </td>
            <td role="cell" className={`${O} text-right whitespace-nowrap xl:text-left`}>
              {dinhDangTuoiHienTai(b.tuoiThang)}
            </td>
            <td role="cell" className={O}>
              {TEN_GIOI_TINH[b.gioiTinh]}
            </td>
            <td role="cell" className={`${O} text-right whitespace-nowrap xl:text-left`}>
              {b.sdt}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
