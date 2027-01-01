import { useNavigate, useParams } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import DangTai from '@/components/DangTai'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useBenhNhanQuery, useSuaBenhNhanMutation } from '../api'
import BenhNhanForm from '../components/BenhNhanForm'

/** YT-02 */
export default function SuaBenhNhanPage() {
  const { ma = '' } = useParams()
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const { currentData, isFetching, error, refetch } = useBenhNhanQuery(ma, { refetchOnMountOrArgChange: true })
  const [sua, { isLoading, error: loiSua }] = useSuaBenhNhanMutation()
  const hoSo = `/y-te/benh-nhan/${ma}`

  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  // Form chỉ đọc giá trị ban đầu một lần, nên chờ dữ liệu mới nhất; khi đang lưu thì không gỡ form ra
  if (!currentData || (isFetching && !isLoading)) return <DangTai />
  return (
    <BenhNhanForm
      tieuDe="Sửa hồ sơ bệnh nhân"
      nutGui="Lưu"
      veTrang={hoSo}
      cu={currentData}
      dangGui={isLoading}
      loi={loiSua}
      onGui={async (body) => {
        const kq = await sua({ ma, body: { ...body, phienBan: currentData.phienBan } })
        if (kq.error) return kq.error
        dispatch(baoXong(`Đã lưu hồ sơ ${kq.data.maHienThi}`))
        await chuyenTrang(hoSo)
      }}
    />
  )
}
