import { AlertDialog } from 'radix-ui'
import type { ReactNode } from 'react'
import { useTraFocus } from '@/hooks/useTraFocus'
import { kieuNut } from './Button'
import { kieuChanHop, kieuHop, kieuNenHop } from './HopThoai'

export interface YeuCauXacNhan {
  tieuDe: string
  noiDung: ReactNode
  /** Nêu rõ việc sẽ làm, ví dụ "Khóa tài khoản". */
  nut: string
  khiDongY: () => void
}

/** Hỏi lại trước thao tác khó hoàn tác. Hộp mở khi có `yeuCau`. */
export default function HopXacNhan({ yeuCau, onDong }: { yeuCau: YeuCauXacNhan | null; onDong: () => void }) {
  const traFocus = useTraFocus()
  return (
    <AlertDialog.Root open={yeuCau !== null} onOpenChange={(mo) => !mo && onDong()}>
      <AlertDialog.Portal>
        <AlertDialog.Overlay className={kieuNenHop} />
        <AlertDialog.Content className={kieuHop} {...traFocus}>
          <AlertDialog.Title className="text-muc-lon">{yeuCau?.tieuDe}</AlertDialog.Title>
          <AlertDialog.Description asChild>
            <div className="mt-3 wrap-anywhere">{yeuCau?.noiDung}</div>
          </AlertDialog.Description>
          <div className={kieuChanHop}>
            <AlertDialog.Cancel className={kieuNut({ kieu: 'phu' })}>Không</AlertDialog.Cancel>
            <AlertDialog.Action className={kieuNut()} onClick={yeuCau?.khiDongY}>
              {yeuCau?.nut}
            </AlertDialog.Action>
          </div>
        </AlertDialog.Content>
      </AlertDialog.Portal>
    </AlertDialog.Root>
  )
}
