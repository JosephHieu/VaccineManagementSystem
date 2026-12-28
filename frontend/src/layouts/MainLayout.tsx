import { KeyRound, LogOut } from 'lucide-react'
import { Navigate, NavLink, Outlet } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useDangXuatMutation } from '@/features/auth/api'
import { selectNguoiDung } from '@/lib/phienSlice'
import { MENU } from '@/lib/vaiTro'

const MUC_MENU =
  'flex min-h-15 w-full flex-col items-center justify-center gap-1 px-1 py-2 text-center font-tieu-de text-chu leading-none font-semibold -outline-offset-4 hover:bg-than-dam aria-[current=page]:bg-giay aria-[current=page]:text-than aria-[current=page]:outline-muc! lg:min-h-13.5 lg:flex-row lg:justify-start lg:gap-3 lg:px-5 lg:text-left lg:text-menu'

/** Trang sau đăng nhập; menu theo vai trò: thanh dưới ở điện thoại, thanh bên từ 768px. */
export default function MainLayout() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  const [dangXuat, { isLoading, error }] = useDangXuatMutation()
  if (!nguoiDung) return <Navigate to="/dang-nhap" replace />

  const menu = nguoiDung.phaiDoiMatKhau ? [] : MENU.filter((m) => nguoiDung.vaiTro.includes(m.vaiTro))

  return (
    <div className="md:grid md:min-h-dvh md:grid-cols-[5rem_minmax(0,1fr)] lg:grid-cols-[13rem_minmax(0,1fr)]">
      <header className="tren-than fixed inset-x-0 bottom-0 z-10 pb-[env(safe-area-inset-bottom)] md:sticky md:top-0 md:flex md:h-dvh md:flex-col md:overflow-y-auto md:pb-0">
        <p className="hidden px-5 py-7 font-tieu-de text-muc-lon font-semibold lg:block">
          Trung&nbsp;tâm tiêm&nbsp;chủng
        </p>
        <nav aria-label="Chức năng" className="md:grow">
          <ul className="flex *:flex-1 md:h-full md:flex-col md:*:flex-none">
            {menu.map(({ duongDan, nhan, bieuTuong: BieuTuong }) => (
              <li key={duongDan}>
                <NavLink to={duongDan} className={MUC_MENU}>
                  <BieuTuong aria-hidden="true" className="size-5.5 shrink-0" />
                  {nhan}
                </NavLink>
              </li>
            ))}
            {!nguoiDung.phaiDoiMatKhau && (
              <li className="md:mt-auto">
                <NavLink to="/doi-mat-khau" className={MUC_MENU}>
                  <KeyRound aria-hidden="true" className="size-5.5 shrink-0" />
                  Đổi mật khẩu
                </NavLink>
              </li>
            )}
            <li className={nguoiDung.phaiDoiMatKhau ? 'md:mt-auto' : undefined}>
              <button className={MUC_MENU} onClick={() => void dangXuat()} disabled={isLoading}>
                <LogOut aria-hidden="true" className="size-5.5 shrink-0" />
                Đăng xuất
              </button>
            </li>
          </ul>
        </nav>
      </header>
      <main className="w-full max-w-350 px-4 pt-4 pb-28 md:px-6 md:pt-5 md:pb-10 lg:px-8">
        <p className="mb-3 text-chu-nho wrap-anywhere text-mo">Đang đăng nhập: {nguoiDung.hoTen}</p>
        {error && (
          <div className="mb-5">
            <ThongBaoLoi loi={error} />
          </div>
        )}
        <Outlet />
      </main>
    </div>
  )
}
