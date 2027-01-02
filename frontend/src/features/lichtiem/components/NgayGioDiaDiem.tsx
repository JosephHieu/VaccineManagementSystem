import { dinhDangNgay } from '@/lib/dinhDang'

interface Props {
  ngayTiem: string
  gioBatDau: string
  gioKetThuc: string
  diaDiem: string
}

/** Phần khách cần nhớ nhất: ngày là số lớn. */
export default function NgayGioDiaDiem({ ngayTiem, gioBatDau, gioKetThuc, diaDiem }: Props) {
  return (
    <div className="wrap-anywhere tabular-nums">
      <p className="font-tieu-de text-so-lon font-bold text-than">{dinhDangNgay(ngayTiem)}</p>
      <p className="mt-1 text-chu-dam">
        {gioBatDau} đến {gioKetThuc}
      </p>
      <p>{diaDiem}</p>
    </div>
  )
}
