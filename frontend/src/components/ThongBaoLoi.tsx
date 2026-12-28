import { X } from 'lucide-react'
import type { ReactNode } from 'react'
import { thanhLoiApi } from '@/lib/loiApi'
import Button from './Button'

/** Khối giấy hồng, dùng khi có việc không làm được. */
export function KhoiLoi({ children, thuLai }: { children: ReactNode; thuLai?: () => void }) {
  return (
    <div role="alert" className="flex gap-3 bg-lien-hong px-4 py-3">
      <X aria-hidden="true" className="mt-0.5 size-5 shrink-0 text-do" strokeWidth={3} />
      <div className="min-w-0 wrap-anywhere">
        <div className="font-semibold text-do">{children}</div>
        {thuLai && (
          <Button kieu="phuTrenGiayMau" className="my-2" onClick={thuLai}>
            Thử lại
          </Button>
        )}
      </div>
    </div>
  )
}

interface Props {
  /** `error` của hook RTK Query; không có thì không hiện gì. */
  loi: unknown
  thuLai?: () => void
}

export default function ThongBaoLoi({ loi, thuLai }: Props) {
  if (!loi) return null
  const { status, message, requestId } = thanhLoiApi(loi)
  return (
    <KhoiLoi thuLai={thuLai}>
      {message}
      {status >= 500 && requestId && <p>Mã lỗi để báo lại: {requestId}</p>}
    </KhoiLoi>
  )
}
