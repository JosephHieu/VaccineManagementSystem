import type { z } from 'zod'
import type { LoaiVacXin } from '@/lib/loaiVacXinApi'
import type { loaiVacXinSchema, vacXinSchema } from './schemas'

export type { LoaiVacXin }

/** KH-01: phần ai cũng xem được. */
export interface VacXinTraCuu {
  maVacXin: string
  maHienThi: string
  tenVacXin: string
  loaiVacXin: LoaiVacXin
  phongNguaBenh: string
  hamLuong: string | null
  tuoiToiThieuThang: number
  /** Tính cả tháng này; null là không giới hạn. */
  tuoiToiDaThang: number | null
  /** Chữ do nhân viên ghi; null thì ghi từ hai số tháng. */
  doTuoiTiemChung: string | null
  donGia: number
}

/** TC-01 */
export interface VacXin extends VacXinTraCuu {
  dieuKienBaoQuan: string | null
  trangThai: boolean
  /** Gửi lại khi sửa, để không ghi đè thay đổi của người khác. */
  phienBan: number
}

export interface BoLocTraCuu {
  tuKhoa: string
  maLoai: string
  page: number
}

export interface BoLocVacXin extends BoLocTraCuu {
  /** 'true', 'false', hoặc rỗng là tất cả. */
  trangThai: string
}

export type LoaiVacXinInput = z.output<typeof loaiVacXinSchema>
export type VacXinInput = z.output<typeof vacXinSchema>
/** Giá trị trong form, trước khi Zod chuyển đổi. */
export type VacXinFormValues = z.input<typeof vacXinSchema>
