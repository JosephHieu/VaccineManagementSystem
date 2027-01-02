import { useLocation, useNavigate } from 'react-router-dom'
import Select from '@/components/Select'
import { useDanhSachHoSoQuery } from '../api'

const VUA_DOI = 'vua-doi-nguoi'

/** D7: đổi sang hồ sơ của người khác trong gia đình. Chỉ có một hồ sơ thì không hiện. */
export default function DoiNguoi({ ma }: { ma: string }) {
  const chuyenTrang = useNavigate()
  const vuaDoi = useLocation().state === VUA_DOI
  const { data } = useDanhSachHoSoQuery({ page: 0, size: 100 }, { refetchOnMountOrArgChange: true })
  // Mã không có trong danh sách thì ô chọn sẽ hiện nhầm tên người đầu tiên
  if (!data || data.items.length < 2 || !data.items.some((b) => b.maBenhNhan === ma)) return null
  return (
    <div className="mb-5">
      <Select
        nhan="Đang xem hồ sơ của"
        kieu="loc"
        value={ma}
        // Đổi URL thì cả trang được dựng lại; trả focus để người dùng bàn phím đổi tiếp được
        autoFocus={vuaDoi}
        onChange={(e) => void chuyenTrang(`/ho-so/${e.target.value}`, { state: VUA_DOI })}
      >
        {data.items.map((b) => (
          <option key={b.maBenhNhan} value={b.maBenhNhan}>
            {b.tenBenhNhan} ({b.maHienThi})
          </option>
        ))}
      </Select>
    </div>
  )
}
