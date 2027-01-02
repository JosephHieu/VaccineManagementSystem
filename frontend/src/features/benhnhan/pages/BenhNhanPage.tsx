import { Link, useParams } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useBenhNhanQuery } from '../api'
import PhieuHoSoTrung from '../components/PhieuHoSoTrung'
import TaiKhoanDaGan from '../components/TaiKhoanDaGan'
import ThongTinHoSo from '../components/ThongTinHoSo'

/** YT-01 */
export default function BenhNhanPage() {
  const { ma = '' } = useParams()
  const { currentData: b, error, refetch } = useBenhNhanQuery(ma, { refetchOnMountOrArgChange: true })
  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!b) return <DangTai />

  return (
    <div className="grid max-w-xl gap-5">
      <div className="wrap-anywhere">
        <DauTrang tieuDe={b.tenBenhNhan} />
        <Link to="/y-te/benh-nhan" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
          Về danh sách bệnh nhân
        </Link>
      </div>
      <PhieuHoSoTrung benhNhan={b} />
      <Phieu
        chan={
          <Link to={`/y-te/benh-nhan/${b.maBenhNhan}/sua`} className={kieuNut()}>
            Sửa hồ sơ
          </Link>
        }
      >
        <ThongTinHoSo hoSo={b} />
      </Phieu>
      {/* Giai đoạn 5 mới có dữ liệu. Không viết "chưa tiêm", vì có thể đã tiêm mà chưa ghi vào hệ thống */}
      <Phieu>
        <h2 className="text-muc-lon">Mũi đã tiêm</h2>
        <p>Hệ thống chưa ghi nhận mũi tiêm nào. Hãy hỏi thêm sổ tiêm giấy.</p>
      </Phieu>
      <TaiKhoanDaGan benhNhan={b} />
    </div>
  )
}
