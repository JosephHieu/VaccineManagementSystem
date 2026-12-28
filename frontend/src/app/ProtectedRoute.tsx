import { Navigate, Outlet } from 'react-router-dom'
import { KhoiLoi } from '@/components/ThongBaoLoi'
import { selectNguoiDung } from '@/lib/phienSlice'
import type { VaiTro } from '@/lib/vaiTro'
import { useAppSelector } from './hooks'

/** Chỉ để dẫn đường; quyền thật do backend kiểm tra. */
export default function ProtectedRoute({ vaiTro }: { vaiTro?: VaiTro[] }) {
  const nguoiDung = useAppSelector(selectNguoiDung)
  if (!nguoiDung) return <Navigate to="/dang-nhap" replace />
  if (nguoiDung.phaiDoiMatKhau) return <Navigate to="/doi-mat-khau" replace />
  if (vaiTro && !vaiTro.some((v) => nguoiDung.vaiTro.includes(v))) {
    return <KhoiLoi>Bạn không có quyền xem trang này.</KhoiLoi>
  }
  return <Outlet />
}
