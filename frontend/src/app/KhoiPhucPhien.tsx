import type { ReactNode } from 'react'
import { KhoiLoi } from '@/components/ThongBaoLoi'
import { useKhoiPhucPhienMutation } from '@/lib/baseApi'
import { selectKhoiPhuc } from '@/lib/phienSlice'
import { useAppSelector } from './hooks'

/** Chờ biết có đang đăng nhập hay không rồi mới hiện trang. Store tự gọi lần đầu khi được tạo. */
export default function KhoiPhucPhien({ children }: { children: ReactNode }) {
  const khoiPhuc = useAppSelector(selectKhoiPhuc)
  const [thuLai, { isLoading }] = useKhoiPhucPhienMutation()

  if (khoiPhuc === 'DANG_TAI' || isLoading) return <main className="p-7">Đang tải…</main>
  if (khoiPhuc === 'LOI') {
    return (
      <main className="mx-auto max-w-xl px-4 py-10">
        <KhoiLoi thuLai={() => void thuLai()}>Không kết nối được máy chủ hoặc cơ sở dữ liệu.</KhoiLoi>
      </main>
    )
  }
  return children
}
