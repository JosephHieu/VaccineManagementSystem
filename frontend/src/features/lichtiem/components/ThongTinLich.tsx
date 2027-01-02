import { dinhDangNgay, dinhDangSo, dinhDangTuoi } from '@/lib/dinhDang'
import type { LichTiem } from '../types'
import NhanTinhTrangLich from './NhanTinhTrangLich'

export default function ThongTinLich({ lich: l }: { lich: LichTiem }) {
  const thongTin = [
    ['Giờ', `${l.gioBatDau} đến ${l.gioKetThuc}`],
    ['Địa điểm', l.diaDiem],
    ['Độ tuổi', dinhDangTuoi(l.tuoiToiThieuThang, l.tuoiToiDaThang)],
    ['Số lượng tối đa', `${dinhDangSo(l.soLuongNguoiTiem)} người`],
    ['Đã đăng ký', `${dinhDangSo(l.soDangKy)} người`],
    [
      'Nhân viên y tế',
      l.cacNhanVien
        .map((n) => (n.dangHoatDong ? n.tenNhanVien : `${n.tenNhanVien} (không còn hoạt động)`))
        .join(', ') || 'Chưa phân công',
    ],
    ['Ghi chú', l.ghiChu],
  ].filter(([, giaTri]) => giaTri)
  return (
    <>
      <p className="flex flex-wrap items-center gap-x-4 gap-y-2">
        <span className="font-tieu-de text-so-lon font-bold text-than tabular-nums">{dinhDangNgay(l.ngayTiem)}</span>
        <NhanTinhTrangLich tinhTrang={l.tinhTrang} />
        {!l.vacXinDangDung && <span className="bg-lien-hong px-2 py-0.5">Vắc xin ngừng sử dụng</span>}
      </p>
      <dl className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-2">
        {thongTin.map(([nhan, giaTri]) => (
          <div key={nhan} className="contents">
            <dt className="text-mo">{nhan}</dt>
            <dd className="wrap-anywhere tabular-nums">{giaTri}</dd>
          </div>
        ))}
      </dl>
    </>
  )
}
