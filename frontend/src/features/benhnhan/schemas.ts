import { z } from 'zod'
import { BAT_BUOC, ngaySchema, QUA_DAI } from '@/lib/quyTac'
import { CAC_GIOI_TINH } from './gioiTinh'

// Cùng quy tắc với TaoBenhNhanRequest.java ở backend.
// Người giám hộ bắt buộc khi dưới 18 tuổi do backend kiểm tra, vì ngày trên máy người dùng có thể sai.
const batBuoc = z.string().trim().min(1, BAT_BUOC).max(255, QUA_DAI)

export const benhNhanSchema = z.object({
  tenBenhNhan: batBuoc,
  ngaySinh: ngaySchema('31/12/2020'),
  gioiTinh: z.string().pipe(z.enum(CAC_GIOI_TINH, 'Chọn giới tính')),
  nguoiGiamHo: z.string().trim().max(255, QUA_DAI),
  diaChi: batBuoc,
  sdt: z
    .string()
    .trim()
    .min(1, BAT_BUOC)
    .regex(/^(|\+?\d([ .-]?\d){7,14})$/, 'Số điện thoại chưa đúng'),
})

/** Phần khách hàng được tự sửa (Q29); cùng quy tắc với SuaLienHeRequest.java. */
export const lienHeSchema = benhNhanSchema.pick({ nguoiGiamHo: true, diaChi: true, sdt: true })
