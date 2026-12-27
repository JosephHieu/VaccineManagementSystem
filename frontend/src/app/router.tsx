import { Navigate, Route, Routes } from 'react-router-dom'
import DangNhapPage from '@/features/auth/pages/DangNhapPage'
import DatLaiMatKhauPage from '@/features/auth/pages/DatLaiMatKhauPage'
import DoiMatKhauPage from '@/features/auth/pages/DoiMatKhauPage'
import QuenMatKhauPage from '@/features/auth/pages/QuenMatKhauPage'
import DanhSachKhachHangPage from '@/features/taikhoan/pages/DanhSachKhachHangPage'
import DanhSachTaiKhoanPage from '@/features/taikhoan/pages/DanhSachTaiKhoanPage'
import SuaTaiKhoanPage from '@/features/taikhoan/pages/SuaTaiKhoanPage'
import TaoKhachHangPage from '@/features/taikhoan/pages/TaoKhachHangPage'
import TaoTaiKhoanPage from '@/features/taikhoan/pages/TaoTaiKhoanPage'
import MainLayout from '@/layouts/MainLayout'
import PublicLayout from '@/layouts/PublicLayout'
import { selectNguoiDung } from '@/lib/phienSlice'
import { trangDau } from '@/lib/vaiTro'
import { useAppSelector } from './hooks'
import ProtectedRoute from './ProtectedRoute'
import TrangChuPage from './TrangChuPage'

function VeTrangDau() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  return <Navigate to={nguoiDung ? trangDau(nguoiDung.vaiTro) : '/dang-nhap'} replace />
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/dang-nhap" element={<DangNhapPage />} />
        <Route path="/quen-mat-khau" element={<QuenMatKhauPage />} />
        <Route path="/dat-lai-mat-khau" element={<DatLaiMatKhauPage />} />
      </Route>
      <Route element={<MainLayout />}>
        <Route path="/doi-mat-khau" element={<DoiMatKhauPage />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/trang-chu" element={<TrangChuPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['ADMIN']} />}>
          <Route path="/quan-tri/tai-khoan" element={<DanhSachTaiKhoanPage />} />
          <Route path="/quan-tri/tai-khoan/moi" element={<TaoTaiKhoanPage />} />
          <Route path="/quan-tri/tai-khoan/:ma" element={<SuaTaiKhoanPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['HO_TRO', 'ADMIN']} />}>
          <Route path="/ho-tro/khach-hang" element={<DanhSachKhachHangPage />} />
          <Route path="/ho-tro/khach-hang/moi" element={<TaoKhachHangPage />} />
        </Route>
      </Route>
      <Route path="*" element={<VeTrangDau />} />
    </Routes>
  )
}
