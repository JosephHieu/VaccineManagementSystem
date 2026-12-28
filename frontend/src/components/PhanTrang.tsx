import type { PageResponse } from '@/lib/pageResponse'
import Button from './Button'

interface Props {
  trang: Pick<PageResponse<unknown>, 'page' | 'totalPages' | 'totalItems'>
  donVi: string
  onChuyen: (page: number) => void
}

export default function PhanTrang({ trang: { page, totalPages, totalItems }, donVi, onChuyen }: Props) {
  return (
    <div className="mt-5 grid grid-cols-2 items-center gap-3 md:flex md:justify-between">
      <Button kieu="phu" disabled={page === 0} onClick={() => onChuyen(page - 1)}>
        Trang trước
      </Button>
      <span className="order-first col-span-2 text-center tabular-nums md:order-none">
        Trang {page + 1}/{totalPages} ({totalItems} {donVi})
      </span>
      <Button kieu="phu" disabled={page + 1 >= totalPages} onClick={() => onChuyen(page + 1)}>
        Trang sau
      </Button>
    </div>
  )
}
