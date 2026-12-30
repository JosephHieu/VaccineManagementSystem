import { z } from 'zod'
import { docNgay } from '@/lib/dinhDang'
import { BAT_BUOC, docSo, laSoNguyen, QUA_DAI, sdtSchema, soTienSchema } from '@/lib/quyTac'
import { CAC_LY_DO_XUAT } from './lyDoXuat'

// Cùng quy tắc với các request trong package kho ở backend.
// Kiểm tra liên quan đến "hôm nay" do backend làm, vì giờ trên máy người dùng có thể sai.
const LON_NHAT = 9_999_999
const LOI_EMAIL = 'Email chưa đúng'

const batBuoc = (toiDa: number) => z.string().trim().min(1, BAT_BUOC).max(toiDa, QUA_DAI)
const ngay = z
  .string()
  .trim()
  .min(1, BAT_BUOC)
  .refine((s) => s === '' || docNgay(s) !== null, 'Nhập ngày/tháng/năm, ví dụ 31/12/2027')
  .transform((s) => docNgay(s) ?? '')
const soLieu = (itNhat: number) =>
  z
    .string()
    .trim()
    .min(1, BAT_BUOC)
    .refine(
      (s) => s === '' || (laSoNguyen(s) && docSo(s) >= itNhat && docSo(s) <= LON_NHAT),
      `Nhập số liều từ ${itNhat} đến 9.999.999`,
    )
    .transform(docSo)

export const nhaCungCapSchema = z.object({
  tenNhaCungCap: batBuoc(255),
  sdt: sdtSchema,
  email: z
    .string()
    .trim()
    .max(254, QUA_DAI)
    .pipe(z.union([z.literal(''), z.email(LOI_EMAIL)], LOI_EMAIL)),
  diaChi: z.string().trim().max(255, QUA_DAI),
})

const thongTinLo = z.object({
  maNhaCungCap: z.string().min(1, 'Chọn nhà cung cấp'),
  soLo: batBuoc(50),
  hanSuDung: ngay,
  ngayNhan: ngay,
  giayPhep: batBuoc(100),
  nuocSanXuat: batBuoc(100),
  giaNhap: soTienSchema,
})

const hanSauNgayNhan = (v: { hanSuDung: string; ngayNhan: string }) =>
  !v.hanSuDung || !v.ngayNhan || v.hanSuDung >= v.ngayNhan
const LOI_HAN = { path: ['hanSuDung'], message: 'Hạn sử dụng không được trước ngày nhận' }

export const nhapLoSchema = thongTinLo
  .extend({ maVacXin: z.string().min(1, 'Chọn vắc xin'), soLuong: soLieu(1) })
  .refine(hanSauNgayNhan, LOI_HAN)

/** Không có vắc xin và số lượng (Q16). */
export const suaLoSchema = thongTinLo.refine(hanSauNgayNhan, LOI_HAN)

export const dieuChinhSchema = z.object({ soLuongMoi: soLieu(0), lyDo: batBuoc(255) })

export const xuatKhoSchema = z
  .object({
    lyDo: z.string().pipe(z.enum(CAC_LY_DO_XUAT, 'Chọn lý do')),
    soLuong: soLieu(1),
    noiNhan: z.string().trim(),
    ghiChu: z.string().trim().max(500, QUA_DAI),
  })
  .refine((v) => v.lyDo !== 'CHUYEN_DI' || v.noiNhan !== '', { path: ['noiNhan'], message: BAT_BUOC })
  // Khi trả nhà cung cấp thì ô này không hiện, nên không báo lỗi và không gửi thứ đã gõ trước đó
  .refine((v) => v.lyDo === 'TRA_NHA_CUNG_CAP' || v.noiNhan.length <= 255, { path: ['noiNhan'], message: QUA_DAI })
  .refine((v) => v.lyDo !== 'HUY' || v.ghiChu !== '', { path: ['ghiChu'], message: BAT_BUOC })
  .transform((v) => (v.lyDo === 'TRA_NHA_CUNG_CAP' ? { ...v, noiNhan: '' } : v))
