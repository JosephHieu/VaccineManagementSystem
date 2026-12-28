import { useState } from 'react'
import Button from '@/components/Button'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import { useCapMatKhauTamChoKhachMutation, useDanhSachKhachHangQuery } from '../api'
import DanhSachTaiKhoan from '../components/DanhSachTaiKhoan'
import type { TaiKhoan } from '../types'
import { useBoLocTaiKhoan } from '../useBoLocTaiKhoan'
import { hoiCapMatKhau } from '../xacNhan'

/** TK-04: xem, tạo và đặt lại mật khẩu. Sửa và khóa chỉ dành cho Admin. */
export default function DanhSachKhachHangPage() {
  const loc = useBoLocTaiKhoan()
  const ketQua = useDanhSachKhachHangQuery(loc.boLoc, { refetchOnMountOrArgChange: true })
  const [yeuCau, setYeuCau] = useState<YeuCauXacNhan | null>(null)
  const [capMatKhau, cap] = useCapMatKhauTamChoKhachMutation()

  function khiCapMatKhau(t: TaiKhoan) {
    setYeuCau(hoiCapMatKhau(t, () => void capMatKhau(t.maTaiKhoan)))
  }

  return (
    <>
      <DanhSachTaiKhoan
        tieuDe="Tài khoản khách hàng"
        duongDanTao="/ho-tro/khach-hang/moi"
        loc={loc}
        ketQua={ketQua}
        loiThaoTac={cap.error}
        matKhauTam={cap.data}
        thaoTac={(t) => (
          <Button kieu="dong" co="dong" disabled={cap.isLoading} onClick={() => khiCapMatKhau(t)}>
            Đặt lại mật khẩu
          </Button>
        )}
      />
      <HopXacNhan yeuCau={yeuCau} onDong={() => setYeuCau(null)} />
    </>
  )
}
