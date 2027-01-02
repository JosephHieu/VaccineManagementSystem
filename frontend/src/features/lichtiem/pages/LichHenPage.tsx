import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangNgay } from '@/lib/dinhDang'
import { baoXong } from '@/lib/thongBaoSlice'
import { useHuyDangKyMutation, useLichHenQuery } from '../api'
import NgayGioDiaDiem from '../components/NgayGioDiaDiem'
import NhanDangKy from '../components/NhanDangKy'
import type { LichHen } from '../types'

/** KH-02: lịch đã đăng ký của mọi hồ sơ trong tài khoản. */
export default function LichHenPage() {
  const { boLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('nhom')
  const ketQua = useLichHenQuery(boLoc, { refetchOnMountOrArgChange: true })
  const [huy, { isLoading, error }] = useHuyDangKyMutation()
  const [xacNhan, setXacNhan] = useState<YeuCauXacNhan | null>(null)
  const dispatch = useAppDispatch()
  const daQua = boLoc.nhom === 'DA_QUA'

  function hoiHuy(l: LichHen) {
    setXacNhan({
      tieuDe: 'Hủy lịch tiêm?',
      noiDung: `${l.tenBenhNhan}, ${l.tenVacXin}, ngày ${dinhDangNgay(l.ngayTiem)}. Chỗ này sẽ nhường cho người khác; muốn tiêm lại thì phải đăng ký lại và có thể không còn chỗ.`,
      nut: 'Hủy lịch tiêm',
      khiDongY: () =>
        void huy(l.maChiTietDkTiem).then((kq) => {
          if (!kq.error) dispatch(baoXong(`Đã hủy lịch tiêm của ${l.tenBenhNhan}`))
        }),
    })
  }

  return (
    <div className="max-w-180">
      <DauTrang tieuDe="Lịch hẹn" tomTat="Lịch tiêm của bạn và người bạn giám hộ." />
      <Select
        kieu="loc"
        nhan="Đang xem"
        className="mb-5"
        value={boLoc.nhom}
        onChange={(e) => loc({ nhom: e.target.value })}
      >
        <option value="">Sắp tới</option>
        <option value="DA_QUA">Đã qua và đã hủy</option>
      </Select>
      {error && (
        <div className="mb-5">
          <ThongBaoLoi loi={error} />
        </div>
      )}
      <DanhSachTrang
        ketQua={ketQua}
        donVi={daQua ? 'lịch tiêm' : 'lịch tiêm sắp tới'}
        dangLoc={false}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong={daQua ? 'Lịch đã qua và đã hủy sẽ hiện ở đây.' : 'Bấm “Xem đợt tiêm” để chọn ngày và đăng ký.'}
      >
        {(items) => (
          <ul className="grid gap-3">
            {items.map((l) => (
              <li key={l.maChiTietDkTiem}>
                <PhieuHen lich={l} dangHuy={isLoading} onHuy={() => hoiHuy(l)} />
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
      <Link to="/dat-lich" className={kieuNut({ co: 'lon', className: 'mt-5' })}>
        Xem đợt tiêm
      </Link>
      <HopXacNhan yeuCau={xacNhan} onDong={() => setXacNhan(null)} />
    </div>
  )
}

function PhieuHen({ lich: l, dangHuy, onHuy }: { lich: LichHen; dangHuy: boolean; onHuy: () => void }) {
  return (
    <Phieu
      chan={
        l.huyDuoc && (
          <Button
            kieu="dong"
            co="dong"
            disabled={dangHuy}
            aria-label={`Hủy lịch tiêm của ${l.tenBenhNhan} ngày ${dinhDangNgay(l.ngayTiem)}`}
            onClick={onHuy}
          >
            Hủy lịch tiêm
          </Button>
        )
      }
    >
      {l.trungTamHuy && <KhoiLoi>Trung tâm đã hủy đợt tiêm này. Lý do: {l.lyDoHuy}</KhoiLoi>}
      <div className="wrap-anywhere">
        <h2 className="text-muc-lon">{l.tenBenhNhan}</h2>
        <p>{l.tenVacXin}</p>
      </div>
      <NgayGioDiaDiem {...l} />
      {!l.trungTamHuy && (
        <p>
          <NhanDangKy trangThai={l.trangThai} />
        </p>
      )}
    </Phieu>
  )
}
