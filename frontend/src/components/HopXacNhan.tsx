import { AlertDialog } from 'radix-ui'
import { useRef } from 'react'
import { kieuNut } from './Button'

export interface YeuCauXacNhan {
  tieuDe: string
  noiDung: string
  /** Nêu rõ việc sẽ làm, ví dụ "Khóa tài khoản". */
  nut: string
  khiDongY: () => void
}

/** Hỏi lại trước thao tác khó hoàn tác. Hộp mở khi có `yeuCau`. */
export default function HopXacNhan({ yeuCau, onDong }: { yeuCau: YeuCauXacNhan | null; onDong: () => void }) {
  const nutDaMo = useRef<Element | null>(null)
  return (
    <AlertDialog.Root open={yeuCau !== null} onOpenChange={(mo) => !mo && onDong()}>
      <AlertDialog.Portal>
        <AlertDialog.Overlay className="fixed inset-0 z-20 bg-muc/45" />
        <AlertDialog.Content
          className="fixed inset-x-0 bottom-0 z-30 max-h-dvh overflow-y-auto bg-giay p-5 md:inset-x-auto md:top-1/2 md:bottom-auto md:left-1/2 md:w-md md:-translate-1/2 md:p-7"
          // Hộp không có nút mở cố định nên tự trả focus về nút vừa bấm
          onOpenAutoFocus={() => {
            nutDaMo.current = document.activeElement
          }}
          onCloseAutoFocus={(e) => {
            e.preventDefault()
            if (nutDaMo.current instanceof HTMLElement) nutDaMo.current.focus()
          }}
        >
          <AlertDialog.Title className="text-muc-lon">{yeuCau?.tieuDe}</AlertDialog.Title>
          <AlertDialog.Description className="mt-3 wrap-anywhere">{yeuCau?.noiDung}</AlertDialog.Description>
          <div className="mt-5 flex flex-wrap gap-3 border-t-2 border-dashed border-ke pt-5 *:flex-1">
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
