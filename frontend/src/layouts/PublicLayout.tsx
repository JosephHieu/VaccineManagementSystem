import { Outlet } from 'react-router-dom'
import TaiTrang from '@/components/TaiTrang'
import TapPhieu from '@/components/TapPhieu'
import TrangThaiKetNoi from '@/components/TrangThaiKetNoi'

/** Trang trước đăng nhập: tập phiếu ba liên trên nền giấy than. */
export default function PublicLayout() {
  return (
    <main className="tren-than grid min-h-dvh content-start gap-10 px-4 py-7 md:grid-cols-[1fr_minmax(0,23rem)] md:content-center md:items-center md:gap-7 md:px-6 md:py-10 lg:grid-cols-[1fr_minmax(0,27.5rem)] lg:gap-10 lg:px-8">
      <div>
        <h1 className="text-bien">Trung&nbsp;tâm tiêm&nbsp;chủng</h1>
        <p className="mt-3 max-w-[30em] md:mt-5">
          Xem lịch tiêm, đăng ký và tra lại các mũi đã tiêm. Lần đầu đến tiêm, nhân viên tại quầy sẽ tạo tài khoản cho
          bạn.
        </p>
      </div>
      {/* Chừa chỗ cho hai tờ phía sau lệch lên trên và sang phải */}
      <div className="min-w-0 md:pt-6 md:pr-6">
        <TapPhieu>
          <TaiTrang>
            <Outlet />
          </TaiTrang>
        </TapPhieu>
        <TrangThaiKetNoi />
      </div>
    </main>
  )
}
