import { z } from 'zod'
import { docGio, docNgay } from './dinhDang'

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

/** Ô ngày bắt buộc nhập; kết quả dạng "2026-12-31". */
export const ngaySchema = (viDu: string) =>
  z
    .string()
    .trim()
    .min(1, BAT_BUOC)
    .refine((s) => s === '' || docNgay(s) !== null, `Nhập ngày/tháng/năm, ví dụ ${viDu}`)
    .transform((s) => docNgay(s) ?? '')

/** Ô giờ bắt buộc nhập; kết quả dạng "07:30". */
export const gioSchema = z
  .string()
  .trim()
  .min(1, BAT_BUOC)
  .refine((s) => s === '' || docGio(s) !== null, 'Nhập giờ:phút, ví dụ 07:30')
  .transform((s) => docGio(s) ?? '')

const LOI_TUOI = 'Nhập số tháng từ 0 đến 1800'
const laSoThang = (s: string) => /^\d{1,4}$/.test(s) && Number(s) <= 1800

/** Tuổi tối thiểu, tính bằng tháng. */
export const tuoiTuSchema = z
  .string()
  .trim()
  .min(1, BAT_BUOC)
  .refine((s) => s === '' || laSoThang(s), LOI_TUOI)
  .transform(Number)

/** Tuổi tối đa, tính bằng tháng; để trống là không giới hạn (null). */
export const tuoiDenSchema = z
  .string()
  .trim()
  .refine((s) => s === '' || laSoThang(s), LOI_TUOI)
  .transform((s) => (s === '' ? null : Number(s)))

export const tuoiHopLe = (v: { tuoiToiThieuThang: number; tuoiToiDaThang: number | null }) =>
  v.tuoiToiDaThang === null || v.tuoiToiDaThang >= v.tuoiToiThieuThang
export const LOI_TUOI_TOI_DA = { path: ['tuoiToiDaThang'], message: 'Tuổi tối đa không được nhỏ hơn tuổi tối thiểu' }

export const sdtSchema = z
  .string()
  .trim()
  .regex(/^(|\+?[0-9 .-]{8,19})$/, 'Số điện thoại chưa đúng')
