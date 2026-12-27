import { Link, Navigate, NavLink, Outlet } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useDangXuatMutation } from '@/features/auth/api'
import { selectNguoiDung } from '@/lib/phienSlice'
import { MENU } from '@/lib/vaiTro'

/** Trang sau đăng nhập; menu theo vai trò. */
export default function MainLayout() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  const [dangXuat, { isLoading, error }] = useDangXuatMutation()
  if (!nguoiDung) return <Navigate to="/dang-nhap" replace />

  return (
    <>
      <header>
        <strong>Quản lý tiêm chủng</strong>
        <nav aria-label="Chức năng">
          {!nguoiDung.phaiDoiMatKhau &&
            MENU.filter((m) => nguoiDung.vaiTro.includes(m.vaiTro)).map((m) => (
              <NavLink key={m.duongDan} to={m.duongDan}>
                {m.nhan}
              </NavLink>
            ))}
        </nav>
        <span>{nguoiDung.hoTen}</span>
        {!nguoiDung.phaiDoiMatKhau && <Link to="/doi-mat-khau">Đổi mật khẩu</Link>}
        <button className="phu" onClick={() => void dangXuat()} disabled={isLoading}>
          Đăng xuất
        </button>
      </header>
      <main>
        <ThongBaoLoi loi={error} />
        <Outlet />
      </main>
    </>
  )
}
