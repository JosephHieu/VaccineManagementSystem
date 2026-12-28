import { clsx, type ClassValue } from 'clsx'
import { extendTailwindMerge } from 'tailwind-merge'

// Khai báo tên cỡ chữ riêng, nếu không `text-chu` bị coi là màu và xóa mất `text-muc`
const merge = extendTailwindMerge({
  extend: { theme: { text: ['chu-nho', 'chu', 'chu-dam', 'menu', 'muc-lon', 'trang', 'so-lon', 'bien'] } },
})

/** Ghép class; class đứng sau thắng khi cùng một thuộc tính. */
export function cn(...lop: ClassValue[]) {
  return merge(clsx(lop))
}
