import type { z } from 'zod'
import type { dangNhapSchema, quenMatKhauSchema } from './schemas'

export type DangNhapInput = z.infer<typeof dangNhapSchema>
export type QuenMatKhauInput = z.infer<typeof quenMatKhauSchema>

export interface DoiMatKhauInput {
  matKhauHienTai: string
  matKhauMoi: string
}

export interface DatLaiMatKhauInput {
  token: string
  matKhauMoi: string
}
