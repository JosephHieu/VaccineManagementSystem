import { z } from 'zod'

const BAT_BUOC = 'Không được để trống'

export const dangNhapSchema = z.object({
  tenDangNhap: z.string().trim().min(1, 'Nhập tên đăng nhập.'),
  matKhau: z.string().min(1, 'Nhập mật khẩu.'),
})

export const quenMatKhauSchema = z.object({
  email: z.string().trim().min(1, BAT_BUOC).pipe(z.email('Email chưa đúng')),
})

const matKhauMoi = z
  .string()
  .refine((s) => [...s].length >= 8, 'Mật khẩu phải có ít nhất 8 ký tự')
  // BCrypt ở backend chỉ dùng 72 byte đầu
  .refine((s) => new TextEncoder().encode(s).length <= 72, 'Mật khẩu quá dài')

const KHAC_NHAU = { path: ['nhapLai'], message: 'Hai lần nhập chưa giống nhau' }

export const datLaiMatKhauSchema = z
  .object({ matKhauMoi, nhapLai: z.string() })
  .refine((v) => v.matKhauMoi === v.nhapLai, KHAC_NHAU)

export const doiMatKhauSchema = z
  .object({ matKhauHienTai: z.string().min(1, BAT_BUOC), matKhauMoi, nhapLai: z.string() })
  .refine((v) => v.matKhauMoi === v.nhapLai, KHAC_NHAU)
