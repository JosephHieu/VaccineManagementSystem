import type { TaiKhoan } from './types'

export function xacNhanCapMatKhau(t: TaiKhoan) {
  return window.confirm(`Đặt lại mật khẩu của ${t.tenDangNhap}? Mật khẩu cũ sẽ không dùng được nữa.`)
}

export function xacNhanKhoa(t: TaiKhoan) {
  return window.confirm(`Khóa tài khoản ${t.tenDangNhap}? Người này sẽ bị đăng xuất ngay.`)
}
