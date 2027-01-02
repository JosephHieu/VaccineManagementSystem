import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import { dinhDangNgay } from '@/lib/dinhDang'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useThemHoSoMutation } from '../api'
import BenhNhanForm from '../components/BenhNhanForm'
import type { ThemHoSoInput } from '../types'

/** KH-03 */
export default function ThemHoSoPage() {
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const [them, { isLoading, error }] = useThemHoSoMutation()
  const [xacNhan, setXacNhan] = useState<YeuCauXacNhan | null>(null)

  async function gui(v: ThemHoSoInput): Promise<unknown> {
    const kq = await them(v)
    if (kq.error) {
      if (thanhLoiApi(kq.error).code === 'HO_SO_CO_THE_TRUNG') {
        setXacNhan({
          tieuDe: 'Người này đã có hồ sơ?',
          noiDung: `Tài khoản của bạn đã có hồ sơ của ${v.tenBenhNhan}, sinh ngày ${dinhDangNgay(v.ngaySinh)}. Nếu là cùng một người, hãy dùng hồ sơ đã có để lịch sử tiêm không bị tách đôi.`,
          nut: 'Vẫn thêm hồ sơ mới',
          khiDongY: () => void gui({ ...v, xacNhanKhongTrung: true }),
        })
      }
      return kq.error
    }
    dispatch(baoXong(`Đã thêm hồ sơ của ${kq.data.tenBenhNhan}`))
    await chuyenTrang(`/ho-so/${kq.data.maBenhNhan}`)
  }

  return (
    <>
      <BenhNhanForm
        khuKhach
        tieuDe="Thêm hồ sơ"
        nutGui="Thêm hồ sơ"
        veTrang="/ho-so"
        dangGui={isLoading}
        loi={error}
        onGui={(v) => gui({ ...v, xacNhanKhongTrung: false })}
      />
      <HopXacNhan yeuCau={xacNhan} onDong={() => setXacNhan(null)} />
    </>
  )
}
