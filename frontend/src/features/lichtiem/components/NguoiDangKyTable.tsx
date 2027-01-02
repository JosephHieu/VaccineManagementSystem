import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import { dinhDangNgay, dinhDangTuoiHienTai } from '@/lib/dinhDang'
import type { NguoiDangKy, TrangThaiDangKy } from '../types'

const O = 'xl:px-4 xl:py-1 xl:align-middle'

/** Đã đăng ký là bình thường nên không tô màu. */
const TRANG_THAI: Record<TrangThaiDangKy, { ten: string; nen?: string }> = {
  CHO_DAT_LICH: { ten: 'Chờ đặt lịch' },
  DA_DANG_KY: { ten: 'Đã đăng ký' },
  DA_TIEM: { ten: 'Đã tiêm', nen: 'bg-lien-la px-2 py-0.5' },
  DA_HUY: { ten: 'Đã hủy', nen: 'bg-lien-hong px-2 py-0.5' },
  VANG_MAT: { ten: 'Vắng mặt', nen: 'bg-lien-vang px-2 py-0.5' },
}

/** LT-02. Bảng từ 1200px, dưới đó là danh sách. Ghi rõ `role` vì đổi `display` làm mất ngữ nghĩa bảng. */
export default function NguoiDangKyTable({ items }: { items: NguoiDangKy[] }) {
  return (
    <table role="table" className="block w-full text-left xl:table">
      <thead role="rowgroup" className="sr-only xl:not-sr-only xl:table-header-group">
        <tr role="row" className="xl:h-11 xl:border-b-2 xl:border-muc *:px-4 *:font-semibold">
          <th role="columnheader">Mã</th>
          <th role="columnheader">Họ và tên</th>
          <th role="columnheader">Ngày sinh</th>
          <th role="columnheader">Tuổi vào ngày tiêm</th>
          <th role="columnheader">Điện thoại</th>
          <th role="columnheader">Trạng thái</th>
        </tr>
      </thead>
      <tbody role="rowgroup" className="grid gap-0.5 xl:table-row-group">
        {items.map((n) => (
          <tr
            key={n.maChiTietDkTiem}
            role="row"
            className="grid grid-cols-[minmax(0,1fr)_auto] gap-x-3 gap-y-1 bg-giay px-4 py-3 tabular-nums xl:table-row xl:border-b-2 xl:border-nen"
          >
            <td role="cell" className={`${O} col-start-2 row-start-1 pt-2.5 text-right whitespace-nowrap xl:pt-1 xl:text-left`}>
              {n.maHienThi}
            </td>
            <td role="cell" className={`${O} col-start-1 row-start-1 wrap-anywhere`}>
              <Link
                to={`/y-te/benh-nhan/${n.maBenhNhan}`}
                className={kieuNut({ kieu: 'dong', co: 'dong', className: 'text-chu-dam' })}
              >
                {n.tenBenhNhan}
              </Link>
              {n.nguoiGiamHo && (
                <span className="block text-chu-nho text-mo">Người giám hộ: {n.nguoiGiamHo}</span>
              )}
            </td>
            <td role="cell" className={`${O} whitespace-nowrap`}>
              {dinhDangNgay(n.ngaySinh)}
            </td>
            <td role="cell" className={`${O} text-right whitespace-nowrap xl:text-left`}>
              {dinhDangTuoiHienTai(n.tuoiThang)}
            </td>
            <td role="cell" className={`${O} whitespace-nowrap`}>
              {n.sdt}
            </td>
            <td role="cell" className={`${O} text-right whitespace-nowrap xl:text-left`}>
              <span className={TRANG_THAI[n.trangThai].nen}>{TRANG_THAI[n.trangThai].ten}</span>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
