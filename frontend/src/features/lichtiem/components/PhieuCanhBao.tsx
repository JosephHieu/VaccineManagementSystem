import { TriangleAlert } from 'lucide-react'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangSo } from '@/lib/dinhDang'
import { useCanhBaoQuery } from '../api'
import type { CanhBao, HoiCanhBao } from '../types'

interface Props {
  hoi: HoiCanhBao
  /** Số lượng tối đa; null khi chưa nhập hoặc nhập sai. */
  soLuong: number | null
}

/**
 * Thiếu liều và trùng giờ (Q37, Q38). Chỉ để tham khảo, không chặn lưu.
 * Không kiểm tra được thì phải báo, để không bị hiểu là không có gì đáng chú ý.
 */
export default function PhieuCanhBao({ hoi, soLuong }: Props) {
  const duDeHoi = !!hoi.ngayTiem && (!!hoi.maVacXin || hoi.maNhanVien.length > 0)
  const { currentData, error, refetch } = useCanhBaoQuery(hoi, { skip: !duDeHoi, refetchOnMountOrArgChange: true })
  return (
    <div aria-live="polite" className="empty:hidden">
      {duDeHoi && !!error && (
        <section className="grid gap-2">
          <p className="font-semibold">Chưa kiểm tra được số liều và giờ của nhân viên</p>
          <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
        </section>
      )}
      {duDeHoi && !error && currentData && <NoiDung canhBao={currentData} soLuong={soLuong} />}
    </div>
  )
}

function NoiDung({ canhBao: c, soLuong }: { canhBao: CanhBao; soLuong: number | null }) {
  const thieu = c.soLieuConHan !== null && soLuong !== null && soLuong > c.soLieuConHan
  const dotKhac = !!c.soChoDotKhac && (
    <p>
      Các đợt chưa kết thúc khác cùng vắc xin nhận tối đa {dinhDangSo(c.soChoDotKhac)} người, cũng lấy từ số liều này.
    </p>
  )
  const soLieu = c.soLieuConHan !== null && (
    <p>Kho có {dinhDangSo(c.soLieuConHan)} liều còn hạn đến ngày tiêm.</p>
  )
  return (
    <div className="grid gap-3 tabular-nums">
      {!thieu && soLieu && (
        <div className="text-mo">
          {soLieu}
          {dotKhac}
        </div>
      )}
      {(thieu || c.trungGio.length > 0) && (
        <section className="flex gap-3 bg-lien-vang px-4 py-3">
          <TriangleAlert aria-hidden="true" className="mt-0.5 size-5 shrink-0" />
          <div className="grid min-w-0 gap-3 wrap-anywhere">
            {thieu && (
              <div>
                <h3 className="font-sans font-semibold">
                  Chưa đủ liều cho {dinhDangSo(soLuong)} người
                </h3>
                {soLieu}
                {dotKhac}
              </div>
            )}
            {c.trungGio.length > 0 && (
              <div>
                <h3 className="font-sans font-semibold">Nhân viên có đợt khác trùng giờ</h3>
                <ul>
                  {c.trungGio.map((t) => (
                    <li key={`${t.maNhanVien} ${t.maLichTiem}`}>
                      {t.tenNhanVien}: {t.tenVacXin}, {t.gioBatDau} đến {t.gioKetThuc}, {t.diaDiem}
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        </section>
      )}
    </div>
  )
}
