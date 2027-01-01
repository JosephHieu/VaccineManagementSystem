import type { z } from 'zod'
import type { GioiTinh } from './gioiTinh'
import type { benhNhanSchema } from './schemas'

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

export interface TaiKhoanKhach {
  maTaiKhoan: string
  tenDangNhap: string
  hoTen: string
}

export interface BenhNhanChiTiet extends BenhNhan {
  diaChi: string
  /** Người được xem hồ sơ; null khi chưa gắn. */
  taiKhoan: TaiKhoanKhach | null
  /** Gửi lại khi sửa, để không ghi đè thay đổi của người khác. */
  phienBan: number
}

export interface BoLocBenhNhan {
  tuKhoa: string
  page: number
}

export type BenhNhanInput = z.output<typeof benhNhanSchema>
/** Giá trị trong form, trước khi Zod chuyển đổi. */
export type BenhNhanFormValues = z.input<typeof benhNhanSchema>

export interface TaoBenhNhanInput extends BenhNhanInput {
  maTaiKhoan: string | null
  /** true khi đã xem các hồ sơ cùng họ tên, ngày sinh và đây là người khác (Q27). */
  xacNhanKhongTrung: boolean
}
