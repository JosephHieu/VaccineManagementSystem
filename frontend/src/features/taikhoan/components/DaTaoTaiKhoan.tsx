import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DauTrang from '@/components/DauTrang'
import { cn } from '@/lib/cn'
import type { MatKhauTam } from '../types'
import MatKhauTamNotice from './MatKhauTamNotice'

export default function DaTaoTaiKhoan({ ketQua, veDanhSach }: { ketQua: MatKhauTam; veDanhSach: string }) {
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe="Đã tạo tài khoản" />
      <MatKhauTamNotice ketQua={ketQua} />
      <Link to={veDanhSach} className={cn(kieuNut(), 'mt-5')}>
        Về danh sách
      </Link>
    </div>
  )
}
