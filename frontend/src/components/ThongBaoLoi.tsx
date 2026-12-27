import { thanhLoiApi } from '@/lib/loiApi'

interface Props {
  /** `error` của hook RTK Query; không có thì không hiện gì. */
  loi: unknown
  thuLai?: () => void
}

export default function ThongBaoLoi({ loi, thuLai }: Props) {
  if (!loi) return null
  const { status, message, requestId } = thanhLoiApi(loi)
  return (
    <div role="alert">
      {message}
      {status >= 500 && requestId && <p>Mã lỗi để báo lại: {requestId}</p>}
      {thuLai && (
        <p>
          <button className="phu" onClick={thuLai}>
            Thử lại
          </button>
        </p>
      )}
    </div>
  )
}
