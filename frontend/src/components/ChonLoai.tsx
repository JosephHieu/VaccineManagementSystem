import { useTatCaLoaiQuery } from '@/lib/loaiVacXinApi'
import Select from './Select'

interface Props {
  maLoai: string
  onChon: (maLoai: string) => void
  className?: string
}

/** Bộ lọc theo loại vắc xin. */
export default function ChonLoai({ maLoai, onChon, className }: Props) {
  const { data, isError } = useTatCaLoaiQuery(undefined, { refetchOnMountOrArgChange: true })
  return (
    <Select
      kieu="loc"
      nhan="Loại"
      className={className}
      disabled={!data}
      // Chưa tải xong thì chưa có lựa chọn này để hiện
      value={data?.some((l) => l.maLoaiVacXin === maLoai) ? maLoai : ''}
      onChange={(e) => onChon(e.target.value)}
    >
      <option value="">{isError ? 'Không tải được loại' : 'Tất cả'}</option>
      {data?.map((l) => (
        <option key={l.maLoaiVacXin} value={l.maLoaiVacXin}>
          {l.tenLoaiVacXin}
        </option>
      ))}
    </Select>
  )
}
