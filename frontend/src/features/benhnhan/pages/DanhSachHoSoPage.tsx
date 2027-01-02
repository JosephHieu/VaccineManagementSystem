import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangNgay, dinhDangTuoiHienTai } from '@/lib/dinhDang'
import { useDanhSachHoSoQuery } from '../api'

/** KH-03: hồ sơ của khách hàng và người mình giám hộ. */
export default function DanhSachHoSoPage() {
  const { boLoc, xoaLoc, chuyenTrang } = useBoLoc()
  const ketQua = useDanhSachHoSoQuery({ page: boLoc.page, size: 20 }, { refetchOnMountOrArgChange: true })

  return (
    <div className="max-w-180">
      <DauTrang tieuDe="Hồ sơ" tomTat="Hồ sơ tiêm chủng của bạn và người bạn giám hộ." />
      <DanhSachTrang
        ketQua={ketQua}
        donVi="hồ sơ"
        dangLoc={false}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Nếu bạn hoặc con đã có hồ sơ ở trung tâm, hãy nhờ nhân viên gắn vào tài khoản này. Nếu chưa, hãy thêm hồ sơ mới."
      >
        {(items) => (
          <ul className="grid gap-3">
            {items.map((b) => (
              <li key={b.maBenhNhan}>
                <Phieu
                  chan={
                    <Link
                      to={`/ho-so/${b.maBenhNhan}`}
                      aria-label={`Xem hồ sơ của ${b.tenBenhNhan}`}
                      className={kieuNut({ kieu: 'dong', co: 'dong' })}
                    >
                      Xem hồ sơ
                    </Link>
                  }
                >
                  <div className="wrap-anywhere">
                    <h2 className="text-muc-lon">{b.tenBenhNhan}</h2>
                    <p className="mt-1 tabular-nums">
                      {dinhDangTuoiHienTai(b.tuoiThang)}, sinh ngày {dinhDangNgay(b.ngaySinh)}
                    </p>
                    <p className="text-mo tabular-nums">Mã {b.maHienThi}</p>
                  </div>
                </Phieu>
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
      <Link to="/ho-so/moi" className={kieuNut({ co: 'lon', className: 'mt-5' })}>
        Thêm hồ sơ
      </Link>
    </div>
  )
}
