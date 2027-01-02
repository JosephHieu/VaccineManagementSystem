import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import type { PageResponse } from '@/lib/pageResponse'
import Button from './Button'
import DangTai from './DangTai'
import PhanTrang from './PhanTrang'
import Phieu from './Phieu'
import ThongBaoLoi from './ThongBaoLoi'

interface Props<T> {
  /** Kết quả của hook RTK Query. */
  ketQua: { data?: PageResponse<T>; error?: unknown; refetch: () => unknown }
  /** Viết thường, ví dụ "vắc xin": dùng trong "Trang 1/3 (43 vắc xin)" và "Chưa có vắc xin nào". */
  donVi: string
  dangLoc: boolean
  xoaLoc: () => void
  onChuyen: (page: number) => void
  /** Bước tiếp theo khi chưa có dữ liệu nào. */
  goiYKhiTrong: ReactNode
  /** Khi lọc không ra kết quả. */
  goiYKhiLoc?: ReactNode
  children: (items: T[]) => ReactNode
}

/** Danh sách phân trang với đủ bốn trạng thái: đang tải, lỗi, trống, có dữ liệu. */
export default function DanhSachTrang<T>(p: Props<T>) {
  const { data, error, refetch } = p.ketQua
  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!data) return <DangTai />
  if (data.totalItems > 0 && data.items.length === 0) return <VeTrangCuoi trang={data} />
  if (data.totalItems > 0) {
    return (
      <>
        {p.children(data.items)}
        <PhanTrang trang={data} donVi={p.donVi} onChuyen={p.onChuyen} />
      </>
    )
  }
  return (
    <Phieu>
      <h2 className="text-muc-lon">{p.dangLoc ? `Không có ${p.donVi} nào khớp` : `Chưa có ${p.donVi} nào`}</h2>
      {p.dangLoc ? (
        <>
          <p>{p.goiYKhiLoc ?? 'Thử từ khác hoặc xem lại toàn bộ danh sách.'}</p>
          <Button kieu="phu" className="justify-self-start" onClick={p.xoaLoc}>
            Xóa bộ lọc
          </Button>
        </>
      ) : (
        <p>{p.goiYKhiTrong}</p>
      )}
    </Phieu>
  )
}

/** Trang trên URL không còn, ví dụ vừa xóa dòng cuối của trang cuối. */
function VeTrangCuoi({ trang }: { trang: PageResponse<unknown> }) {
  const thamSo = new URLSearchParams(useLocation().search)
  // URL đã đổi mà dữ liệu trang mới chưa về
  if (Number(thamSo.get('page')) !== trang.page) return <DangTai />
  thamSo.set('page', String(trang.totalPages - 1))
  return <Navigate replace to={{ search: thamSo.toString() }} />
}
