import { useState } from 'react'
import { useAppDispatch } from '@/app/hooks'
import Button from '@/components/Button'
import HopThoai, { kieuChanHop } from '@/components/HopThoai'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useGanTaiKhoanMutation } from '../api'
import type { BenhNhanChiTiet } from '../types'
import { useChonTaiKhoan } from '../useChonTaiKhoan'
import ChonTaiKhoan from './ChonTaiKhoan'

/** Q25: ai được xem hồ sơ này. */
export default function TaiKhoanDaGan({ benhNhan: b }: { benhNhan: BenhNhanChiTiet }) {
  const [go, { isLoading, error }] = useGanTaiKhoanMutation()
  const [dangChon, setDangChon] = useState(false)
  const [yeuCau, setYeuCau] = useState<YeuCauXacNhan | null>(null)
  const dispatch = useAppDispatch()
  const tk = b.taiKhoan

  async function goNgay(hoTen: string) {
    const kq = await go({ ma: b.maBenhNhan, body: { maTaiKhoan: null, phienBan: b.phienBan } })
    if (!kq.error) dispatch(baoXong(`Đã gỡ tài khoản của ${hoTen}`))
  }

  return (
    <Phieu
      chan={
        <>
          <Button kieu="phu" onClick={() => setDangChon(true)}>
            {tk ? 'Đổi tài khoản' : 'Gắn tài khoản'}
          </Button>
          {tk && (
            <Button
              kieu="dong"
              co="dong"
              disabled={isLoading}
              onClick={() =>
                setYeuCau({
                  tieuDe: 'Gỡ tài khoản khỏi hồ sơ?',
                  noiDung: `${tk.hoTen} (${tk.tenDangNhap}) sẽ không còn xem được hồ sơ của ${b.tenBenhNhan}. Hồ sơ vẫn giữ nguyên.`,
                  nut: 'Gỡ tài khoản',
                  khiDongY: () => void goNgay(tk.hoTen),
                })
              }
            >
              Gỡ tài khoản
            </Button>
          )}
        </>
      }
    >
      <h2 className="text-muc-lon">Tài khoản được xem hồ sơ</h2>
      <ThongBaoLoi loi={error} />
      {tk ? (
        <div className="wrap-anywhere">
          <p className="text-chu-dam">{tk.hoTen}</p>
          <p className="text-mo">Tên đăng nhập: {tk.tenDangNhap}</p>
        </div>
      ) : (
        <p>Chưa gắn tài khoản nào. Gắn tài khoản để bệnh nhân hoặc người giám hộ tự xem được hồ sơ.</p>
      )}
      <HopThoai mo={dangChon} onDong={() => setDangChon(false)} tieuDe={tk ? 'Đổi tài khoản' : 'Gắn tài khoản'}>
        <GanTaiKhoanForm benhNhan={b} onDong={() => setDangChon(false)} />
      </HopThoai>
      <HopXacNhan yeuCau={yeuCau} onDong={() => setYeuCau(null)} />
    </Phieu>
  )
}

function GanTaiKhoanForm({ benhNhan: b, onDong }: { benhNhan: BenhNhanChiTiet; onDong: () => void }) {
  const chon = useChonTaiKhoan()
  const [gan, { isLoading, error }] = useGanTaiKhoanMutation()
  const dispatch = useAppDispatch()
  const { khach } = chon

  async function ganNgay() {
    if (!khach) return
    const kq = await gan({ ma: b.maBenhNhan, body: { maTaiKhoan: khach.maTaiKhoan, phienBan: b.phienBan } })
    if (kq.error) return
    dispatch(baoXong(`Đã gắn tài khoản của ${khach.hoTen}`))
    onDong()
  }

  return (
    <div className="grid gap-5">
      {b.taiKhoan && (
        <p className="wrap-anywhere">
          Khi đổi, {b.taiKhoan.hoTen} ({b.taiKhoan.tenDangNhap}) sẽ không còn xem được hồ sơ này.
        </p>
      )}
      <ThongBaoLoi loi={error} />
      <ChonTaiKhoan chon={chon} />
      <div className={kieuChanHop}>
        <Button type="button" kieu="phu" onClick={onDong}>
          Hủy
        </Button>
        {khach && (
          <Button type="button" disabled={isLoading} onClick={() => void ganNgay()}>
            {b.taiKhoan ? 'Đổi tài khoản' : 'Gắn tài khoản'}
          </Button>
        )}
      </div>
    </div>
  )
}
