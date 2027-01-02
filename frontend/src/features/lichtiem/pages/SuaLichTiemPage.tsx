import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay } from '@/lib/dinhDang'
import { baoXong } from '@/lib/thongBaoSlice'
import { useLichTiemQuery, useSuaLichMutation } from '../api'
import ChuanBiForm from '../components/ChuanBiForm'
import LichTiemForm from '../components/LichTiemForm'
import type { LichTiem } from '../types'

/** LT-01 */
export default function SuaLichTiemPage() {
  const { ma = '' } = useParams()
  return <Sua key={ma} ma={ma} />
}

function Sua({ ma }: { ma: string }) {
  const { data, isFetching, error, refetch } = useLichTiemQuery(ma, { refetchOnMountOrArgChange: true })
  // Form chỉ đọc giá trị ban đầu một lần, nên chờ dữ liệu mới nhất; đã hiện thì tải lại cũng không gỡ ra
  const [daHien, setDaHien] = useState(false)
  if (!daHien && data && !isFetching && !error) setDaHien(true)

  if (!daHien && error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!daHien || !data) return <DangTai />
  return <NoiDung lichMoi={data} />
}

function NoiDung({ lichMoi }: { lichMoi: LichTiem }) {
  // Giữ bản lúc mở form, nhất là phiên bản, để không ghi đè thay đổi của người khác
  const [lich] = useState(lichMoi)
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const [sua, { isLoading, error }] = useSuaLichMutation()
  const chiTiet = `/lich-tiem/${lich.maLichTiem}`
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe="Sửa đợt tiêm" />
      {lich.tinhTrang === 'SAP_TOI' ? (
        <ChuanBiForm dangSua>
          <LichTiemForm
            nutGui="Lưu"
            veTrang={chiTiet}
            cu={lich}
            dangGui={isLoading}
            loi={error}
            onGui={async (body) => {
              const kq = await sua({ ma: lich.maLichTiem, body: { ...body, phienBan: lich.phienBan } })
              if (kq.error) return kq.error
              dispatch(baoXong(`Đã lưu đợt tiêm ngày ${dinhDangNgay(kq.data.ngayTiem)}`))
              await chuyenTrang(chiTiet)
            }}
          />
        </ChuanBiForm>
      ) : (
        <Phieu>
          <p>
            {lich.tinhTrang === 'DA_HUY' ? 'Đợt tiêm này đã bị hủy' : 'Đợt tiêm này đã bắt đầu'} nên không sửa được nữa.
          </p>
          <Link to={chiTiet} className={kieuNut({ className: 'justify-self-start' })}>
            Xem đợt tiêm
          </Link>
        </Phieu>
      )}
    </div>
  )
}
