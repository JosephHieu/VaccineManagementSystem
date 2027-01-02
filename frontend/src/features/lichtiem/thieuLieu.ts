import type { LichTiem } from './types'

/** Chỉ cảnh báo khi còn kịp nhập thêm, tức là đợt chưa bắt đầu. */
export const thieuLieu = (l: LichTiem) => l.tinhTrang === 'SAP_TOI' && l.soLuongNguoiTiem > l.soLieuConHan
