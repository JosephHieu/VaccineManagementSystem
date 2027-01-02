import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangNgay, dinhDangSo, dinhDangTien, dinhDangTuoi } from '@/lib/dinhDang'
import { useVacXinDangDungQuery } from '@/lib/vacXinApi'
import { useDotSapToiQuery } from '../api'
import NgayGioDiaDiem from '../components/NgayGioDiaDiem'
import type { DotTiem } from '../types'

/** KH-02 */
export default function DotTiemSapToiPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('maVacXin')
  const ketQua = useDotSapToiQuery(boLoc, { refetchOnMountOrArgChange: true })
  const vacXin = useVacXinDangDungQuery()

  return (
    <div className="max-w-180">
      <DauTrang tieuDe="Đăng ký tiêm" tomTat="Chọn đợt tiêm, rồi chọn người tiêm." />
      {/* Chưa tải xong danh mục thì ô chọn chưa có vắc xin đang lọc, sẽ hiện nhầm là "Tất cả" */}
      {vacXin.data && (
        <Select
          kieu="loc"
          nhan="Vắc xin"
          className="mb-5"
          value={boLoc.maVacXin}
          onChange={(e) => loc({ maVacXin: e.target.value })}
        >
          <option value="">Tất cả vắc xin</option>
          {vacXin.data.map((v) => (
            <option key={v.maVacXin} value={v.maVacXin}>
              {v.tenVacXin}
              {v.hamLuong && ` (${v.hamLuong})`}
            </option>
          ))}
        </Select>
      )}
      <DanhSachTrang
        ketQua={ketQua}
        donVi="đợt tiêm"
        dangLoc={dangLoc}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Trung tâm chưa lên lịch đợt tiêm mới. Hãy xem lại sau."
        goiYKhiLoc="Vắc xin này chưa có đợt tiêm sắp tới. Hãy xem lại sau hoặc chọn vắc xin khác."
      >
        {(items) => (
          <ul className="grid gap-3">
            {items.map((d) => (
              <li key={d.maLichTiem}>
                <PhieuDot dot={d} />
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
    </div>
  )
}

function PhieuDot({ dot: d }: { dot: DotTiem }) {
  const conCho = d.tinhTrang === 'CON_CHO'
  return (
    <Phieu
      chan={
        conCho && (
          <Link
            to={`/dat-lich/${d.maLichTiem}`}
            aria-label={`Đăng ký ${d.tenVacXin} ngày ${dinhDangNgay(d.ngayTiem)}`}
            className={kieuNut({ kieu: 'phu', co: 'lon' })}
          >
            Đăng ký
          </Link>
        )
      }
    >
      <div className="wrap-anywhere">
        <h2 className="text-muc-lon">{d.tenVacXin}</h2>
        <p className="text-mo">Phòng {d.phongNguaBenh}</p>
      </div>
      <NgayGioDiaDiem {...d} />
      <p className="flex flex-wrap items-center gap-x-5 gap-y-1 tabular-nums">
        <span>{dinhDangTuoi(d.tuoiToiThieuThang, d.tuoiToiDaThang)}</span>
        <span>{dinhDangTien(d.donGia)}</span>
        {conCho ? (
          <strong>Còn {dinhDangSo(d.soChoConLai)} chỗ</strong>
        ) : (
          <span className="bg-lien-hong px-2 py-0.5">Hết chỗ</span>
        )}
      </p>
    </Phieu>
  )
}
