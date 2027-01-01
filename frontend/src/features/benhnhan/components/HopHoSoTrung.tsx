import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import HopThoai, { kieuChanHop } from '@/components/HopThoai'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay } from '@/lib/dinhDang'
import { useHoSoTrungQuery } from '../api'
import type { TaoBenhNhanInput } from '../types'

interface Props {
  /** Hồ sơ đang tạo; null là đóng hộp. */
  dangTao: TaoBenhNhanInput | null
  onDong: () => void
  onVanTao: (v: TaoBenhNhanInput) => void
}

/** Q27: xem các hồ sơ cùng họ tên và ngày sinh trước khi quyết định tạo thêm. */
export default function HopHoSoTrung({ dangTao, onDong, onVanTao }: Props) {
  return (
    <HopThoai mo={dangTao !== null} onDong={onDong} tieuDe="Bệnh nhân này đã có hồ sơ?">
      {dangTao && <NoiDung dangTao={dangTao} onDong={onDong} onVanTao={onVanTao} />}
    </HopThoai>
  )
}

function NoiDung({ dangTao, onDong, onVanTao }: Props & { dangTao: TaoBenhNhanInput }) {
  const { currentData, error, refetch } = useHoSoTrungQuery(
    { tenBenhNhan: dangTao.tenBenhNhan, ngaySinh: dangTao.ngaySinh },
    { refetchOnMountOrArgChange: true },
  )
  return (
    <>
      <p>
        Hồ sơ dưới đây có cùng họ tên và ngày sinh {dinhDangNgay(dangTao.ngaySinh)}. Nếu là cùng một người, hãy dùng hồ
        sơ đã có để lịch sử tiêm không bị tách đôi.
      </p>
      <div className="mt-4">
        <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
        {!currentData && !error && <p role="status">Đang tải…</p>}
        <ul className="divide-y-2 divide-dashed divide-ke">
          {currentData?.items.map((b) => (
            <li key={b.maBenhNhan} className="py-2 wrap-anywhere">
              <p className="text-chu-dam">{b.tenBenhNhan}</p>
              <p className="text-mo tabular-nums">
                {b.maHienThi} · {b.sdt}
              </p>
              {b.nguoiGiamHo && <p className="text-mo">Người giám hộ: {b.nguoiGiamHo}</p>}
              <Link
                to={`/y-te/benh-nhan/${b.maBenhNhan}`}
                target="_blank"
                className={kieuNut({ kieu: 'dong', co: 'dong' })}
              >
                Mở hồ sơ {b.maHienThi} (tab mới)
              </Link>
            </li>
          ))}
        </ul>
      </div>
      <div className={kieuChanHop}>
        <Button kieu="phu" onClick={onDong}>
          Quay lại
        </Button>
        {/* Chưa thấy danh sách thì chưa xác nhận được */}
        <Button disabled={!currentData} onClick={() => onVanTao(dangTao)}>
          Vẫn tạo hồ sơ mới
        </Button>
      </div>
    </>
  )
}
