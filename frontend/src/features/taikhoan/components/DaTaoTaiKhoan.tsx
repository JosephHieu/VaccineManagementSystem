import { Link } from 'react-router-dom'
import type { MatKhauTam } from '../types'
import MatKhauTamNotice from './MatKhauTamNotice'

export default function DaTaoTaiKhoan({ ketQua, veDanhSach }: { ketQua: MatKhauTam; veDanhSach: string }) {
  return (
    <>
      <h1>Đã tạo tài khoản</h1>
      <MatKhauTamNotice ketQua={ketQua} />
      <Link to={veDanhSach}>Về danh sách</Link>
    </>
  )
}
