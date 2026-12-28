import type { ReactNode } from 'react'
import { TEN_VAI_TRO } from '@/lib/vaiTro'
import type { TaiKhoan } from '../types'

interface Props {
  items: TaiKhoan[]
  hienQuyen?: boolean
  thaoTac: (t: TaiKhoan) => ReactNode
}

const O = 'xl:px-4 xl:py-2 xl:align-middle'

/** Bảng từ 1200px, dưới đó là danh sách. Ghi rõ `role` vì đổi `display` làm mất ngữ nghĩa bảng. */
export default function TaiKhoanTable({ items, hienQuyen = false, thaoTac }: Props) {
  return (
    <table role="table" className="block w-full text-left xl:table">
      <thead role="rowgroup" className="sr-only xl:not-sr-only xl:table-header-group">
        <tr role="row" className="xl:h-11 xl:border-b-2 xl:border-muc *:px-4 *:font-semibold">
          <th role="columnheader">Người dùng</th>
          <th role="columnheader">Email</th>
          {hienQuyen && <th role="columnheader">Quyền</th>}
          <th role="columnheader">Trạng thái</th>
          <th role="columnheader">Thao tác</th>
        </tr>
      </thead>
      <tbody role="rowgroup" className="grid gap-0.5 xl:table-row-group">
        {items.map((t) => (
          <tr
            key={t.maTaiKhoan}
            role="row"
            className="grid grid-cols-[minmax(0,1fr)_auto] gap-x-3 gap-y-1 bg-giay px-4 pt-3 pb-1 xl:table-row xl:border-b-2 xl:border-nen"
          >
            <td role="cell" className={`${O} wrap-anywhere`}>
              <span className="block text-chu-dam">{t.hoTen}</span>
              <span className="text-chu-nho text-mo">{t.tenDangNhap}</span>
            </td>
            <td role="cell" className={`${O} col-span-2 row-start-2 wrap-anywhere`}>
              {t.email}
            </td>
            {hienQuyen && (
              <td role="cell" className={`${O} col-span-2 text-chu-nho text-mo`}>
                {t.vaiTro.map((v) => TEN_VAI_TRO[v]).join(', ')}
              </td>
            )}
            <td role="cell" className={`${O} col-start-2 row-start-1 whitespace-nowrap`}>
              {t.trangThai ? 'Hoạt động' : <span className="bg-lien-hong px-2 py-0.5">Đã khóa</span>}
            </td>
            <td role="cell" className={`${O} col-span-2`}>
              <div className="flex flex-wrap gap-x-5 xl:flex-nowrap xl:whitespace-nowrap">{thaoTac(t)}</div>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
