import type { ReactNode } from 'react'
import { useKhoiPhucPhienMutation } from '@/lib/baseApi'
import { selectKhoiPhuc } from '@/lib/phienSlice'
import { useAppSelector } from './hooks'

/** Chờ biết có đang đăng nhập hay không rồi mới hiện trang. Store tự gọi lần đầu khi được tạo. */
export default function KhoiPhucPhien({ children }: { children: ReactNode }) {
  const khoiPhuc = useAppSelector(selectKhoiPhuc)
  const [thuLai, { isLoading }] = useKhoiPhucPhienMutation()

  if (khoiPhuc === 'DANG_TAI' || isLoading) return <main>Đang tải…</main>
  if (khoiPhuc === 'LOI') {
    return (
      <main>
        <p role="alert">Không kết nối được máy chủ hoặc cơ sở dữ liệu.</p>
        <button onClick={() => void thuLai()}>Thử lại</button>
      </main>
    )
  }
  return children
}
