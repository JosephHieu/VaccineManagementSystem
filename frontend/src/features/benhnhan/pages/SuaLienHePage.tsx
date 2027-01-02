import { useNavigate, useParams } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import DangTai from '@/components/DangTai'
import { baoXong } from '@/lib/thongBaoSlice'
import { useHoSoQuery, useSuaLienHeMutation } from '../api'
import KhongMoDuocHoSo from '../components/KhongMoDuocHoSo'
import LienHeForm from '../components/LienHeForm'

/** KH-03 */
export default function SuaLienHePage() {
  const { ma = '' } = useParams()
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const { currentData, isFetching, error, refetch } = useHoSoQuery(ma, { refetchOnMountOrArgChange: true })
  const [sua, { isLoading, error: loiSua }] = useSuaLienHeMutation()

  if (error) return <KhongMoDuocHoSo loi={error} thuLai={() => void refetch()} />
  // Form chỉ đọc giá trị ban đầu một lần, nên chờ dữ liệu mới nhất; khi đang lưu thì không gỡ form ra
  if (!currentData || (isFetching && !isLoading)) return <DangTai />
  return (
    <LienHeForm
      cu={currentData}
      dangGui={isLoading}
      loi={loiSua}
      onGui={async (body) => {
        const kq = await sua({ ma, body: { ...body, phienBan: currentData.phienBan } })
        if (kq.error) return kq.error
        dispatch(baoXong(`Đã lưu thông tin của ${kq.data.tenBenhNhan}`))
        await chuyenTrang(`/ho-so/${ma}`)
      }}
    />
  )
}
