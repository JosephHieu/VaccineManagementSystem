import type { z } from 'zod'
import type { GioiTinh } from './gioiTinh'
import type { benhNhanSchema, lienHeSchema } from './schemas'

/** Một dòng trong danh sách. */
export interface BenhNhan {
  maBenhNhan: string
  /** Dạng BN000123. */
  maHienThi: string
  tenBenhNhan: string
  /** Dạng "2026-12-31". */
  ngaySinh: string
  /** Số tháng tròn đến hôm nay, do backend tính. */
  tuoiThang: number
  gioiTinh: GioiTinh
  nguoiGiamHo: string | null
  sdt: string
}

export interface HoSoTrung extends BenhNhan {
  /** Đã có khách xem được hồ sơ này. */
  daGanTaiKhoan: boolean
}

export interface TaiKhoanKhach {
  maTaiKhoan: string
  tenDangNhap: string
  hoTen: string
}

/** Hồ sơ đầy đủ, như khách hàng thấy. */
export interface HoSo extends BenhNhan {
  diaChi: string
  /** Gửi lại khi sửa, để không ghi đè thay đổi của người khác. */
  phienBan: number
}

export interface BenhNhanChiTiet extends HoSo {
  /** Người được xem hồ sơ; null khi chưa gắn. */
  taiKhoan: TaiKhoanKhach | null
}

export interface BoLocBenhNhan {
  tuKhoa: string
  page: number
}

export type BenhNhanInput = z.output<typeof benhNhanSchema>
/** Giá trị trong form, trước khi Zod chuyển đổi. */
export type BenhNhanFormValues = z.input<typeof benhNhanSchema>

export type LienHeInput = z.output<typeof lienHeSchema>

export interface ThemHoSoInput extends BenhNhanInput {
  /** true khi đã biết tài khoản có hồ sơ cùng họ tên, ngày sinh và đây là người khác (Q30). */
  xacNhanKhongTrung: boolean
}

export interface TaoBenhNhanInput extends BenhNhanInput {
  maTaiKhoan: string | null
  /** true khi đã xem các hồ sơ cùng họ tên, ngày sinh và đây là người khác (Q27). */
  xacNhanKhongTrung: boolean
}
