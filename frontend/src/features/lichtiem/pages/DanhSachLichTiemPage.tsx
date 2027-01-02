import { Link } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import OTimKiem from '@/components/OTimKiem'
import Select from '@/components/Select'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useBoLoc } from '@/hooks/useBoLoc'
import { cn } from '@/lib/cn'
import { dinhDangSo } from '@/lib/dinhDang'
import { selectNguoiDung } from '@/lib/phienSlice'
import { useDanhSachLichQuery, useLichThieuLieuQuery } from '../api'
import DongLichTiem from '../components/DongLichTiem'
import PhieuThieuLieu from '../components/PhieuThieuLieu'

const NHOM = [
  ['', 'Chưa kết thúc'],
  ['DA_KET_THUC', 'Đã kết thúc'],
  ['DA_HUY', 'Đã hủy'],
] as const

/** LT-01. Phiếu thiếu liều không theo bộ lọc, để lọc không làm mất cảnh báo. */
export default function DanhSachLichTiemPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa', 'nhom')
  const ketQua = useDanhSachLichQuery(boLoc, { refetchOnMountOrArgChange: true })
  const thieu = useLichThieuLieuQuery(undefined, { refetchOnMountOrArgChange: true })
  const laQuanTri = useAppSelector(selectNguoiDung)?.vaiTro.includes('ADMIN')
  // Chưa biết chắc là không có thì vẫn giữ chỗ, để danh sách không nhảy ngang
  const coThieu = !thieu.data || !!thieu.error || thieu.data.totalItems > 0

  return (
    <>
      <DauTrang tieuDe="Lịch tiêm" tomTat={ketQua.data && `${dinhDangSo(ketQua.data.totalItems)} đợt tiêm`}>
        {laQuanTri && (
          <Link className={kieuNut()} to="/lich-tiem/moi">
            Tạo đợt tiêm
          </Link>
        )}
      </DauTrang>
      <div
        className={cn('grid gap-7', coThieu && 'xl:grid-cols-[21.875rem_minmax(0,1fr)] xl:items-start xl:gap-5')}
      >
        {coThieu &&
          (thieu.error ? (
            <ThongBaoLoi loi={thieu.error} thuLai={() => void thieu.refetch()} />
          ) : thieu.data ? (
            <PhieuThieuLieu trang={thieu.data} />
          ) : (
            <DangTai />
          ))}
        <section className="min-w-0">
          <h2 className="mb-3 text-muc-lon">Các đợt tiêm</h2>
          <div className="mb-5 grid items-end gap-3 md:grid-cols-[minmax(0,1fr)_14rem]">
            <OTimKiem
              nhan="Tìm theo vắc xin hoặc địa điểm"
              tuKhoa={boLoc.tuKhoa}
              onTim={(tuKhoa) => loc({ tuKhoa })}
            />
            <Select kieu="loc" nhan="Tình trạng" value={boLoc.nhom} onChange={(e) => loc({ nhom: e.target.value })}>
              {NHOM.map(([ma, ten]) => (
                <option key={ma} value={ma}>
                  {ten}
                </option>
              ))}
            </Select>
          </div>
          <DanhSachTrang
            ketQua={ketQua}
            donVi="đợt tiêm"
            dangLoc={dangLoc}
            xoaLoc={xoaLoc}
            onChuyen={chuyenTrang}
            goiYKhiTrong={
              laQuanTri ? 'Bấm “Tạo đợt tiêm” để lên lịch.' : 'Quản trị viên tạo đợt tiêm thì sẽ hiện ở đây.'
            }
          >
            {(items) => (
              <ul className="grid gap-0.5">
                {items.map((l) => (
                  <DongLichTiem key={l.maLichTiem} lich={l} />
                ))}
              </ul>
            )}
          </DanhSachTrang>
        </section>
      </div>
    </>
  )
}
