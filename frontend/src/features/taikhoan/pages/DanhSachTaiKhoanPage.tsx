import { useState } from 'react'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import { useBoLoc } from '@/hooks/useBoLoc'
import { useCapMatKhauTamMutation, useDanhSachTaiKhoanQuery, useDoiTrangThaiMutation } from '../api'
import DanhSachTaiKhoan from '../components/DanhSachTaiKhoan'
import type { TaiKhoan } from '../types'
import { hoiCapMatKhau, hoiKhoa } from '../xacNhan'

/** TK-03 */
export default function DanhSachTaiKhoanPage() {
  const loc = useBoLoc('tuKhoa')
  const ketQua = useDanhSachTaiKhoanQuery(loc.boLoc, { refetchOnMountOrArgChange: true })
  const [yeuCau, setYeuCau] = useState<YeuCauXacNhan | null>(null)
  const [capMatKhau, cap] = useCapMatKhauTamMutation()
  const [doiTrangThai, doi] = useDoiTrangThaiMutation()
  const dangGui = cap.isLoading || doi.isLoading

  function khiCapMatKhau(t: TaiKhoan) {
    setYeuCau(
      hoiCapMatKhau(t, () => {
        doi.reset()
        void capMatKhau(t.maTaiKhoan)
      }),
    )
  }

  function khiDoiTrangThai(t: TaiKhoan) {
    const doiNgay = () => {
      // Chỉ bỏ lỗi cũ; mật khẩu tạm vừa cấp thì giữ lại vì không xem lại được
      if (cap.isError) cap.reset()
      void doiTrangThai({ ma: t.maTaiKhoan, trangThai: !t.trangThai })
    }
    if (t.trangThai) setYeuCau(hoiKhoa(t, doiNgay))
    else doiNgay()
  }

  return (
    <>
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
            <Link to={`/quan-tri/tai-khoan/${t.maTaiKhoan}`} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Sửa
            </Link>
            <Button kieu="dong" co="dong" disabled={dangGui} onClick={() => khiCapMatKhau(t)}>
              Đặt lại mật khẩu
            </Button>
            <Button kieu="dong" co="dong" disabled={dangGui} onClick={() => khiDoiTrangThai(t)}>
              {t.trangThai ? 'Khóa' : 'Mở khóa'}
            </Button>
          </>
        )}
      />
      <HopXacNhan yeuCau={yeuCau} onDong={() => setYeuCau(null)} />
    </>
  )
}
