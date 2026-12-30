import type { z } from 'zod'
import type { LoaiVacXin } from '@/lib/loaiVacXinApi'
import type { LyDoXuat } from './lyDoXuat'
import type { dieuChinhSchema, nhaCungCapSchema, nhapLoSchema, suaLoSchema, xuatKhoSchema } from './schemas'

export interface NhaCungCap {
  maNhaCungCap: string
  tenNhaCungCap: string
  sdt: string | null
  email: string | null
  diaChi: string | null
  phienBan: number
}

/** Backend tính theo giờ Việt Nam. */
export type TinhTrangLo = 'CON_HAN' | 'SAP_HET_HAN' | 'HET_HAN' | 'HET_HANG'

/** Có giá nhập: chỉ dùng trong khu kho. */
export interface LoVacXin {
  maLo: string
  maVacXin: string
  maHienThi: string
  tenVacXin: string
  maNhaCungCap: string
  tenNhaCungCap: string
  soLo: string
  /** Số ghi lúc nhập, không đổi khi điều chỉnh. */
  soLuongNhap: number
  soLuong: number
  /** Ngày dạng "2026-12-31". */
  hanSuDung: string
  ngayNhan: string
  giayPhep: string
  nuocSanXuat: string
  giaNhap: number
  tinhTrang: TinhTrangLo
  /** Âm là đã quá hạn. */
  soNgayCon: number
  phienBan: number
}

/** KHO-01: một vắc xin và mọi lô của nó. */
export interface TonKho {
  maVacXin: string
  maHienThi: string
  tenVacXin: string
  loaiVacXin: LoaiVacXin
  phongNguaBenh: string
  hamLuong: string | null
  tuoiToiThieuThang: number
  tuoiToiDaThang: number | null
  doTuoiTiemChung: string | null
  /** false: đã ngừng sử dụng nhưng còn liều. */
  trangThai: boolean
  tongConHan: number
  cacLo: LoVacXin[]
}

export interface DieuChinhTon {
  maDieuChinh: string
  soLuongCu: number
  soLuongMoi: number
  lyDo: string
  nguoiDieuChinh: string
  ngayTao: string
}

/** Vắc xin đang dùng, cho ô chọn khi nhập lô. */
export interface VacXinDeChon {
  maVacXin: string
  maHienThi: string
  tenVacXin: string
  hamLuong: string | null
}

export interface BoLocTonKho {
  tuKhoa: string
  maLoai: string
  nuocSanXuat: string
  tuoiThang: string
  page: number
}

/** KHO-03 */
export interface PhieuXuat {
  maPhieuXuat: string
  /** Dạng "PX-0001". */
  soPhieu: string
  maLo: string
  soLo: string
  maHienThi: string
  tenVacXin: string
  soLuong: number
  lyDo: LyDoXuat
  noiNhan: string | null
  ghiChu: string | null
  nguoiXuat: string
  ngayXuat: string
}

export interface XuatKhoKetQua {
  maPhieuXuat: string
  soPhieu: string
  maLo: string
  soLo: string
  soLuong: number
  soLuongCon: number
}

export interface BoLocPhieuXuat {
  tuKhoa: string
  lyDo: string
  page: number
}

export type NhaCungCapInput = z.output<typeof nhaCungCapSchema>
export type NhapLoInput = z.output<typeof nhapLoSchema>
export type SuaLoInput = z.output<typeof suaLoSchema>
export type DieuChinhInput = z.output<typeof dieuChinhSchema>
export type XuatKhoInput = z.output<typeof xuatKhoSchema>
