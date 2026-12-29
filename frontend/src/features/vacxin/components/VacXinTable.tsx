import type { ReactNode } from 'react'
import { dinhDangTien } from '@/lib/dinhDang'
import { doTuoi } from '@/lib/doTuoi'
import type { VacXin } from '../types'

interface Props {
  items: VacXin[]
  thaoTac: (v: VacXin) => ReactNode
}

const O = 'xl:px-4 xl:py-2 xl:align-middle'
const O_PHU = `${O} col-span-2 text-chu-nho text-mo wrap-anywhere xl:text-chu xl:text-muc`

/** Bảng từ 1200px, dưới đó là danh sách. Ghi rõ `role` vì đổi `display` làm mất ngữ nghĩa bảng. */
export default function VacXinTable({ items, thaoTac }: Props) {
  return (
    <table role="table" className="block w-full text-left xl:table">
      <thead role="rowgroup" className="sr-only xl:not-sr-only xl:table-header-group">
        <tr role="row" className="xl:h-11 xl:border-b-2 xl:border-muc *:px-4 *:font-semibold">
          <th role="columnheader">Mã</th>
          <th role="columnheader">Vắc xin</th>
          <th role="columnheader">Loại</th>
          <th role="columnheader">Độ tuổi</th>
          <th role="columnheader" className="text-right">
            Giá
          </th>
          <th role="columnheader">Trạng thái</th>
          <th role="columnheader">Thao tác</th>
        </tr>
      </thead>
      <tbody role="rowgroup" className="grid gap-0.5 xl:table-row-group">
        {items.map((v) => (
          <tr
            key={v.maVacXin}
            role="row"
            className="grid grid-cols-[minmax(0,1fr)_auto] gap-x-3 gap-y-1 bg-giay px-4 pt-3 pb-1 xl:table-row xl:border-b-2 xl:border-nen"
          >
            <td role="cell" className={`${O} row-start-2 whitespace-nowrap text-mo tabular-nums`}>
              {v.maHienThi}
            </td>
            <td role="cell" className={`${O} col-start-1 row-start-1 wrap-anywhere`}>
              <span className="block text-chu-dam">{v.tenVacXin}</span>
              <span className="block text-chu-nho text-mo">
                Phòng {v.phongNguaBenh}
                {v.hamLuong && ` · ${v.hamLuong}`}
              </span>
            </td>
            <td role="cell" className={O_PHU}>
              {v.loaiVacXin.tenLoaiVacXin}
            </td>
            <td role="cell" className={O_PHU}>
              {doTuoi(v)}
            </td>
            <td
              role="cell"
              className={`${O} col-start-2 row-start-1 text-right text-chu-dam whitespace-nowrap tabular-nums`}
            >
              {dinhDangTien(v.donGia)}
            </td>
            <td role="cell" className={`${O} col-start-2 row-start-2 text-right whitespace-nowrap xl:text-left`}>
              {v.trangThai ? 'Đang dùng' : <span className="bg-lien-hong px-2 py-0.5">Ngừng sử dụng</span>}
            </td>
            <td role="cell" className={`${O} col-span-2`}>
              <div className="flex flex-wrap gap-x-5 xl:flex-nowrap xl:whitespace-nowrap">{thaoTac(v)}</div>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
