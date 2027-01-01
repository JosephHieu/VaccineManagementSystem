import { Link, useParams } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay, dinhDangTuoiHienTai } from '@/lib/dinhDang'
import { useBenhNhanQuery } from '../api'
import TaiKhoanDaGan from '../components/TaiKhoanDaGan'
import { TEN_GIOI_TINH } from '../gioiTinh'

/** YT-01 */
export default function BenhNhanPage() {
  const { ma = '' } = useParams()
  const { currentData: b, error, refetch } = useBenhNhanQuery(ma, { refetchOnMountOrArgChange: true })
  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!b) return <DangTai />

  const thongTin = [
    ['Ngày sinh', `${dinhDangNgay(b.ngaySinh)} (${dinhDangTuoiHienTai(b.tuoiThang)})`],
    ['Giới tính', TEN_GIOI_TINH[b.gioiTinh]],
    ['Người giám hộ', b.nguoiGiamHo ?? 'Không có'],
    ['Điện thoại', b.sdt],
    ['Địa chỉ', b.diaChi],
  ]
  return (
    <div className="grid max-w-xl gap-5">
      <div className="wrap-anywhere">
        <DauTrang tieuDe={b.tenBenhNhan} />
        <Link to="/y-te/benh-nhan" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
          Về danh sách bệnh nhân
        </Link>
      </div>
      <Phieu
        chan={
          <Link to={`/y-te/benh-nhan/${b.maBenhNhan}/sua`} className={kieuNut()}>
            Sửa hồ sơ
          </Link>
        }
      >
        <p className="font-tieu-de text-so-lon font-bold text-than tabular-nums">{b.maHienThi}</p>
        <dl className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-2">
          {thongTin.map(([nhan, giaTri]) => (
            <div key={nhan} className="contents">
              <dt className="text-mo">{nhan}</dt>
              <dd className="wrap-anywhere tabular-nums">{giaTri}</dd>
            </div>
          ))}
        </dl>
      </Phieu>
      {/* Giai đoạn 5 mới có dữ liệu. Không viết "chưa tiêm", vì có thể đã tiêm mà chưa ghi vào hệ thống */}
      <Phieu>
        <h2 className="text-muc-lon">Mũi đã tiêm</h2>
        <p>Hệ thống chưa ghi nhận mũi tiêm nào. Hãy hỏi thêm sổ tiêm giấy.</p>
      </Phieu>
      <TaiKhoanDaGan benhNhan={b} />
    </div>
  )
}
