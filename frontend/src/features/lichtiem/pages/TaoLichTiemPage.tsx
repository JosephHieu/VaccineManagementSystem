import { useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import DauTrang from '@/components/DauTrang'
import { dinhDangNgay } from '@/lib/dinhDang'
import { baoXong } from '@/lib/thongBaoSlice'
import { useTaoLichMutation } from '../api'
import ChuanBiForm from '../components/ChuanBiForm'
import LichTiemForm from '../components/LichTiemForm'

/** LT-01 */
export default function TaoLichTiemPage() {
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const [tao, { isLoading, error }] = useTaoLichMutation()
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe="Tạo đợt tiêm" />
      <ChuanBiForm>
        <LichTiemForm
          nutGui="Tạo đợt tiêm"
          veTrang="/lich-tiem"
          dangGui={isLoading}
          loi={error}
          onGui={async (body) => {
            const kq = await tao(body)
            if (kq.error) return kq.error
            dispatch(baoXong(`Đã tạo đợt tiêm ngày ${dinhDangNgay(kq.data.ngayTiem)}`))
            await chuyenTrang(`/lich-tiem/${kq.data.maLichTiem}`)
          }}
        />
      </ChuanBiForm>
    </div>
  )
}
