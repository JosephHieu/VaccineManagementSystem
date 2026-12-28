import type { ReactNode } from 'react'

/** Tiêu đề trang bên trái, nút thao tác bên phải. */
export default function DauTrang({ tieuDe, children }: { tieuDe: string; children?: ReactNode }) {
  return (
    <div className="mb-5 flex flex-wrap items-center justify-between gap-x-5 gap-y-3">
      <h1 className="text-trang text-than">{tieuDe}</h1>
      {children}
    </div>
  )
}
