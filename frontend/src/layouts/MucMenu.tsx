import { cva } from 'class-variance-authority'
import type { LucideIcon } from 'lucide-react'
import type { ComponentProps } from 'react'
import { NavLink } from 'react-router-dom'

const kieuMuc = cva(
  'flex w-full items-center font-tieu-de leading-none font-semibold -outline-offset-4 hover:bg-than-dam aria-[current]:bg-giay aria-[current]:text-than aria-[current]:outline-muc!',
  {
    variants: {
      kieu: {
        /** Thanh dưới ở điện thoại, thanh bên từ 768px. */
        thanh:
          'min-h-15 flex-col justify-center gap-1 px-1 py-2 text-center text-chu lg:min-h-13.5 lg:flex-row lg:justify-start lg:gap-3 lg:px-5 lg:text-left lg:text-menu',
        /** Dòng trong bảng "Thêm". */
        bang: 'min-h-13.5 gap-3 px-5 text-left text-menu',
      },
    },
    defaultVariants: { kieu: 'thanh' },
  },
)

interface Chung {
  nhan: string
  bieuTuong: LucideIcon
  kieu?: 'thanh' | 'bang'
}

function NoiDung({ nhan, bieuTuong: BieuTuong }: Chung) {
  return (
    <>
      <BieuTuong aria-hidden="true" className="size-5.5 shrink-0" />
      {nhan}
    </>
  )
}

/** Mục menu mở một trang. */
export function LienKetMenu({
  nhan,
  bieuTuong,
  kieu,
  ...lienKet
}: Chung & Omit<ComponentProps<typeof NavLink>, 'className' | 'children'>) {
  return (
    <NavLink {...lienKet} className={kieuMuc({ kieu })}>
      <NoiDung nhan={nhan} bieuTuong={bieuTuong} />
    </NavLink>
  )
}

/** Mục menu làm một việc ngay, ví dụ đăng xuất. */
export function NutMenu({
  nhan,
  bieuTuong,
  kieu,
  ...nut
}: Chung & Omit<ComponentProps<'button'>, 'className' | 'children'>) {
  return (
    <button type="button" {...nut} className={kieuMuc({ kieu })}>
      <NoiDung nhan={nhan} bieuTuong={bieuTuong} />
    </button>
  )
}
