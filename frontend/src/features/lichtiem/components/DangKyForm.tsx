import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import Phieu from '@/components/Phieu'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { dinhDangNgay, dinhDangTien } from '@/lib/dinhDang'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useDangKyTiemMutation, useHoSoChoDotQuery } from '../api'
import type { DotTiem, HoSoDangKy } from '../types'
import ChonNguoiTiem from './ChonNguoiTiem'

/** KH-02: chọn người tiêm, xác nhận rồi đăng ký. */
export default function DangKyForm({ dot: d }: { dot: DotTiem }) {
  const hoSo = useHoSoChoDotQuery(d.maLichTiem, { refetchOnMountOrArgChange: true })
  const [dangKy, { isLoading, error }] = useDangKyTiemMutation()
  const [tuChon, setTuChon] = useState<string>()
  const [chuaChon, setChuaChon] = useState(false)
  const [xacNhan, setXacNhan] = useState<YeuCauXacNhan | null>(null)
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()

  if (hoSo.error) return <ThongBaoLoi loi={hoSo.error} thuLai={() => void hoSo.refetch()} />
  if (!hoSo.data) return <DangTai />
  if (hoSo.data.length === 0) {
    return (
      <Phieu
        chan={
          <Link to="/ho-so/moi" className={kieuNut({ co: 'lon' })}>
            Thêm hồ sơ
          </Link>
        }
      >
        <h2 className="text-muc-lon">Chưa có hồ sơ nào</h2>
        <p>Hãy thêm hồ sơ của người sẽ tiêm, rồi quay lại đây để đăng ký.</p>
      </Phieu>
    )
  }

  const dangKyDuoc = hoSo.data.filter((h) => !h.lyDoKhongChon)
  const nguoiTiem = tuChon
    ? dangKyDuoc.find((h) => h.maBenhNhan === tuChon)
    : dangKyDuoc.length === 1
      ? dangKyDuoc[0]
      : undefined

  async function gui(h: HoSoDangKy) {
    const kq = await dangKy({
      maLichTiem: d.maLichTiem,
      maBenhNhan: h.maBenhNhan,
      phienBan: d.phienBan,
      xacNhanTrungVacXin: h.ngayCungVacXin.length > 0,
    })
    if (kq.error) return
    dispatch(baoXong(`Đã đăng ký tiêm cho ${h.tenBenhNhan}`))
    await chuyenTrang('/lich-hen')
  }

  function hoi() {
    setChuaChon(!nguoiTiem)
    if (!nguoiTiem) return
    setXacNhan({
      tieuDe: 'Đăng ký tiêm?',
      noiDung: <NoiDungXacNhan dot={d} nguoiTiem={nguoiTiem} />,
      nut: 'Đăng ký',
      khiDongY: () => void gui(nguoiTiem),
    })
  }

  const doiNoiKhac = error && thanhLoiApi(error).code === 'DU_LIEU_DA_THAY_DOI'
  return (
    <form
      onSubmit={(e) => {
        e.preventDefault()
        hoi()
      }}
    >
      <Phieu
        chan={
          dangKyDuoc.length > 0 && (
            <Button co="lon" disabled={isLoading || d.tinhTrang !== 'CON_CHO'}>
              Đăng ký tiêm
            </Button>
          )
        }
      >
        {doiNoiKhac ? (
          <KhoiLoi>Trung tâm vừa sửa đợt tiêm này. Hãy xem lại thông tin ở trên rồi đăng ký lại.</KhoiLoi>
        ) : (
          <ThongBaoLoi loi={error} />
        )}
        <ChonNguoiTiem
          cacHoSo={hoSo.data}
          daChon={nguoiTiem?.maBenhNhan}
          onChon={(ma) => {
            setTuChon(ma)
            setChuaChon(false)
          }}
          loi={chuaChon ? 'Chọn người sẽ tiêm' : undefined}
        />
        {dangKyDuoc.length === 0 && <p>Không có hồ sơ nào đăng ký được đợt tiêm này.</p>}
      </Phieu>
      <HopXacNhan yeuCau={xacNhan} onDong={() => setXacNhan(null)} />
    </form>
  )
}

function NoiDungXacNhan({ dot: d, nguoiTiem: h }: { dot: DotTiem; nguoiTiem: HoSoDangKy }) {
  const thongTin = [
    ['Người tiêm', h.tenBenhNhan],
    ['Vắc xin', d.tenVacXin],
    ['Ngày', dinhDangNgay(d.ngayTiem)],
    ['Giờ', `${d.gioBatDau} đến ${d.gioKetThuc}`],
    ['Địa điểm', d.diaDiem],
    ['Giá', dinhDangTien(d.donGia)],
  ]
  return (
    <div className="grid gap-4">
      {h.ngayCungVacXin.length > 0 && (
        <p className="bg-lien-vang p-3 tabular-nums">
          <strong>{h.tenBenhNhan} đã có lịch tiêm cùng vắc xin này</strong> ngày{' '}
          {h.ngayCungVacXin.map(dinhDangNgay).join(', ')}. Chỉ đăng ký thêm nếu cần tiêm cả hai lần.
        </p>
      )}
      <dl className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-2">
        {thongTin.map(([nhan, giaTri]) => (
          <div key={nhan} className="contents">
            <dt className="text-mo">{nhan}</dt>
            <dd className="tabular-nums">{giaTri}</dd>
          </div>
        ))}
      </dl>
      <p>Bạn tự hủy được đến hết ngày hôm trước ngày tiêm.</p>
    </div>
  )
}
