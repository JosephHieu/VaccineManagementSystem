import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import OTimKiem from '@/components/OTimKiem'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangSo } from '@/lib/dinhDang'
import { useDanhSachBenhNhanQuery } from '../api'
import BenhNhanTable from '../components/BenhNhanTable'

/** YT-01 */
export default function DanhSachBenhNhanPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa')
  const ketQua = useDanhSachBenhNhanQuery(boLoc, { refetchOnMountOrArgChange: true })
  return (
    <>
      <DauTrang tieuDe="Bệnh nhân" tomTat={ketQua.data && `${dinhDangSo(ketQua.data.totalItems)} bệnh nhân`}>
        <Link className={kieuNut()} to="/y-te/benh-nhan/moi">
          Thêm bệnh nhân
        </Link>
      </DauTrang>
      <OTimKiem
        className="mb-5 max-w-xl"
        autoComplete="off"
        nhan="Tìm theo mã, họ tên hoặc số điện thoại"
        tuKhoa={boLoc.tuKhoa}
        onTim={(tuKhoa) => loc({ tuKhoa })}
      />
      <DanhSachTrang
        ketQua={ketQua}
        donVi="bệnh nhân"
        dangLoc={dangLoc}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Bấm “Thêm bệnh nhân” để tạo hồ sơ đầu tiên."
      >
        {(items) => <BenhNhanTable items={items} />}
      </DanhSachTrang>
    </>
  )
}
