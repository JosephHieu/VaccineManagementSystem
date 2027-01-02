import { TriangleAlert } from 'lucide-react'
import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { cn } from '@/lib/cn'
import { useHoSoTrungQuery } from '../api'
import type { BenhNhan } from '../types'

/**
 * Q30: khách tự thêm hồ sơ thì không được báo trùng với hồ sơ ngoài tài khoản, nên nhân viên y tế phải thấy ở đây.
 * Không tải được thì phải báo, để không bị hiểu là không có hồ sơ trùng.
 */
export default function PhieuHoSoTrung({ benhNhan }: { benhNhan: BenhNhan }) {
  const { currentData, error, refetch } = useHoSoTrungQuery(
    { tenBenhNhan: benhNhan.tenBenhNhan, ngaySinh: benhNhan.ngaySinh },
    { refetchOnMountOrArgChange: true },
  )
  if (error) {
    return (
      <section className="grid gap-2">
        <p className="font-semibold">Chưa kiểm tra được có hồ sơ nào trùng hay không</p>
        <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
      </section>
    )
  }
  const khac = currentData?.items.filter((b) => b.maBenhNhan !== benhNhan.maBenhNhan) ?? []
  if (khac.length === 0) return null
  return (
    <section className="bg-lien-vang p-5 md:px-7">
      <h2 className="flex items-center gap-2 text-muc-lon">
        <TriangleAlert aria-hidden="true" className="size-5 shrink-0" strokeWidth={3} />
        Có hồ sơ khác cùng họ tên và ngày sinh
      </h2>
      <p className="mt-2">
        Thông tin trong hồ sơ có thể do khách tự nhập, nên trùng nhau chưa chắc là cùng một người. Chỉ gắn tài khoản của
        khách vào hồ sơ khác sau khi đã xem giấy tờ của bệnh nhân hoặc người giám hộ.
      </p>
      <ul>
        {khac.map((b) => (
          <li
            key={b.maBenhNhan}
            className="border-b-2 border-dashed border-muc/40 py-2 wrap-anywhere last:border-b-0 last:pb-0"
          >
            <Link
              to={`/y-te/benh-nhan/${b.maBenhNhan}`}
              className={cn(kieuNut({ kieu: 'dong', co: 'dong' }), 'text-muc not-disabled:hover:text-muc')}
            >
              Xem hồ sơ {b.maHienThi}
            </Link>
            <p className="tabular-nums">
              {b.nguoiGiamHo && `Người giám hộ: ${b.nguoiGiamHo} · `}
              {b.sdt}
            </p>
            <p>{b.daGanTaiKhoan ? 'Đã gắn với một tài khoản khách' : 'Chưa gắn tài khoản nào'}</p>
          </li>
        ))}
      </ul>
    </section>
  )
}
