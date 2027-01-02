import { z } from 'zod'
import {
  BAT_BUOC,
  docSo,
  gioSchema,
  laSoNguyen,
  LOI_TUOI_TOI_DA,
  ngaySchema,
  QUA_DAI,
  tuoiDenSchema,
  tuoiHopLe,
  tuoiTuSchema,
} from '@/lib/quyTac'

// Cùng quy tắc với TaoLichTiemRequest.java ở backend.
// Kiểm tra liên quan đến "hôm nay" và độ tuổi của vắc xin do backend làm.
const LON_NHAT = 99_999

const batBuoc = (toiDa: number) => z.string().trim().min(1, BAT_BUOC).max(toiDa, QUA_DAI)

export const soNguoiSchema = z
  .string()
  .trim()
  .min(1, BAT_BUOC)
  .refine(
    (s) => s === '' || (laSoNguyen(s) && docSo(s) >= 1 && docSo(s) <= LON_NHAT),
    'Nhập số người từ 1 đến 99.999',
  )
  .transform(docSo)

export const lichTiemSchema = z
  .object({
    maVacXin: z.string().min(1, 'Chọn vắc xin'),
    ngayTiem: ngaySchema('31/12/2027'),
    gioBatDau: gioSchema,
    gioKetThuc: gioSchema,
    soLuongNguoiTiem: soNguoiSchema,
    tuoiToiThieuThang: tuoiTuSchema,
    tuoiToiDaThang: tuoiDenSchema,
    diaDiem: batBuoc(255),
    maNhanVien: z.array(z.string()).min(1, 'Chọn ít nhất một nhân viên y tế'),
    ghiChu: z.string().trim().max(500, QUA_DAI),
  })
  .refine(tuoiHopLe, LOI_TUOI_TOI_DA)
  .refine((v) => !v.gioBatDau || !v.gioKetThuc || v.gioKetThuc > v.gioBatDau, {
    path: ['gioKetThuc'],
    message: 'Giờ kết thúc phải sau giờ bắt đầu',
  })

export const huyLichSchema = z.object({ lyDoHuy: batBuoc(255) })
