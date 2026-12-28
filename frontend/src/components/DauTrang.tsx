import type { ReactNode } from 'react'

interface Props {
  tieuDe: string
  /** Một câu dưới tiêu đề, ví dụ "43 tài khoản". */
  tomTat?: string
  children?: ReactNode
}

/** Tiêu đề trang và câu tóm tắt bên trái, nút thao tác bên phải. */
export default function DauTrang({ tieuDe, tomTat, children }: Props) {
  return (
    <div className="mb-5 flex flex-wrap items-center justify-between gap-x-5 gap-y-3">
      <div className="min-w-0">
        <h1 className="text-trang text-than">{tieuDe}</h1>
        {tomTat && <p className="mt-1 text-mo tabular-nums">{tomTat}</p>}
      </div>
      {children}
    </div>
  )
}
