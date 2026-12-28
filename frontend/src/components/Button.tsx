import { cva, type VariantProps } from 'class-variance-authority'
import type { ComponentProps } from 'react'
import { cn } from '@/lib/cn'

/** Dùng trực tiếp cho `Link` có hình thức như nút. */
export const kieuNut = cva(
  'inline-flex items-center justify-center gap-2 font-semibold transition-colors duration-150 disabled:cursor-default disabled:opacity-50',
  {
    variants: {
      kieu: {
        chinh:
          'border-2 border-than bg-than text-giay not-disabled:hover:border-than-dam not-disabled:hover:bg-than-dam',
        phu: 'border-2 border-than bg-giay text-than not-disabled:hover:bg-nen',
        /** Trên giấy màu trạng thái. */
        phuTrenGiayMau: 'border-2 border-muc text-muc not-disabled:hover:bg-giay/50',
        /** Trong dòng của danh sách, hoặc liên kết đứng riêng. */
        dong: 'text-than underline underline-offset-4 not-disabled:hover:text-than-dam not-disabled:hover:decoration-2',
      },
      co: {
        thuong: 'min-h-11.5 px-5',
        lon: 'min-h-14.5 w-full px-5 text-chu-dam',
        dong: 'min-h-11 min-w-11 justify-start',
      },
    },
    defaultVariants: { kieu: 'chinh', co: 'thuong' },
  },
)

type Props = ComponentProps<'button'> & VariantProps<typeof kieuNut>

export default function Button({ kieu, co, className, ...nut }: Props) {
  return <button className={cn(kieuNut({ kieu, co }), className)} {...nut} />
}
