import { Component, Suspense, type ReactNode } from 'react'
import { useLocation } from 'react-router-dom'
import DangTai from './DangTai'
import { KhoiLoi } from './ThongBaoLoi'

/** Bao các trang tải bằng `lazy()`: hiện khối chờ, và báo lỗi khi không tải được thay vì để trắng trang. */
export default function TaiTrang({ children }: { children: ReactNode }) {
  const { pathname } = useLocation()
  return (
    // Đổi key để chuyển sang trang khác thì thoát khỏi trạng thái lỗi
    <BatLoi key={pathname}>
      <Suspense fallback={<DangTai />}>{children}</Suspense>
    </BatLoi>
  )
}

/** React chỉ bắt lỗi lúc render bằng class component. */
class BatLoi extends Component<{ children: ReactNode }, { coLoi: boolean }> {
  override state = { coLoi: false }

  static getDerivedStateFromError() {
    return { coLoi: true }
  }

  override render() {
    if (!this.state.coLoi) return this.props.children
    // `lazy()` nhớ lần tải hỏng, nên phải tải lại cả trang mới lấy được file mới
    return <KhoiLoi thuLai={() => window.location.reload()}>Không mở được trang này.</KhoiLoi>
  }
}
