import { Link } from 'react-router-dom'
import { useCapMatKhauTamMutation, useDanhSachTaiKhoanQuery, useDoiTrangThaiMutation } from '../api'
import DanhSachTaiKhoan from '../components/DanhSachTaiKhoan'
import type { TaiKhoan } from '../types'
import { useBoLocTaiKhoan } from '../useBoLocTaiKhoan'
import { xacNhanCapMatKhau, xacNhanKhoa } from '../xacNhan'

/** TK-03 */
export default function DanhSachTaiKhoanPage() {
  const loc = useBoLocTaiKhoan()
  const ketQua = useDanhSachTaiKhoanQuery(loc.boLoc, { refetchOnMountOrArgChange: true })
  const [capMatKhau, cap] = useCapMatKhauTamMutation()
  const [doiTrangThai, doi] = useDoiTrangThaiMutation()
  const dangGui = cap.isLoading || doi.isLoading

  function khiCapMatKhau(t: TaiKhoan) {
    if (!xacNhanCapMatKhau(t)) return
    doi.reset()
    void capMatKhau(t.maTaiKhoan)
  }

  function khiDoiTrangThai(t: TaiKhoan) {
    if (t.trangThai && !xacNhanKhoa(t)) return
    void doiTrangThai({ ma: t.maTaiKhoan, trangThai: !t.trangThai })
  }

  return (
    <DanhSachTaiKhoan
      tieuDe="Tài khoản"
      duongDanTao="/quan-tri/tai-khoan/moi"
      loc={loc}
      ketQua={ketQua}
      loiThaoTac={doi.error ?? cap.error}
      matKhauTam={cap.data}
      hienQuyen
      thaoTac={(t) => (
        <>
          <Link to={`/quan-tri/tai-khoan/${t.maTaiKhoan}`}>Sửa</Link>
          <button className="phu" disabled={dangGui} onClick={() => khiCapMatKhau(t)}>
            Đặt lại mật khẩu
          </button>
          <button className="phu" disabled={dangGui} onClick={() => khiDoiTrangThai(t)}>
            {t.trangThai ? 'Khóa' : 'Mở khóa'}
          </button>
        </>
      )}
    />
  )
}
