import { useTaoTaiKhoanMutation } from '../api'
import DaTaoTaiKhoan from '../components/DaTaoTaiKhoan'
import TaiKhoanForm from '../components/TaiKhoanForm'

const DANH_SACH = '/quan-tri/tai-khoan'

/** TK-03 */
export default function TaoTaiKhoanPage() {
  const [tao, { data, isLoading, error }] = useTaoTaiKhoanMutation()
  if (data) return <DaTaoTaiKhoan ketQua={data} veDanhSach={DANH_SACH} />
  return (
    <TaiKhoanForm
      tieuDe="Tạo tài khoản"
      nutGui="Tạo tài khoản"
      veDanhSach={DANH_SACH}
      dangGui={isLoading}
      loi={error}
      onGui={async (v) => (await tao(v)).error}
    />
  )
}
