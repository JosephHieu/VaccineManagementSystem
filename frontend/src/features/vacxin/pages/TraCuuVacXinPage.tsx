import { useAppSelector } from '@/app/hooks'
import ChonLoai from '@/components/ChonLoai'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import OTimKiem from '@/components/OTimKiem'
import { useBoLoc } from '@/hooks/useBoLoc'
import { selectNguoiDung } from '@/lib/phienSlice'
import { useTraCuuVacXinQuery } from '../api'
import DongVacXin from '../components/DongVacXin'

/** KH-01 */
export default function TraCuuVacXinPage() {
  const laKhach = !!useAppSelector(selectNguoiDung)?.vaiTro.includes('KHACH_HANG')
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa', 'maLoai')
  const ketQua = useTraCuuVacXinQuery(boLoc, { refetchOnMountOrArgChange: true })

  return (
    <div className="max-w-180">
      <DauTrang tieuDe="Tra cứu vắc xin" tomTat="Bấm vào từng vắc xin để xem độ tuổi tiêm và loại." />
      <div className="mb-5 grid items-end gap-3 md:grid-cols-[minmax(0,1fr)_14rem]">
        <OTimKiem nhan="Tìm theo mã, tên hoặc bệnh" tuKhoa={boLoc.tuKhoa} onTim={(tuKhoa) => loc({ tuKhoa })} />
        <ChonLoai maLoai={boLoc.maLoai} onChon={(maLoai) => loc({ maLoai })} />
      </div>
      <DanhSachTrang
        ketQua={ketQua}
        donVi="vắc xin"
        dangLoc={dangLoc}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Trung tâm chưa cập nhật danh mục. Hãy xem lại sau."
      >
        {(items) => (
          <ul className="grid gap-0.5">
            {items.map((v) => (
              <li key={v.maVacXin}>
                <DongVacXin vacXin={v} dangKyDuoc={laKhach} />
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
    </div>
  )
}
