import { useEffect } from 'react'
import { useAppDispatch, useAppSelector } from '@/app/hooks'
import { anThongBao, selectThongBao } from '@/lib/thongBaoSlice'

const THOI_GIAN_HIEN = 5000

/** Thông báo ngắn sau khi làm xong một việc, tự ẩn. Vùng `status` luôn có sẵn để trình đọc màn hình đọc được. */
export default function ThongBaoNgan() {
  const thongBao = useAppSelector(selectThongBao)
  const dispatch = useAppDispatch()

  useEffect(() => {
    if (!thongBao) return
    const hen = setTimeout(() => dispatch(anThongBao()), THOI_GIAN_HIEN)
    return () => clearTimeout(hen)
  }, [thongBao, dispatch])

  return (
    <div
      role="status"
      className="pointer-events-none fixed inset-x-4 bottom-[calc(5rem+env(safe-area-inset-bottom))] z-10 md:right-6 md:bottom-6 md:left-auto md:max-w-md"
    >
      {thongBao && (
        <p key={thongBao.id} className="bg-muc px-5 py-3 font-semibold wrap-anywhere text-giay">
          {thongBao.noiDung}
        </p>
      )}
    </div>
  )
}
