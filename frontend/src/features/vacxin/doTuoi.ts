import { dinhDangTuoi } from '@/lib/dinhDang'
import type { VacXinTraCuu } from './types'

export function doTuoi(v: VacXinTraCuu): string {
  return v.doTuoiTiemChung ?? dinhDangTuoi(v.tuoiToiThieuThang, v.tuoiToiDaThang)
}
