import { Link, useParams } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import { useHoSoQuery } from '../api'
import DoiNguoi from '../components/DoiNguoi'
import KhongMoDuocHoSo from '../components/KhongMoDuocHoSo'
import ThongTinHoSo from '../components/ThongTinHoSo'
import type { HoSo } from '../types'

/** KH-03 */
export default function HoSoPage() {
  const { ma = '' } = useParams()
  const { currentData, error, refetch } = useHoSoQuery(ma, { refetchOnMountOrArgChange: true })
  if (error) return <KhongMoDuocHoSo loi={error} thuLai={() => void refetch()} />
  return (
    <div className="max-w-180">
      {/* Nằm ngoài phần đang tải, để đổi người xong thì ô chọn có lại ngay */}
      <DoiNguoi ma={ma} />
      {currentData ? <NoiDung hoSo={currentData} /> : <DangTai />}
    </div>
  )
}

function NoiDung({ hoSo: b }: { hoSo: HoSo }) {
  return (
    <div className="grid gap-5">
      <div className="wrap-anywhere">
        <DauTrang tieuDe={b.tenBenhNhan} />
        <Link to="/ho-so" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
          Về danh sách hồ sơ
        </Link>
      </div>
      <Phieu
        chan={
          <Link to={`/ho-so/${b.maBenhNhan}/sua`} className={kieuNut({ co: 'lon' })}>
            Sửa thông tin liên hệ
          </Link>
        }
      >
        <ThongTinHoSo hoSo={b} />
      </Phieu>
      {/* Giai đoạn 5 mới có dữ liệu. Không viết "chưa tiêm", vì có thể đã tiêm ở nơi khác */}
      <Phieu>
        <h2 className="text-muc-lon">Mũi đã tiêm</h2>
        <p>Hệ thống chưa ghi nhận mũi tiêm nào. Khi đi tiêm, hãy mang theo sổ tiêm giấy nếu có.</p>
      </Phieu>
    </div>
  )
}
