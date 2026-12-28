import type { YeuCauXacNhan } from '@/components/HopXacNhan'
import type { TaiKhoan } from './types'

export function hoiCapMatKhau(t: TaiKhoan, khiDongY: () => void): YeuCauXacNhan {
  return {
    tieuDe: 'Đặt lại mật khẩu?',
    noiDung: `Mật khẩu cũ của ${t.tenDangNhap} sẽ không dùng được nữa. Hệ thống tạo mật khẩu tạm mới.`,
    nut: 'Đặt lại mật khẩu',
    khiDongY,
  }
}

export function hoiKhoa(t: TaiKhoan, khiDongY: () => void): YeuCauXacNhan {
  return {
    tieuDe: 'Khóa tài khoản?',
    noiDung: `${t.tenDangNhap} sẽ bị đăng xuất ngay và không đăng nhập được cho đến khi mở khóa.`,
    nut: 'Khóa tài khoản',
    khiDongY,
  }
}
