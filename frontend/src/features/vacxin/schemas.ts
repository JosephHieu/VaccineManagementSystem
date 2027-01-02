import { z } from 'zod'
import { BAT_BUOC, LOI_TUOI_TOI_DA, QUA_DAI, soTienSchema, tuoiDenSchema, tuoiHopLe, tuoiTuSchema } from '@/lib/quyTac'

// Cùng quy tắc với LuuVacXinRequest.java và LuuLoaiVacXinRequest.java ở backend
const batBuoc = z.string().trim().min(1, BAT_BUOC).max(255, QUA_DAI)
const tuyChon = z.string().trim().max(255, QUA_DAI)

export const loaiVacXinSchema = z.object({ tenLoaiVacXin: batBuoc })

export const vacXinSchema = z
  .object({
    tenVacXin: batBuoc,
    maLoaiVacXin: z.string().min(1, 'Chọn loại vắc xin'),
    phongNguaBenh: batBuoc,
    hamLuong: tuyChon,
    tuoiToiThieuThang: tuoiTuSchema,
    tuoiToiDaThang: tuoiDenSchema,
    doTuoiTiemChung: tuyChon,
    dieuKienBaoQuan: tuyChon,
    donGia: soTienSchema,
  })
  .refine(tuoiHopLe, LOI_TUOI_TOI_DA)
