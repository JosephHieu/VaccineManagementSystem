import type { ReactNode } from 'react'

/** Tập phiếu ba liên: tờ trắng nằm trên hai tờ vàng, hồng. Chỉ dùng ở các trang trước đăng nhập. */
export default function TapPhieu({ children }: { children: ReactNode }) {
  return (
    <div data-giay className="relative text-muc">
      <div className="absolute inset-0 -translate-y-5 scale-x-92 bg-lien-hong md:translate-x-6 md:-translate-y-6 md:scale-x-100" />
      <div className="absolute inset-0 -translate-y-2.5 scale-x-96 bg-lien-vang md:translate-x-3 md:-translate-y-3 md:scale-x-100" />
      <div className="relative">{children}</div>
    </div>
  )
}
