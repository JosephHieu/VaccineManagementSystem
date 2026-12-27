import type { ReactNode } from 'react'
import { TEN_VAI_TRO } from '@/lib/vaiTro'
import type { TaiKhoan } from '../types'

interface Props {
  items: TaiKhoan[]
  hienQuyen?: boolean
  thaoTac: (t: TaiKhoan) => ReactNode
}

export default function TaiKhoanTable({ items, hienQuyen = false, thaoTac }: Props) {
  return (
    <div className="bang">
      <table>
        <thead>
          <tr>
            <th>Tên đăng nhập</th>
            <th>Họ tên</th>
            <th>Email</th>
            {hienQuyen && <th>Quyền</th>}
            <th>Trạng thái</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          {items.map((t) => (
            <tr key={t.maTaiKhoan}>
              <td>{t.tenDangNhap}</td>
              <td>{t.hoTen}</td>
              <td>{t.email}</td>
              {hienQuyen && <td>{t.vaiTro.map((v) => TEN_VAI_TRO[v]).join(', ')}</td>}
              <td>{t.trangThai ? 'Hoạt động' : 'Đã khóa'}</td>
              <td className="thao-tac">{thaoTac(t)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
