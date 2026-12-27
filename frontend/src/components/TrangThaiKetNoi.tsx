import { useKiemTraKetNoiQuery, type KetQuaKetNoi } from '@/lib/ketNoiApi'

const KIEM_TRA_LAI_SAU_MS = 5000

const HIEN_THI: Record<KetQuaKetNoi, { lop: string; nhan: string }> = {
  DA_KET_NOI: { lop: 'da-ket-noi', nhan: 'Đã kết nối máy chủ và cơ sở dữ liệu' },
  MAT_KET_NOI: { lop: 'mat-ket-noi', nhan: 'Mất kết nối máy chủ hoặc cơ sở dữ liệu' },
}

/** Báo khi máy chủ hoặc cơ sở dữ liệu ngừng, trên các trang chưa đăng nhập. */
export default function TrangThaiKetNoi() {
  const { data } = useKiemTraKetNoiQuery(undefined, {
    pollingInterval: KIEM_TRA_LAI_SAU_MS,
    refetchOnMountOrArgChange: true,
  })
  const { lop, nhan } = data ? HIEN_THI[data] : { lop: '', nhan: 'Đang kiểm tra kết nối…' }
  return (
    <p role="status" className={`trang-thai ${lop}`}>
      {nhan}
    </p>
  )
}
