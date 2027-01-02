import DanhSachTrang from '@/components/DanhSachTrang'
import { useBoLoc } from '@/hooks/useBoLoc'
import { useNguoiDangKyQuery } from '../api'
import NguoiDangKyTable from './NguoiDangKyTable'

/** LT-02: gồm cả người đã hủy, để biết ai từng đăng ký. */
export default function DanhSachDangKy({ maLich }: { maLich: string }) {
  const { boLoc, chuyenTrang, xoaLoc } = useBoLoc()
  const ketQua = useNguoiDangKyQuery({ ma: maLich, page: boLoc.page }, { refetchOnMountOrArgChange: true })
  return (
    <section className="min-w-0">
      <h2 className="mb-3 text-muc-lon">Người đăng ký</h2>
      <DanhSachTrang
        ketQua={ketQua}
        donVi="người đăng ký"
        dangLoc={false}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Người đăng ký đợt tiêm này sẽ hiện ở đây."
      >
        {(items) => <NguoiDangKyTable items={items} />}
      </DanhSachTrang>
    </section>
  )
}
