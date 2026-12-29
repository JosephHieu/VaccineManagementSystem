import type { z } from 'zod'
import type { VaiTro } from '@/lib/vaiTro'
import type { khachHangSchema, taiKhoanSchema } from './schemas'

export interface TaiKhoan {
  maTaiKhoan: string
  tenDangNhap: string
  hoTen: string
  email: string
  trangThai: boolean
  vaiTro: VaiTro[]
}

export interface TaiKhoanChiTiet extends TaiKhoan {
  cmnd: string | null
  noiO: string | null
  moTa: string | null
  namSinh: number | null
  sdt: string | null
  ngayTao: string
  /** Gửi lại khi sửa, để không ghi đè thay đổi của người khác. */
  phienBan: number
}

export interface MatKhauTam {
  maTaiKhoan: string
  tenDangNhap: string
  matKhauTam: string
}

export interface BoLocTaiKhoan {
  tuKhoa: string
  page: number
}

export type KhachHangInput = z.output<typeof khachHangSchema>
export type TaiKhoanInput = z.output<typeof taiKhoanSchema>
/** Giá trị trong form, trước khi Zod chuyển đổi. */
export type TaiKhoanFormValues = z.input<typeof taiKhoanSchema>
