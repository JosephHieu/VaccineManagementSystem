import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DauTrang from '@/components/DauTrang'
import ThongBaoLoi from '@/components/ThongBaoLoi'

/** Khách mở hồ sơ không có, hoặc không thuộc tài khoản mình (QT-09). */
export default function KhongMoDuocHoSo({ loi, thuLai }: { loi: unknown; thuLai: () => void }) {
  return (
    <div className="max-w-180">
      <DauTrang tieuDe="Hồ sơ" />
      <ThongBaoLoi loi={loi} thuLai={thuLai} />
      <Link to="/ho-so" className={kieuNut({ kieu: 'dong', co: 'dong', className: 'mt-3' })}>
        Về danh sách hồ sơ
      </Link>
    </div>
  )
}
