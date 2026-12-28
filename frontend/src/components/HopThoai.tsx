import { Dialog } from 'radix-ui'
import type { ReactNode } from 'react'
import { useTraFocus } from '@/hooks/useTraFocus'

export const kieuNenHop = 'fixed inset-0 z-20 bg-muc/45'
/** Trượt từ dưới lên ở điện thoại, nằm giữa màn hình từ 768px. */
export const kieuHop =
  'fixed inset-x-0 bottom-0 z-30 max-h-dvh overflow-y-auto bg-giay p-5 md:inset-x-auto md:top-1/2 md:bottom-auto md:left-1/2 md:w-md md:-translate-1/2 md:p-7'
export const kieuChanHop = 'mt-5 flex flex-wrap gap-3 border-t-2 border-dashed border-ke pt-5 *:flex-1'

interface Props {
  mo: boolean
  onDong: () => void
  tieuDe: string
  children: ReactNode
}

/** Hộp chứa form ngắn. Hỏi lại trước khi làm thì dùng HopXacNhan. */
export default function HopThoai({ mo, onDong, tieuDe, children }: Props) {
  const traFocus = useTraFocus()
  return (
    <Dialog.Root open={mo} onOpenChange={(m) => !m && onDong()}>
      <Dialog.Portal>
        <Dialog.Overlay className={kieuNenHop} />
        <Dialog.Content aria-describedby={undefined} className={kieuHop} {...traFocus}>
          <Dialog.Title className="mb-5 text-muc-lon">{tieuDe}</Dialog.Title>
          {children}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
