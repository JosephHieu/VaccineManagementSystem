import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import HopThoai from '@/components/HopThoai'
import Phieu from '@/components/Phieu'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { selectNguoiDung } from '@/lib/phienSlice'
import { useLichTiemQuery } from '../api'
import DanhSachDangKy from '../components/DanhSachDangKy'
import HuyLichForm from '../components/HuyLichForm'
import PhieuCanhBao from '../components/PhieuCanhBao'
import PhieuChuaBao from '../components/PhieuChuaBao'
import ThongTinLich from '../components/ThongTinLich'

/** LT-01, LT-02 */
export default function LichTiemPage() {
  const { ma = '' } = useParams()
  const { currentData: l, error, refetch } = useLichTiemQuery(ma, { refetchOnMountOrArgChange: true })
  const laQuanTri = useAppSelector(selectNguoiDung)?.vaiTro.includes('ADMIN')
  const [dangHuy, setDangHuy] = useState(false)
  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!l) return <DangTai />

  const sapToi = l.tinhTrang === 'SAP_TOI'
  return (
    <div className="grid gap-7">
      <div className="grid max-w-xl gap-5">
        <div className="wrap-anywhere">
          <DauTrang tieuDe={l.tenVacXin} tomTat={`Đợt tiêm · ${l.maHienThi}`} />
          <Link to="/lich-tiem" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
            Về lịch tiêm
          </Link>
        </div>
        {l.lyDoHuy && <KhoiLoi>Đã hủy. Lý do: {l.lyDoHuy}</KhoiLoi>}
        <Phieu
          chan={
            laQuanTri &&
            sapToi && (
              <>
                <Link to={`/lich-tiem/${l.maLichTiem}/sua`} className={kieuNut()}>
                  Sửa đợt tiêm
                </Link>
                <Button kieu="phu" onClick={() => setDangHuy(true)}>
                  Hủy đợt tiêm
                </Button>
              </>
            )
          }
        >
          <ThongTinLich lich={l} />
          {sapToi && (
            <PhieuCanhBao
              hoi={{
                maVacXin: l.maVacXin,
                ngayTiem: l.ngayTiem,
                gioBatDau: l.gioBatDau,
                gioKetThuc: l.gioKetThuc,
                maNhanVien: l.cacNhanVien.map((n) => n.maNhanVien),
                truLich: l.maLichTiem,
              }}
              soLuong={l.soLuongNguoiTiem}
            />
          )}
        </Phieu>
      </div>
      <PhieuChuaBao maLich={l.maLichTiem} />
      <DanhSachDangKy maLich={l.maLichTiem} />
      <HopThoai mo={dangHuy} onDong={() => setDangHuy(false)} tieuDe="Hủy đợt tiêm?">
        {sapToi ? (
          <HuyLichForm lich={l} onDong={() => setDangHuy(false)} />
        ) : (
          <p>Đợt tiêm này {l.tinhTrang === 'DA_HUY' ? 'đã bị hủy' : 'đã bắt đầu'} nên không hủy được nữa.</p>
        )}
      </HopThoai>
    </div>
  )
}
