import { Navigate, Outlet } from 'react-router-dom'
import { selectNguoiDung } from '@/lib/phienSlice'
import type { VaiTro } from '@/lib/vaiTro'
import { useAppSelector } from './hooks'

/** Chỉ để dẫn đường; quyền thật do backend kiểm tra. */
export default function ProtectedRoute({ vaiTro }: { vaiTro?: VaiTro[] }) {
  const nguoiDung = useAppSelector(selectNguoiDung)
  if (!nguoiDung) return <Navigate to="/dang-nhap" replace />
  if (nguoiDung.phaiDoiMatKhau) return <Navigate to="/doi-mat-khau" replace />
  if (vaiTro && !vaiTro.some((v) => nguoiDung.vaiTro.includes(v))) {
    return <p role="alert">Bạn không có quyền xem trang này.</p>
  }
  return <Outlet />
}
