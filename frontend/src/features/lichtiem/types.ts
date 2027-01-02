import type { z } from 'zod'
import type { PageResponse } from '@/lib/pageResponse'
import type { huyLichSchema, lichTiemSchema } from './schemas'

/** Backend tính theo giờ Việt Nam. */
export type TinhTrangLich = 'SAP_TOI' | 'DANG_DIEN_RA' | 'DA_KET_THUC' | 'DA_HUY'

export interface NhanVienThamGia {
  maNhanVien: string
  tenNhanVien: string
  /** false: đã bị khóa hoặc mất quyền sau khi được phân công. */
  dangHoatDong: boolean
}

/** LT-01 */
export interface LichTiem {
  maLichTiem: string
  maVacXin: string
  /** Mã của vắc xin, dạng "VX-0001". */
  maHienThi: string
  tenVacXin: string
  vacXinDangDung: boolean
  /** Ngày dạng "2026-12-31", giờ dạng "08:30". */
  ngayTiem: string
  gioBatDau: string
  gioKetThuc: string
  /** Số lượng tối đa. */
  soLuongNguoiTiem: number
  /** Không gồm đăng ký đã hủy. */
  soDangKy: number
  /** Tổng liều của các lô còn hạn đến ngày tiêm (Q37). */
  soLieuConHan: number
  tuoiToiThieuThang: number
  /** Tính cả tháng này; null là không giới hạn. */
  tuoiToiDaThang: number | null
  diaDiem: string
  ghiChu: string | null
  tinhTrang: TinhTrangLich
  lyDoHuy: string | null
  cacNhanVien: NhanVienThamGia[]
  phienBan: number
}

/** Cho ô chọn người tham gia. */
export interface NhanVienYTe {
  maNhanVien: string
  tenNhanVien: string
  tenDangNhap: string
}

export interface HoiCanhBao {
  maVacXin?: string
  ngayTiem?: string
  gioBatDau?: string
  gioKetThuc?: string
  maNhanVien: string[]
  /** Đợt đang xem hoặc đang sửa, để không so với chính nó. */
  truLich?: string
}

export interface CanhBao {
  /** null khi chưa đủ thông tin. */
  soLieuConHan: number | null
  soChoDotKhac: number | null
  trungGio: {
    maNhanVien: string
    tenNhanVien: string
    maLichTiem: string
    tenVacXin: string
    gioBatDau: string
    gioKetThuc: string
    diaDiem: string
  }[]
}

export type TrangThaiDangKy = 'CHO_DAT_LICH' | 'DA_DANG_KY' | 'DA_TIEM' | 'DA_HUY' | 'VANG_MAT'

/** LT-02 */
export interface NguoiDangKy {
  maChiTietDkTiem: string
  maBenhNhan: string
  /** Mã của bệnh nhân, dạng "BN000123". */
  maHienThi: string
  tenBenhNhan: string
  ngaySinh: string
  /** Tuổi vào ngày tiêm. */
  tuoiThang: number
  nguoiGiamHo: string | null
  sdt: string
  trangThai: TrangThaiDangKy
  ngayTao: string
  /** Email gần nhất không gửi được, cần gọi điện (Q43). */
  chuaBaoDuoc: boolean
}

/** Kết quả báo qua email của một đợt (Q43). */
export interface TinhHinhEmail {
  soDangGui: number
  /** 100 người đầu chưa báo được; `totalItems` cho biết có bao nhiêu. */
  chuaBao: PageResponse<NguoiDangKy>
}

/** KH-02: đợt tiêm theo cách nhìn của khách. NGUNG_NHAN: hết hạn đăng ký hoặc vắc xin ngừng sử dụng. */
export interface DotTiem {
  maLichTiem: string
  maVacXin: string
  tenVacXin: string
  phongNguaBenh: string
  donGia: number
  ngayTiem: string
  gioBatDau: string
  gioKetThuc: string
  diaDiem: string
  tuoiToiThieuThang: number
  tuoiToiDaThang: number | null
  soChoConLai: number
  tinhTrang: 'CON_CHO' | 'HET_CHO' | 'NGUNG_NHAN' | 'DA_HUY'
  phienBan: number
}

export type LyDoKhongChon = 'CHUA_DU_TUOI' | 'QUA_TUOI' | 'DA_DANG_KY'

/** Một hồ sơ của khách, xét theo đợt tiêm đang xem. */
export interface HoSoDangKy {
  maBenhNhan: string
  /** Mã của bệnh nhân, dạng "BN000123". */
  maHienThi: string
  tenBenhNhan: string
  /** Tuổi vào ngày tiêm. */
  tuoiThang: number
  /** null là đăng ký được. */
  lyDoKhongChon: LyDoKhongChon | null
  /** Ngày của các lịch khác cùng vắc xin (Q42). */
  ngayCungVacXin: string[]
}

export interface DangKyInput {
  maLichTiem: string
  maBenhNhan: string
  /** Của đợt tiêm đang hiện, để không đăng ký vào thông tin khác với lúc xác nhận. */
  phienBan: number
  xacNhanTrungVacXin: boolean
}

export interface LichHen {
  maChiTietDkTiem: string
  maLichTiem: string
  maVacXin: string
  tenVacXin: string
  tenBenhNhan: string
  ngayTiem: string
  gioBatDau: string
  gioKetThuc: string
  diaDiem: string
  trangThai: TrangThaiDangKy
  /** Trung tâm hủy cả đợt, không phải khách tự hủy. */
  trungTamHuy: boolean
  lyDoHuy: string | null
  /** Còn hạn để tự hủy (Q41). */
  huyDuoc: boolean
}

export interface BoLocLich {
  tuKhoa: string
  /** Rỗng là chưa kết thúc. */
  nhom: string
  page: number
}

export type LichTiemInput = z.output<typeof lichTiemSchema>
/** Giá trị trong form, trước khi Zod chuyển đổi. */
export type LichTiemFormValues = z.input<typeof lichTiemSchema>
export type HuyLichInput = z.output<typeof huyLichSchema>
