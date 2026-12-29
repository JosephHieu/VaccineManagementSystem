import { useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import { baoXong } from '@/lib/thongBaoSlice'
import { useThemVacXinMutation } from '../api'
import VacXinForm from '../components/VacXinForm'

/** TC-01 */
export default function ThemVacXinPage() {
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const [them, { isLoading, error }] = useThemVacXinMutation()
  return (
    <VacXinForm
      tieuDe="Thêm vắc xin"
      nutGui="Thêm vắc xin"
      dangGui={isLoading}
      loi={error}
      onGui={async (body) => {
        const kq = await them(body)
        if (kq.error) return kq.error
        dispatch(baoXong(`Đã thêm vắc xin ${kq.data.maHienThi}`))
        await chuyenTrang('/tai-chinh/vac-xin')
      }}
    />
  )
}
