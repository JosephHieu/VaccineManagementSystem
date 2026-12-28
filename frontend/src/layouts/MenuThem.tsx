import { Ellipsis, X } from 'lucide-react'
import { Dialog } from 'radix-ui'
import type { ReactNode } from 'react'
import { NutMenu } from './MucMenu'

interface Props {
  /** Trang đang mở nằm trong bảng này. */
  dangMo: boolean
  /** Các `li`; bọc mục menu bằng `Dialog.Close` để bấm xong thì bảng đóng. */
  children: ReactNode
}

/** Nút "Thêm" ở thanh dưới, mở bảng trượt từ dưới lên. */
export default function MenuThem({ dangMo, children }: Props) {
  return (
    <Dialog.Root>
      <Dialog.Trigger asChild>
        <NutMenu nhan="Thêm" bieuTuong={Ellipsis} aria-current={dangMo ? 'true' : undefined} />
      </Dialog.Trigger>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-20 bg-muc/45" />
        <Dialog.Content
          aria-describedby={undefined}
          className="tren-than fixed inset-x-0 bottom-0 z-30 max-h-dvh animate-truot-len overflow-y-auto pb-[env(safe-area-inset-bottom)]"
        >
          <div className="flex items-center justify-between py-2 pl-5">
            <Dialog.Title className="text-muc-lon">Thêm</Dialog.Title>
            <Dialog.Close className="flex min-h-11 items-center gap-2 px-5 font-semibold -outline-offset-4">
              <X aria-hidden="true" className="size-5" />
              Đóng
            </Dialog.Close>
          </div>
          <ul>{children}</ul>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
