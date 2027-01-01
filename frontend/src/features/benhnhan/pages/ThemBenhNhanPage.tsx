import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useTaoBenhNhanMutation } from '../api'
import BenhNhanForm from '../components/BenhNhanForm'
import ChonTaiKhoan from '../components/ChonTaiKhoan'
import HopHoSoTrung from '../components/HopHoSoTrung'
import type { TaoBenhNhanInput } from '../types'
import { useChonTaiKhoan } from '../useChonTaiKhoan'

/** YT-02 */
export default function ThemBenhNhanPage() {
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const chon = useChonTaiKhoan()
  const [tao, { isLoading, error }] = useTaoBenhNhanMutation()
  const [coTheTrung, setCoTheTrung] = useState<TaoBenhNhanInput | null>(null)

  async function gui(v: TaoBenhNhanInput): Promise<unknown> {
    const kq = await tao(v)
    if (kq.error) {
      if (thanhLoiApi(kq.error).code === 'HO_SO_CO_THE_TRUNG') setCoTheTrung(v)
      return kq.error
    }
    dispatch(baoXong(`Đã tạo hồ sơ ${kq.data.maHienThi}`))
    await chuyenTrang(`/y-te/benh-nhan/${kq.data.maBenhNhan}`)
  }

  return (
    <>
      <BenhNhanForm
        tieuDe="Thêm bệnh nhân"
        nutGui="Tạo hồ sơ"
        veTrang="/y-te/benh-nhan"
        dangGui={isLoading}
        loi={error}
        onGui={async (v) => {
          if (!chon.sanSang()) return
          return gui({ ...v, maTaiKhoan: chon.khach?.maTaiKhoan ?? null, xacNhanKhongTrung: false })
        }}
      >
        <section className="grid gap-3 border-t-2 border-dashed border-ke pt-5">
          <h2 className="text-muc-lon">Tài khoản được xem hồ sơ</h2>
          <p className="text-chu-nho text-mo">Không bắt buộc. Có thể gắn sau.</p>
          <ChonTaiKhoan chon={chon} />
        </section>
      </BenhNhanForm>
      <HopHoSoTrung
        dangTao={coTheTrung}
        onDong={() => setCoTheTrung(null)}
        onVanTao={(v) => {
          setCoTheTrung(null)
          void gui({ ...v, xacNhanKhongTrung: true })
        }}
      />
    </>
  )
}
