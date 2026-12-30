import { Link } from 'react-router-dom'
import Button from '@/components/Button'
import { KhoiLoi } from '@/components/ThongBaoLoi'
import { dinhDangSo, dinhDangThoiDiem } from '@/lib/dinhDang'
import { TEN_LY_DO_XUAT } from '../lyDoXuat'
import type { PhieuXuat, XuatKhoInput } from '../types'

interface Props {
  /** Chưa có khi đang tải hoặc không tải được. */
  phieu?: PhieuXuat
  /** Nội dung người dùng vừa gửi mà bị từ chối vì phiếu đã lập trước đó. */
  vuaGui: XuatKhoInput | null
  onLapPhieuKhac: () => void
}

/** Lần gửi trước đã thành công dù người dùng không nhận được kết quả: cho thấy đúng những gì đã ghi. */
export default function PhieuDaLap({ phieu: p, vuaGui, onLapPhieuKhac }: Props) {
  const khacNhau = !!p && !!vuaGui && khac(p, vuaGui)
  return (
    <div>
      <KhoiLoi>
        <p>Lần xuất trước của bạn đã được ghi{p && !khacNhau && ', không cần xuất lại'}.</p>
        {p && (
          <div className="font-normal text-muc tabular-nums">
            <p className="font-semibold">
              {p.soPhieu}: {TEN_LY_DO_XUAT[p.lyDo]} {dinhDangSo(p.soLuong)} liều
            </p>
            {p.noiNhan && <p>Nơi nhận: {p.noiNhan}</p>}
            {p.ghiChu && <p>{p.ghiChu}</p>}
            <p>{dinhDangThoiDiem(p.ngayXuat)}</p>
          </div>
        )}
        {khacNhau && (
          <p>
            Phiếu này khác với nội dung bạn vừa gửi. Nội dung vừa gửi chưa được ghi. Nếu phiếu sai số liều, hãy dùng
            “Điều chỉnh số lượng” ở trang lô.
          </p>
        )}
        <Link to="/kho/phieu-xuat" className="inline-flex min-h-11 items-center underline underline-offset-4">
          Xem lịch sử xuất
        </Link>
      </KhoiLoi>
      <Button type="button" kieu="dong" co="dong" onClick={onLapPhieuKhac}>
        Lập phiếu khác
      </Button>
    </div>
  )
}

function khac(p: PhieuXuat, v: XuatKhoInput): boolean {
  return (
    p.soLuong !== v.soLuong ||
    p.lyDo !== v.lyDo ||
    (p.ghiChu ?? '') !== v.ghiChu ||
    // Khi trả thì backend tự ghi tên nhà cung cấp
    (v.lyDo !== 'TRA_NHA_CUNG_CAP' && (p.noiNhan ?? '') !== v.noiNhan)
  )
}
