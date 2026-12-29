import DanhSachTrang from '@/components/DanhSachTrang'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangSo, dinhDangThoiDiem } from '@/lib/dinhDang'
import { useLichSuDieuChinhQuery } from '../api'

export default function LichSuDieuChinh({ maLo }: { maLo: string }) {
  const { boLoc, xoaLoc, chuyenTrang } = useBoLoc()
  const ketQua = useLichSuDieuChinhQuery({ ma: maLo, page: boLoc.page }, { refetchOnMountOrArgChange: true })
  return (
    <section>
      <h2 className="mb-3 text-muc-lon">Lịch sử điều chỉnh</h2>
      <DanhSachTrang
        ketQua={ketQua}
        donVi="lần điều chỉnh"
        dangLoc={false}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Số lượng của lô chưa từng được sửa bằng tay."
      >
        {(items) => (
          <ul className="grid gap-0.5">
            {items.map((d) => (
              <li key={d.maDieuChinh} className="bg-giay px-5 py-3 wrap-anywhere">
                <p className="text-chu-dam tabular-nums">
                  Từ {dinhDangSo(d.soLuongCu)} thành {dinhDangSo(d.soLuongMoi)} liều
                </p>
                <p>{d.lyDo}</p>
                <p className="text-chu-nho text-mo tabular-nums">
                  {d.nguoiDieuChinh} · {dinhDangThoiDiem(d.ngayTao)}
                </p>
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
    </section>
  )
}
