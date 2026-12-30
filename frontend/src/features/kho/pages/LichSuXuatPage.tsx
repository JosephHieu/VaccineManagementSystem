import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import OTimKiem from '@/components/OTimKiem'
import Select from '@/components/Select'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangSo, dinhDangThoiDiem } from '@/lib/dinhDang'
import { useLichSuXuatQuery } from '../api'
import { CAC_LY_DO_XUAT, TEN_LY_DO_XUAT } from '../lyDoXuat'
import type { PhieuXuat } from '../types'

/** KHO-03: chỉ xem, vì phiếu đã lập không sửa, không xóa. */
export default function LichSuXuatPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa', 'lyDo')
  const ketQua = useLichSuXuatQuery(boLoc, { refetchOnMountOrArgChange: true })
  return (
    <>
      <DauTrang tieuDe="Lịch sử xuất" tomTat={ketQua.data && `${dinhDangSo(ketQua.data.totalItems)} phiếu xuất`}>
        <Link to="/kho" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
          Về tồn kho
        </Link>
      </DauTrang>
      <div className="mb-5 grid items-start gap-3 md:grid-cols-[minmax(0,1fr)_16rem]">
        <OTimKiem
          nhan="Tìm theo phiếu, vắc xin, lô, nơi nhận"
          tuKhoa={boLoc.tuKhoa}
          onTim={(tuKhoa) => loc({ tuKhoa })}
        />
        <Select kieu="loc" nhan="Lý do" value={boLoc.lyDo} onChange={(e) => loc({ lyDo: e.target.value })}>
          <option value="">Tất cả</option>
          {CAC_LY_DO_XUAT.map((l) => (
            <option key={l} value={l}>
              {TEN_LY_DO_XUAT[l]}
            </option>
          ))}
        </Select>
      </div>
      <DanhSachTrang
        ketQua={ketQua}
        donVi="phiếu xuất"
        dangLoc={dangLoc}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Để xuất vắc xin, mở trang tồn kho rồi chọn “Xuất lô” ở lô cần xuất."
      >
        {(items) => (
          <ul className="grid gap-0.5">
            {items.map((p) => (
              <DongPhieu key={p.maPhieuXuat} phieu={p} />
            ))}
          </ul>
        )}
      </DanhSachTrang>
    </>
  )
}

function DongPhieu({ phieu: p }: { phieu: PhieuXuat }) {
  return (
    <li className="grid grid-cols-[minmax(5.5rem,auto)_minmax(0,1fr)] gap-x-4 bg-giay p-4 tabular-nums md:grid-cols-[minmax(7rem,auto)_minmax(0,1fr)] md:px-5">
      <p className="text-chu-nho">
        <span className="block font-tieu-de text-so-lon font-bold text-than">{dinhDangSo(p.soLuong)}</span>
        liều
      </p>
      <div className="min-w-0 wrap-anywhere">
        <h2 className="font-sans text-chu-dam">{p.tenVacXin}</h2>
        <p>
          Lô {p.soLo} · {p.soPhieu}
        </p>
        <p>
          <span className="font-semibold">{TEN_LY_DO_XUAT[p.lyDo]}</span>
          {p.noiNhan && ` · Nơi nhận: ${p.noiNhan}`}
        </p>
        {p.ghiChu && <p>{p.ghiChu}</p>}
        <p className="text-chu-nho text-mo">
          {p.nguoiXuat} · {dinhDangThoiDiem(p.ngayXuat)}
        </p>
      </div>
    </li>
  )
}
