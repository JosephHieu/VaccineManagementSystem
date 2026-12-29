import { z } from 'zod'

// Cùng câu chữ với QuyTacChung.java ở backend
export const BAT_BUOC = 'Không được để trống'
export const QUA_DAI = 'Nội dung quá dài'

/** Nhận cả "1500000" và "1.500.000"; "1.5" thì từ chối thay vì đoán. */
export function laSoNguyen(s: string): boolean {
  return /^(\d{1,13}|\d{1,3}(\.\d{3}){1,4})$/.test(s)
}

export const docSo = (s: string) => Number(s.replaceAll('.', ''))

/** Số tiền bắt buộc nhập, 0 trở lên. */
export const soTienSchema = z
  .string()
  .trim()
  .min(1, BAT_BUOC)
  .refine((s) => s === '' || laSoNguyen(s), 'Nhập số đồng nguyên, từ 0 trở lên')
  .transform(docSo)

export const sdtSchema = z
  .string()
  .trim()
  .regex(/^(|\+?[0-9 .-]{8,19})$/, 'Số điện thoại chưa đúng')
