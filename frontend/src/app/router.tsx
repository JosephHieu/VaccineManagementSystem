import { lazy } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import MainLayout from '@/layouts/MainLayout'
import PublicLayout from '@/layouts/PublicLayout'
import { selectNguoiDung } from '@/lib/phienSlice'
import { trangDau } from '@/lib/vaiTro'
import { useAppSelector } from './hooks'
import ProtectedRoute from './ProtectedRoute'

// Mỗi trang một file riêng, để khách hàng không phải tải code của khu quản trị
const DangNhapPage = lazy(() => import('@/features/auth/pages/DangNhapPage'))
const DatLaiMatKhauPage = lazy(() => import('@/features/auth/pages/DatLaiMatKhauPage'))
const DoiMatKhauPage = lazy(() => import('@/features/auth/pages/DoiMatKhauPage'))
const QuenMatKhauPage = lazy(() => import('@/features/auth/pages/QuenMatKhauPage'))
const DanhSachKhachHangPage = lazy(() => import('@/features/taikhoan/pages/DanhSachKhachHangPage'))
const DanhSachTaiKhoanPage = lazy(() => import('@/features/taikhoan/pages/DanhSachTaiKhoanPage'))
const SuaTaiKhoanPage = lazy(() => import('@/features/taikhoan/pages/SuaTaiKhoanPage'))
const TaoKhachHangPage = lazy(() => import('@/features/taikhoan/pages/TaoKhachHangPage'))
const TaoTaiKhoanPage = lazy(() => import('@/features/taikhoan/pages/TaoTaiKhoanPage'))
const LichSuXuatPage = lazy(() => import('@/features/kho/pages/LichSuXuatPage'))
const NhaCungCapPage = lazy(() => import('@/features/kho/pages/NhaCungCapPage'))
const NhapLoPage = lazy(() => import('@/features/kho/pages/NhapLoPage'))
const SuaLoPage = lazy(() => import('@/features/kho/pages/SuaLoPage'))
const TonKhoPage = lazy(() => import('@/features/kho/pages/TonKhoPage'))
const XuatKhoPage = lazy(() => import('@/features/kho/pages/XuatKhoPage'))
const BenhNhanPage = lazy(() => import('@/features/benhnhan/pages/BenhNhanPage'))
const DanhSachBenhNhanPage = lazy(() => import('@/features/benhnhan/pages/DanhSachBenhNhanPage'))
const SuaBenhNhanPage = lazy(() => import('@/features/benhnhan/pages/SuaBenhNhanPage'))
const ThemBenhNhanPage = lazy(() => import('@/features/benhnhan/pages/ThemBenhNhanPage'))
const DanhSachHoSoPage = lazy(() => import('@/features/benhnhan/pages/DanhSachHoSoPage'))
const HoSoPage = lazy(() => import('@/features/benhnhan/pages/HoSoPage'))
const SuaLienHePage = lazy(() => import('@/features/benhnhan/pages/SuaLienHePage'))
const ThemHoSoPage = lazy(() => import('@/features/benhnhan/pages/ThemHoSoPage'))
const DanhSachLichTiemPage = lazy(() => import('@/features/lichtiem/pages/DanhSachLichTiemPage'))
const LichTiemPage = lazy(() => import('@/features/lichtiem/pages/LichTiemPage'))
const SuaLichTiemPage = lazy(() => import('@/features/lichtiem/pages/SuaLichTiemPage'))
const TaoLichTiemPage = lazy(() => import('@/features/lichtiem/pages/TaoLichTiemPage'))
const DanhMucVacXinPage = lazy(() => import('@/features/vacxin/pages/DanhMucVacXinPage'))
const LoaiVacXinPage = lazy(() => import('@/features/vacxin/pages/LoaiVacXinPage'))
const SuaVacXinPage = lazy(() => import('@/features/vacxin/pages/SuaVacXinPage'))
const ThemVacXinPage = lazy(() => import('@/features/vacxin/pages/ThemVacXinPage'))
const TraCuuVacXinPage = lazy(() => import('@/features/vacxin/pages/TraCuuVacXinPage'))
const DotTiemPage = lazy(() => import('@/features/lichtiem/pages/DotTiemPage'))
const DotTiemSapToiPage = lazy(() => import('@/features/lichtiem/pages/DotTiemSapToiPage'))
const LichHenPage = lazy(() => import('@/features/lichtiem/pages/LichHenPage'))
const TrangChuPage = lazy(() => import('./TrangChuPage'))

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
          <Route path="/vac-xin" element={<TraCuuVacXinPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['ADMIN']} />}>
          <Route path="/quan-tri/tai-khoan" element={<DanhSachTaiKhoanPage />} />
          <Route path="/quan-tri/tai-khoan/moi" element={<TaoTaiKhoanPage />} />
          <Route path="/quan-tri/tai-khoan/:ma" element={<SuaTaiKhoanPage />} />
          <Route path="/lich-tiem/moi" element={<TaoLichTiemPage />} />
          <Route path="/lich-tiem/:ma/sua" element={<SuaLichTiemPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['HO_TRO', 'ADMIN']} />}>
          <Route path="/ho-tro/khach-hang" element={<DanhSachKhachHangPage />} />
          <Route path="/ho-tro/khach-hang/moi" element={<TaoKhachHangPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['TAI_CHINH', 'ADMIN']} />}>
          <Route path="/tai-chinh/vac-xin" element={<DanhMucVacXinPage />} />
          <Route path="/tai-chinh/vac-xin/moi" element={<ThemVacXinPage />} />
          <Route path="/tai-chinh/vac-xin/loai" element={<LoaiVacXinPage />} />
          <Route path="/tai-chinh/vac-xin/:ma" element={<SuaVacXinPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['KHO', 'ADMIN']} />}>
          <Route path="/kho" element={<TonKhoPage />} />
          <Route path="/kho/nhap-lo" element={<NhapLoPage />} />
          <Route path="/kho/lo/:ma" element={<SuaLoPage />} />
          <Route path="/kho/lo/:ma/xuat" element={<XuatKhoPage />} />
          <Route path="/kho/phieu-xuat" element={<LichSuXuatPage />} />
          <Route path="/kho/nha-cung-cap" element={<NhaCungCapPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['Y_TE', 'ADMIN']} />}>
          <Route path="/y-te/benh-nhan" element={<DanhSachBenhNhanPage />} />
          <Route path="/y-te/benh-nhan/moi" element={<ThemBenhNhanPage />} />
          <Route path="/y-te/benh-nhan/:ma" element={<BenhNhanPage />} />
          <Route path="/y-te/benh-nhan/:ma/sua" element={<SuaBenhNhanPage />} />
          <Route path="/lich-tiem" element={<DanhSachLichTiemPage />} />
          <Route path="/lich-tiem/:ma" element={<LichTiemPage />} />
        </Route>
        <Route element={<ProtectedRoute vaiTro={['KHACH_HANG']} />}>
          <Route path="/ho-so" element={<DanhSachHoSoPage />} />
          <Route path="/ho-so/moi" element={<ThemHoSoPage />} />
          <Route path="/ho-so/:ma" element={<HoSoPage />} />
          <Route path="/ho-so/:ma/sua" element={<SuaLienHePage />} />
          <Route path="/dat-lich" element={<DotTiemSapToiPage />} />
          <Route path="/dat-lich/:ma" element={<DotTiemPage />} />
          <Route path="/lich-hen" element={<LichHenPage />} />
        </Route>
      </Route>
      <Route path="*" element={<VeTrangDau />} />
    </Routes>
  )
}
