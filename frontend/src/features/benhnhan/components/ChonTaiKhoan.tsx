import Button from '@/components/Button'
import Input from '@/components/Input'
import type { ChonTaiKhoanState } from '../useChonTaiKhoan'

/** Nằm trong form khác nên không dùng thẻ form; Enter trong ô là kiểm tra, không gửi form ngoài. */
export default function ChonTaiKhoan({ chon }: { chon: ChonTaiKhoanState }) {
  if (chon.khach) {
    return (
      <div role="status">
        <p className="text-chu-dam wrap-anywhere">{chon.khach.hoTen}</p>
        <p className="text-mo wrap-anywhere">Tên đăng nhập: {chon.khach.tenDangNhap}</p>
        <p className="mt-2">Người này sẽ xem được hồ sơ bệnh nhân. Hãy chắc chắn là đúng người.</p>
        <Button type="button" kieu="dong" co="dong" onClick={chon.boChon}>
          Chọn người khác
        </Button>
      </div>
    )
  }
  return (
    <div className="grid gap-3">
      <Input
        nhan="Tên đăng nhập hoặc email của khách"
        autoComplete="off"
        value={chon.dinhDanh}
        loi={chon.loi}
        onChange={(e) => chon.go(e.target.value)}
        onKeyDown={(e) => {
          if (e.key !== 'Enter') return
          e.preventDefault()
          void chon.kiemTra()
        }}
      />
      <Button
        type="button"
        kieu="phu"
        className="justify-self-start"
        disabled={chon.dangTim}
        onClick={() => void chon.kiemTra()}
      >
        Kiểm tra
      </Button>
    </div>
  )
}
