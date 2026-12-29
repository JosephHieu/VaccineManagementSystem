import { useNavigate, useParams } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import DangTai from '@/components/DangTai'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useSuaVacXinMutation, useVacXinQuery } from '../api'
import VacXinForm from '../components/VacXinForm'

/** TC-01, gồm cả đổi giá. */
export default function SuaVacXinPage() {
  const { ma = '' } = useParams()
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const { currentData, isFetching, error, refetch } = useVacXinQuery(ma, { refetchOnMountOrArgChange: true })
  const [sua, { isLoading, error: loiSua }] = useSuaVacXinMutation()

  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  // Form chỉ đọc giá trị ban đầu một lần, nên chờ dữ liệu mới nhất; khi đang lưu thì không gỡ form ra
  if (!currentData || (isFetching && !isLoading)) return <DangTai />
  return (
    <VacXinForm
      tieuDe="Sửa vắc xin"
      nutGui="Lưu"
      cu={currentData}
      dangGui={isLoading}
      loi={loiSua}
      onGui={async (body) => {
        const kq = await sua({ ma, body: { ...body, phienBan: currentData.phienBan } })
        if (kq.error) return kq.error
        dispatch(baoXong(`Đã lưu vắc xin ${kq.data.maHienThi}`))
        await chuyenTrang('/tai-chinh/vac-xin')
      }}
    />
  )
}
