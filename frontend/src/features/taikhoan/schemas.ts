import { z } from 'zod'
import { BAT_BUOC, QUA_DAI } from '@/lib/quyTac'
import { CAC_VAI_TRO } from '@/lib/vaiTro'

// Cùng quy tắc với QuyTac.java ở backend
const LOI_NAM_SINH = 'Năm sinh chưa đúng'

export const khachHangSchema = z.object({
  tenDangNhap: z
    .string()
    .trim()
    .regex(/^[A-Za-z0-9._-]{3,50}$/, 'Tên đăng nhập gồm 3-50 chữ không dấu, số hoặc các dấu . _ -'),
  hoTen: z.string().trim().min(1, BAT_BUOC).max(255, QUA_DAI),
  email: z.string().trim().min(1, BAT_BUOC).max(254, QUA_DAI).pipe(z.email('Email chưa đúng')),
  cmnd: z
    .string()
    .trim()
    .regex(/^(|[0-9]{9}|[0-9]{12})$/, 'Số CMND/CCCD gồm 9 hoặc 12 chữ số'),
  noiO: z.string().max(255, QUA_DAI),
})

export const taiKhoanSchema = khachHangSchema.extend({
  moTa: z.string().max(2000, QUA_DAI),
  namSinh: z
    .string()
    .trim()
    .refine((s) => s === '' || (/^\d{4}$/.test(s) && Number(s) >= 1900 && Number(s) <= new Date().getFullYear()), LOI_NAM_SINH)
    .transform((s) => (s === '' ? null : Number(s))),
  sdt: z
    .string()
    .trim()
    .regex(/^(|\+?[0-9 .-]{8,19})$/, 'Số điện thoại chưa đúng'),
  vaiTro: z.array(z.enum(CAC_VAI_TRO)).min(1, 'Chọn ít nhất một quyền'),
})

/** Tên đăng nhập không sửa được nên không kiểm tra lại, kẻo tên cũ khác quy tắc thì không lưu được gì. */
export const suaTaiKhoanSchema = taiKhoanSchema.extend({ tenDangNhap: z.string() })
