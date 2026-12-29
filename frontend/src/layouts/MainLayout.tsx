import { Navigate, Outlet } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import TaiTrang from '@/components/TaiTrang'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import ThongBaoNgan from '@/components/ThongBaoNgan'
import { useDangXuatMutation } from '@/features/auth/api'
import { selectNguoiDung } from '@/lib/phienSlice'
import { MENU } from '@/lib/vaiTro'
import MenuChinh from './MenuChinh'

/** Khung của mọi trang sau đăng nhập; menu theo vai trò. */
export default function MainLayout() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  const [dangXuat, { isLoading, error }] = useDangXuatMutation()
  if (!nguoiDung) return <Navigate to="/dang-nhap" replace />

  const { maTaiKhoan, phaiDoiMatKhau, vaiTro, hoTen } = nguoiDung

  return (
    <div className="md:grid md:min-h-dvh md:grid-cols-[5rem_minmax(0,1fr)] lg:grid-cols-[13rem_minmax(0,1fr)]">
      <header className="tren-than fixed inset-x-0 bottom-0 z-10 pb-[env(safe-area-inset-bottom)] md:sticky md:top-0 md:flex md:h-dvh md:flex-col md:overflow-y-auto md:pb-0">
        <p className="hidden px-5 py-7 font-tieu-de text-muc-lon font-semibold lg:block">
          Trung&nbsp;tâm tiêm&nbsp;chủng
        </p>
        <MenuChinh
          chucNang={phaiDoiMatKhau ? [] : MENU.filter((m) => m.vaiTro.some((v) => vaiTro.includes(v)))}
          chiDangXuat={phaiDoiMatKhau}
          dangXuat={() => void dangXuat()}
          dangXuLy={isLoading}
        />
      </header>
      <main className="w-full max-w-350 px-4 pt-4 pb-28 md:px-6 md:pt-5 md:pb-10 lg:px-8">
        <p className="mb-3 text-chu-nho wrap-anywhere text-mo">Đang đăng nhập: {hoTen}</p>
        {error && (
          <div className="mb-5">
            <ThongBaoLoi loi={error} />
          </div>
        )}
        {/* Đổi người thì dựng lại trang, để form đang nhập dở không sang tay người khác */}
        <TaiTrang key={maTaiKhoan}>
          <Outlet />
        </TaiTrang>
      </main>
      <ThongBaoNgan />
    </div>
  )
}
