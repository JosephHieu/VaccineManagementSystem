import { useNavigate, useParams } from 'react-router-dom'
import DangTai from '@/components/DangTai'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useSuaTaiKhoanMutation, useTaiKhoanQuery } from '../api'
import TaiKhoanForm from '../components/TaiKhoanForm'

const DANH_SACH = '/quan-tri/tai-khoan'

/** TK-03 */
export default function SuaTaiKhoanPage() {
  const { ma = '' } = useParams()
  const chuyenTrang = useNavigate()
  const { currentData, isFetching, error, refetch } = useTaiKhoanQuery(ma, { refetchOnMountOrArgChange: true })
  const [sua, { isLoading, error: loiSua }] = useSuaTaiKhoanMutation()

  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  // Form chỉ đọc giá trị ban đầu một lần, nên chờ dữ liệu mới nhất; khi đang lưu thì không gỡ form ra
  if (!currentData || (isFetching && !isLoading)) return <DangTai />
  return (
    <TaiKhoanForm
      tieuDe="Sửa tài khoản"
      nutGui="Lưu"
      veDanhSach={DANH_SACH}
      cu={currentData}
      dangGui={isLoading}
      loi={loiSua}
      onGui={async (body) => {
        const kq = await sua({ ma, body: { ...body, phienBan: currentData.phienBan } })
        if (!kq.error) await chuyenTrang(DANH_SACH)
        return kq.error
      }}
    />
  )
}
