import { Link, useParams } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { dinhDangSo, dinhDangTien, dinhDangTuoi } from '@/lib/dinhDang'
import { useDotTiemQuery } from '../api'
import DangKyForm from '../components/DangKyForm'
import NgayGioDiaDiem from '../components/NgayGioDiaDiem'
import type { DotTiem } from '../types'

const KHONG_NHAN = {
  HET_CHO: 'Đợt tiêm này đã hết chỗ.',
  NGUNG_NHAN: 'Đợt tiêm này không còn nhận đăng ký. Chỉ đăng ký được đến hết ngày hôm trước ngày tiêm.',
  DA_HUY: 'Trung tâm đã hủy đợt tiêm này.',
}

/** KH-02 */
export default function DotTiemPage() {
  const { ma = '' } = useParams()
  const { currentData, error, refetch } = useDotTiemQuery(ma, { refetchOnMountOrArgChange: true })
  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!currentData) return <DangTai />
  return <NoiDung key={ma} dot={currentData} />
}

function NoiDung({ dot: d }: { dot: DotTiem }) {
  return (
    <div className="grid max-w-180 gap-5">
      <div className="wrap-anywhere">
        <DauTrang tieuDe={d.tenVacXin} tomTat={`Phòng ${d.phongNguaBenh}`} />
        <Link to={`/dat-lich?maVacXin=${d.maVacXin}`} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
          Xem các đợt khác của vắc xin này
        </Link>
      </div>
      {d.tinhTrang !== 'CON_CHO' && <KhoiLoi>{KHONG_NHAN[d.tinhTrang]}</KhoiLoi>}
      <Phieu>
        <NgayGioDiaDiem {...d} />
        <p className="flex flex-wrap gap-x-5 gap-y-1 tabular-nums">
          <span>{dinhDangTuoi(d.tuoiToiThieuThang, d.tuoiToiDaThang)}</span>
          <span>{dinhDangTien(d.donGia)}</span>
          {d.tinhTrang === 'CON_CHO' && <strong>Còn {dinhDangSo(d.soChoConLai)} chỗ</strong>}
        </p>
      </Phieu>
      {/* Hết chỗ thì form vẫn giữ người đã chọn, để có người hủy là đăng ký lại được ngay */}
      {(d.tinhTrang === 'CON_CHO' || d.tinhTrang === 'HET_CHO') && <DangKyForm dot={d} />}
    </div>
  )
}
