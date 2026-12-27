import { useSearchParams } from 'react-router-dom'
import type { BoLocTaiKhoan } from './types'

/** Bộ lọc và số trang nằm trên URL, nên tải lại hay chia sẻ liên kết vẫn giữ nguyên. */
export function useBoLocTaiKhoan() {
  const [thamSo, setThamSo] = useSearchParams()
  const page = Number(thamSo.get('page'))
  const boLoc: BoLocTaiKhoan = {
    tuKhoa: thamSo.get('tuKhoa') ?? '',
    page: Number.isInteger(page) && page > 0 ? page : 0,
  }
  return {
    boLoc,
    tim: (tuKhoa: string) => setThamSo({ tuKhoa }),
    chuyenTrang: (so: number) => setThamSo({ tuKhoa: boLoc.tuKhoa, page: String(so) }),
  }
}
