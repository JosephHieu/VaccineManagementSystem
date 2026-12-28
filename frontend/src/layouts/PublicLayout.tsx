import { Outlet } from 'react-router-dom'
import TrangThaiKetNoi from '@/components/TrangThaiKetNoi'

/** Trang trước đăng nhập: tập phiếu ba liên trên nền giấy than. */
export default function PublicLayout() {
  return (
    <main className="tren-than grid min-h-dvh content-start gap-x-14 gap-y-11 px-4 py-7 md:grid-cols-[1fr_minmax(0,23rem)] md:content-center md:items-center md:gap-x-8 md:p-10 lg:grid-cols-[1fr_minmax(0,27.5rem)] xl:px-20">
      <div>
        <h1 className="text-bien">Trung&nbsp;tâm tiêm&nbsp;chủng</h1>
        <p className="mt-3 max-w-[30em] md:mt-5">
          Xem lịch tiêm, đăng ký và tra lại các mũi đã tiêm. Lần đầu đến tiêm, nhân viên tại quầy sẽ tạo tài khoản cho
          bạn.
        </p>
      </div>
      <div className="min-w-0 md:pt-6 md:pr-6">
        <div data-giay className="relative text-muc">
          <div className="absolute inset-0 -translate-y-5 scale-x-92 bg-lien-hong md:translate-x-6 md:-translate-y-6 md:scale-x-100" />
          <div className="absolute inset-0 -translate-y-2.5 scale-x-96 bg-lien-vang md:translate-x-3 md:-translate-y-3 md:scale-x-100" />
          <div className="relative">
            <Outlet />
          </div>
        </div>
        <TrangThaiKetNoi />
      </div>
    </main>
  )
}
