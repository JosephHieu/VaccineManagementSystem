import { dinhDangTuoi } from './dinhDang'

interface CoDoTuoi {
  tuoiToiThieuThang: number
  /** Tính cả tháng này; null là không giới hạn. */
  tuoiToiDaThang: number | null
  /** Chữ do nhân viên ghi; null thì ghi từ hai số tháng. */
  doTuoiTiemChung: string | null
}

export function doTuoi(v: CoDoTuoi): string {
  return v.doTuoiTiemChung ?? dinhDangTuoi(v.tuoiToiThieuThang, v.tuoiToiDaThang)
}
