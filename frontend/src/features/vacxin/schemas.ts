import { z } from 'zod'
import { BAT_BUOC, QUA_DAI } from '@/lib/quyTac'

// Cùng quy tắc với LuuVacXinRequest.java và LuuLoaiVacXinRequest.java ở backend
const LOI_TUOI = 'Nhập số tháng từ 0 đến 1800'
const LOI_GIA = 'Nhập số đồng nguyên, từ 0 trở lên'

const batBuoc = z.string().trim().min(1, BAT_BUOC).max(255, QUA_DAI)
const tuyChon = z.string().trim().max(255, QUA_DAI)

const laSoThang = (s: string) => /^\d{1,4}$/.test(s) && Number(s) <= 1800

export const loaiVacXinSchema = z.object({ tenLoaiVacXin: batBuoc })

export const vacXinSchema = z
  .object({
    tenVacXin: batBuoc,
    maLoaiVacXin: z.string().min(1, 'Chọn loại vắc xin'),
    phongNguaBenh: batBuoc,
    hamLuong: tuyChon,
    tuoiToiThieuThang: z
      .string()
      .trim()
      .min(1, BAT_BUOC)
      .refine((s) => s === '' || laSoThang(s), LOI_TUOI)
      .transform(Number),
    tuoiToiDaThang: z
      .string()
      .trim()
      .refine((s) => s === '' || laSoThang(s), LOI_TUOI)
      .transform((s) => (s === '' ? null : Number(s))),
    doTuoiTiemChung: tuyChon,
    dieuKienBaoQuan: tuyChon,
    // Nhận cả "1500000" và "1.500.000"; "1.5" thì từ chối thay vì đoán
    donGia: z
      .string()
      .trim()
      .min(1, BAT_BUOC)
      .refine((s) => s === '' || /^(\d{1,13}|\d{1,3}(\.\d{3}){1,4})$/.test(s), LOI_GIA)
      .transform((s) => Number(s.replaceAll('.', ''))),
  })
  .refine((v) => v.tuoiToiDaThang === null || v.tuoiToiDaThang >= v.tuoiToiThieuThang, {
    path: ['tuoiToiDaThang'],
    message: 'Tuổi tối đa không được nhỏ hơn tuổi tối thiểu',
  })
