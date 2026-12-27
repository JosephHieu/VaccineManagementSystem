import type { PageResponse } from '@/lib/pageResponse'

interface Props {
  trang: Pick<PageResponse<unknown>, 'page' | 'totalPages' | 'totalItems'>
  donVi: string
  onChuyen: (page: number) => void
}

export default function PhanTrang({ trang: { page, totalPages, totalItems }, donVi, onChuyen }: Props) {
  return (
    <div className="phan-trang">
      <button className="phu" disabled={page === 0} onClick={() => onChuyen(page - 1)}>
        Trang trước
      </button>
      <span>
        Trang {page + 1}/{totalPages} ({totalItems} {donVi})
      </span>
      <button className="phu" disabled={page + 1 >= totalPages} onClick={() => onChuyen(page + 1)}>
        Trang sau
      </button>
    </div>
  )
}
