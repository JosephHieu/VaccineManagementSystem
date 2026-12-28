import type { ReactNode } from 'react'

/** Tờ phiếu trắng; `chan` là phần dưới đường xé. */
export default function Phieu({ children, chan }: { children: ReactNode; chan?: ReactNode }) {
  return (
    <div className="bg-giay">
      <div className="grid gap-5 p-5 md:p-7">{children}</div>
      {chan && (
        <div className="flex flex-wrap items-center gap-x-5 gap-y-2 border-t-2 border-dashed border-ke px-5 py-3 md:px-7">
          {chan}
        </div>
      )}
    </div>
  )
}
